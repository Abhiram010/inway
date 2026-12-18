package org.inway.mirror;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * MIRROR of SummarizeSettings (50-summarize.patch L449+, with 65-ai.patch L735-900 changes):
 * presets, load() migration, save() key wipe, sameServer, normalizeBaseUrl, isLocalHost.
 * SharedPreferences replaced by a Map; AES encryption replaced by identity.
 */
public final class SummarizeSettingsLogic {
    public static final String ANTHROPIC = "anthropic", OPENAI = "openai", MISTRAL = "mistral",
            OPENROUTER = "openrouter", OLLAMA = "ollama", CUSTOM = "custom";
    public static final String[] PRESETS = {ANTHROPIC, OPENAI, MISTRAL, OPENROUTER, OLLAMA, CUSTOM};
    public static final String OPENAI_URL = "https://api.openai.com/v1";

    public final Map<String, String> prefs = new HashMap<>();
    public String provider, baseUrl, model, apiKey;

    public static boolean isPreset(String p) {
        for (String s : PRESETS) if (s.equals(p)) return true;
        return false;
    }

    public static String defaultUrl(String p) {
        switch (p) {
            case ANTHROPIC: return "https://api.anthropic.com";
            case OPENAI: return OPENAI_URL;
            case MISTRAL: return "https://api.mistral.ai/v1";
            case OPENROUTER: return "https://openrouter.ai/api/v1";
            default: return "";
        }
    }

    public static String defaultModel(String p) {
        switch (p) {
            case ANTHROPIC: return "claude-haiku-4-5";
            case OPENAI: return "gpt-4o-mini";
            case MISTRAL: return "mistral-small-latest";
            case OPENROUTER: return "openrouter/auto";
            case OLLAMA: return "llama3.2";
            default: return "";
        }
    }

    public static boolean needsAddress(String p) { return OLLAMA.equals(p) || CUSTOM.equals(p); }
    public static boolean needsKey(String p) { return !needsAddress(p); }

    public void load() {
        String p = prefs.getOrDefault("provider", ANTHROPIC);
        if (p == null || !isPreset(p)) p = ANTHROPIC;
        String url = prefs.getOrDefault("base_url", defaultUrl(p));
        if (OPENAI.equals(p) && url != null && !OPENAI_URL.equals(normalizeBaseUrl(url))) {
            p = CUSTOM;
        }
        if (!needsAddress(p)) url = defaultUrl(p);
        String m = prefs.getOrDefault("model", defaultModel(p));
        provider = p;
        baseUrl = url == null ? "" : url;
        model = m == null ? "" : m;
        apiKey = prefs.getOrDefault("api_key", "");
    }

    public boolean hasApiKey() { return !apiKey.isEmpty(); }

    public boolean isComplete() {
        return normalizeBaseUrl(baseUrl) != null && !model.isEmpty()
                && (hasApiKey() || !needsKey(provider));
    }

    public String host() {
        String b = normalizeBaseUrl(baseUrl);
        if (b == null) return "";
        String h = MiniUri.parse(b).host;
        return h == null ? "" : h;
    }

    public boolean save(String newProvider, String newBaseUrl, String newModel, String newApiKey) {
        load();
        String oldBase = baseUrl, oldProvider = provider;
        prefs.put("provider", newProvider);
        prefs.put("base_url", newBaseUrl);
        prefs.put("model", newModel);
        if (newApiKey != null && !newApiKey.isEmpty()) {
            prefs.put("api_key", newApiKey);
        } else if (!sameServer(oldBase, newBaseUrl) || !oldProvider.equals(newProvider)) {
            prefs.remove("api_key");
        }
        return true;
    }

    public static boolean sameServer(String a, String b) {
        String na = normalizeBaseUrl(a), nb = normalizeBaseUrl(b);
        if (na == null || nb == null) return false;
        MiniUri ua = MiniUri.parse(na), ub = MiniUri.parse(nb);
        return String.valueOf(ua.scheme).equals(String.valueOf(ub.scheme))
                && String.valueOf(ua.host).equals(String.valueOf(ub.host))
                && ua.port == ub.port;
    }

    public static String normalizeBaseUrl(String url) {
        if (url == null) return null;
        String t = url.trim();
        while (t.endsWith("/")) t = t.substring(0, t.length() - 1);
        if (t.isEmpty()) return null;
        MiniUri uri = MiniUri.parse(t);
        if (uri.scheme == null || uri.host == null || uri.host.isEmpty()) return null;
        if (uri.userInfo != null || uri.query != null || uri.fragment != null) return null;
        String scheme = uri.scheme.toLowerCase(Locale.ROOT);
        if (scheme.equals("https")) return t;
        if (scheme.equals("http") && isLocalHost(uri.host)) return t;
        return null;
    }

    static boolean isLocalHost(String rawHost) {
        String host = rawHost.toLowerCase(Locale.ROOT);
        if (host.startsWith("[") && host.endsWith("]")) host = host.substring(1, host.length() - 1);
        if (host.equals("localhost") || host.endsWith(".localhost") || host.endsWith(".local")) {
            return true;
        }
        if (host.equals("::1")) return true;
        if (!host.matches("\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}")) return false;
        int first = host.indexOf('.');
        int second = host.indexOf('.', first + 1);
        int a = Integer.parseInt(host.substring(0, first));
        int b = Integer.parseInt(host.substring(first + 1, second));
        return a == 127 || a == 10 || (a == 192 && b == 168) || (a == 172 && b >= 16 && b <= 31);
    }
}
