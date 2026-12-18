package org.inway.mirror;

import static org.inway.mirror.SummarizeSettingsLogic.*;
import static org.junit.Assert.*;
import org.junit.Test;

/** Exercises a MIRROR of SummarizeSettings (50-summarize.patch + 65-ai.patch). */
public class SummarizeSettingsLogicTest {
    @Test public void defaultsToAnthropic() {
        SummarizeSettingsLogic s = new SummarizeSettingsLogic(); s.load();
        assertEquals(ANTHROPIC, s.provider);
        assertEquals("https://api.anthropic.com", s.baseUrl);
        assertEquals("claude-haiku-4-5", s.model);
        assertFalse(s.isComplete());
    }
    @Test public void unknownProviderFallsBack() {
        SummarizeSettingsLogic s = new SummarizeSettingsLogic(); s.prefs.put("provider", "gemini"); s.load();
        assertEquals(ANTHROPIC, s.provider);
    }
    @Test public void migration_openaiWithOtherServerBecomesCustom() {
        SummarizeSettingsLogic s = new SummarizeSettingsLogic();
        s.prefs.put("provider", OPENAI); s.prefs.put("base_url", "http://192.168.1.5:8080/v1"); s.load();
        assertEquals(CUSTOM, s.provider);
        assertEquals("http://192.168.1.5:8080/v1", s.baseUrl);
    }
    @Test public void migration_openaiOfficialStays() {
        SummarizeSettingsLogic s = new SummarizeSettingsLogic();
        s.prefs.put("provider", OPENAI); s.prefs.put("base_url", "https://api.openai.com/v1/"); s.load();
        assertEquals(OPENAI, s.provider);
    }
    @Test public void migration_openaiGarbageUrlBecomesCustom() {
        SummarizeSettingsLogic s = new SummarizeSettingsLogic();
        s.prefs.put("provider", OPENAI); s.prefs.put("base_url", "not a url"); s.load();
        assertEquals(CUSTOM, s.provider);
    }
    @Test public void fixedPresetIgnoresSavedUrl() {
        SummarizeSettingsLogic s = new SummarizeSettingsLogic();
        s.prefs.put("provider", MISTRAL); s.prefs.put("base_url", "https://evil.example"); s.load();
        assertEquals("https://api.mistral.ai/v1", s.baseUrl);
    }
    @Test public void ollamaNeedsNoKey() {
        SummarizeSettingsLogic s = new SummarizeSettingsLogic();
        s.prefs.put("provider", OLLAMA); s.prefs.put("base_url", "http://192.168.1.2:11434/v1"); s.load();
        assertTrue(s.isComplete());
    }
    @Test public void anthropicNeedsKey() {
        SummarizeSettingsLogic s = new SummarizeSettingsLogic(); s.load();
        assertFalse(s.isComplete());
        s.apiKey = "k"; assertTrue(s.isComplete());
    }
    @Test public void keyWipedWhenHostChanges() {
        SummarizeSettingsLogic s = new SummarizeSettingsLogic();
        s.save(CUSTOM, "https://a.example/v1", "m", "secret");
        assertEquals("secret", s.prefs.get("api_key"));
        s.save(CUSTOM, "https://b.example/v1", "m", null);
        assertNull(s.prefs.get("api_key"));
    }
    @Test public void keyKeptWhenSameHostPathChanges() {
        SummarizeSettingsLogic s = new SummarizeSettingsLogic();
        s.save(CUSTOM, "https://a.example/v1", "m", "secret");
        s.save(CUSTOM, "https://a.example/v2/", "m2", null);
        assertEquals("secret", s.prefs.get("api_key"));
    }
    @Test public void keyWipedWhenPortOrSchemeChanges() {
        SummarizeSettingsLogic s = new SummarizeSettingsLogic();
        s.save(CUSTOM, "https://a.example/v1", "m", "k1");
        s.save(CUSTOM, "https://a.example:8443/v1", "m", null);
        assertNull(s.prefs.get("api_key"));
        s.save(CUSTOM, "http://localhost:1/v1", "m", "k2");
        s.save(CUSTOM, "https://localhost:1/v1", "m", null);
        assertNull(s.prefs.get("api_key"));
    }
    @Test public void keyWipedWhenProviderChangesSameUrl() {
        SummarizeSettingsLogic s = new SummarizeSettingsLogic();
        s.save(OPENAI, OPENAI_URL, "m", "k");
        s.save(CUSTOM, OPENAI_URL, "m", null);
        assertNull(s.prefs.get("api_key"));
    }
    @Test public void newKeyReplacesEvenWhenHostChanges() {
        SummarizeSettingsLogic s = new SummarizeSettingsLogic();
        s.save(CUSTOM, "https://a.example/v1", "m", "old");
        s.save(CUSTOM, "https://b.example/v1", "m", "new");
        assertEquals("new", s.prefs.get("api_key"));
    }
    @Test public void keyWipedWhenOldUrlInvalid() {
        SummarizeSettingsLogic s = new SummarizeSettingsLogic();
        s.prefs.put("api_key", "k"); s.prefs.put("provider", CUSTOM); s.prefs.put("base_url", "garbage");
        s.save(CUSTOM, "https://a.example/v1", "m", null);
        assertNull(s.prefs.get("api_key"));
    }
    @Test public void sameServer_hostCaseDiffersTreatedAsChange() {
        // Safe direction: different case wipes the key rather than keeping it.
        assertFalse(sameServer("https://A.example/v1", "https://a.example/v1"));
    }
    @Test public void sameServer_lookalikeHostsDiffer() {
        assertFalse(sameServer("https://api.example.com/v1", "https://api.example.com.evil.net/v1"));
    }

    @Test public void normalize_trailingSlashes() { assertEquals("https://a.com/v1", normalizeBaseUrl("https://a.com/v1///")); }
    @Test public void normalize_nullEmpty() { assertNull(normalizeBaseUrl(null)); assertNull(normalizeBaseUrl("  ")); assertNull(normalizeBaseUrl("///")); }
    @Test public void normalize_httpPublicRejected() { assertNull(normalizeBaseUrl("http://api.example.com/v1")); }
    @Test public void normalize_httpLocalAllowed() {
        for (String u : new String[] {"http://localhost:11434", "http://127.0.0.1", "http://10.0.0.5/v1", "http://192.168.1.2:11434/v1",
                "http://172.16.0.1", "http://172.31.255.1", "http://[::1]:11434/v1", "http://mac.local:11434/v1", "http://x.localhost"})
            assertNotNull(u, normalizeBaseUrl(u));
    }
    @Test public void normalize_httpNotLocal() {
        for (String u : new String[] {"http://172.15.0.1", "http://172.32.0.1", "http://192.169.1.1", "http://11.0.0.1",
                "http://10.0.0.1.evil.com", "http://localhost.evil.com", "http://8.8.8.8"})
            assertNull(u, normalizeBaseUrl(u));
    }
    @Test public void normalize_credentialsQueryFragmentRejected() {
        assertNull(normalizeBaseUrl("https://user:pw@a.com/v1"));
        assertNull(normalizeBaseUrl("https://a.com/v1?key=1"));
        assertNull(normalizeBaseUrl("https://a.com/v1#x"));
    }
    @Test public void normalize_otherSchemesRejected() {
        assertNull(normalizeBaseUrl("ftp://a.com")); assertNull(normalizeBaseUrl("javascript:alert(1)")); assertNull(normalizeBaseUrl("a.com"));
    }
    @Test public void normalize_upperCaseSchemeOk() { assertNotNull(normalizeBaseUrl("HTTPS://a.com/v1")); }
    /** BUG (minor): non-existent addresses like 10.999.1.1 count as local. */
    @Test public void localHost_rejectsOctetsOver255() { assertNull(normalizeBaseUrl("http://10.999.1.1")); }
    @Test public void host_forConfirmation() {
        SummarizeSettingsLogic s = new SummarizeSettingsLogic(); s.baseUrl = "https://api.openai.com/v1"; assertEquals("api.openai.com", s.host());
        s.baseUrl = "bad"; assertEquals("", s.host());
    }
    @Test public void presetsAndDefaults() {
        assertEquals(6, PRESETS.length);
        for (String p : PRESETS) assertTrue(isPreset(p));
        assertFalse(isPreset("")); assertFalse(isPreset("OpenAI"));
        assertEquals("", defaultUrl(CUSTOM)); assertEquals("", defaultUrl(OLLAMA));
        assertTrue(needsAddress(OLLAMA) && needsAddress(CUSTOM) && !needsAddress(OPENAI));
    }
}
