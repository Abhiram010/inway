package org.inway.mirror;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

/** Exercises a MIRROR of InwayHomeView (60-home.patch). */
public class HomeLogicTest {
    @Test public void fixUrl_addsHttps() { assertEquals("https://example.com", HomeLogic.fixUrl("example.com")); }
    @Test public void fixUrl_keepsHttp() { assertEquals("http://a.com", HomeLogic.fixUrl("http://a.com")); }
    @Test public void fixUrl_trims() { assertEquals("https://a.com", HomeLogic.fixUrl("  a.com \n")); }
    @Test public void fixUrl_emptyNull() { assertNull(HomeLogic.fixUrl("")); assertNull(HomeLogic.fixUrl("   ")); }
    @Test public void fixUrl_spaceNull() { assertNull(HomeLogic.fixUrl("my site.com")); }
    @Test public void fixUrl_emptyHostNull() { assertNull(HomeLogic.fixUrl("http://")); assertNull(HomeLogic.fixUrl("https://")); }
    @Test public void fixUrl_aboutAndChromeKept() {
        assertEquals("about:blank", HomeLogic.fixUrl("about:blank"));
        assertEquals("chrome://flags", HomeLogic.fixUrl("chrome://flags"));
    }
    @Test public void fixUrl_portAndPath() { assertEquals("https://localhost:8080/x", HomeLogic.fixUrl("localhost:8080/x")); }
    @Test public void fixUrl_uppercaseScheme() { assertEquals("HTTPS://A.com", HomeLogic.fixUrl("HTTPS://A.com")); }

    /** BUG: scripts can be saved as a shortcut when written with "://". */
    @Test public void fixUrl_rejectsJavascriptScheme() {
        assertNull("javascript:// accepted as shortcut", HomeLogic.fixUrl("javascript://%0Aalert(1)"));
    }
    @Test public void fixUrl_rejectsFileAndData() {
        assertNull("file:// accepted", HomeLogic.fixUrl("file:///sdcard/x.html"));
    }

    @Test public void nameFromUrl_basic() { assertEquals("Github", HomeLogic.nameFromUrl("https://github.com/")); }
    @Test public void nameFromUrl_stripsWww() { assertEquals("Wikipedia", HomeLogic.nameFromUrl("https://www.wikipedia.org/")); }
    @Test public void nameFromUrl_stripsM() { assertEquals("Reddit", HomeLogic.nameFromUrl("https://m.reddit.com")); }
    @Test public void nameFromUrl_noHostReturnsUrl() { assertEquals("about:blank", HomeLogic.nameFromUrl("about:blank")); }
    @Test public void nameFromUrl_singleLabel() { assertEquals("Localhost", HomeLogic.nameFromUrl("http://localhost:3000")); }
    /** BUG: the site m.com loses its name ("Com"). */
    @Test public void nameFromUrl_mDotCom() { assertEquals("M", HomeLogic.nameFromUrl("https://m.com")); }

    @Test public void letterOf_prefersName() { assertEquals("X", HomeLogic.letterOf(" xray ", "https://a.com")); }
    @Test public void letterOf_fallsBackToHost() { assertEquals("A", HomeLogic.letterOf("", "https://a.com")); }
    @Test public void letterOf_emoji() { assertEquals("\uD83D\uDE00", HomeLogic.letterOf("\uD83D\uDE00 hi", "x")); }

    @Test public void add_emptyUrlRejected() { assertFalse(new HomeLogic().commitAdd("n", "")); }
    @Test public void add_namedFromUrlWhenBlank() {
        HomeLogic h = new HomeLogic();
        assertTrue(h.commitAdd("", "www.example.com"));
        assertEquals("Example", h.shortcuts.get(0).name);
    }
    @Test public void add_max11() {
        HomeLogic h = new HomeLogic();
        for (int i = 0; i < 11; i++) assertTrue(h.commitAdd("s" + i, "a" + i + ".com"));
        assertFalse(h.showAddTile());
        assertFalse(h.commitAdd("x", "b.com"));
        assertEquals(11, h.shortcuts.size());
    }
    @Test public void add_tenStillShowsAddTile() {
        HomeLogic h = new HomeLogic();
        for (int i = 0; i < 10; i++) h.commitAdd("s", "a" + i + ".com");
        assertTrue(h.showAddTile());
    }
    @Test public void remove_reopensAddTile() {
        HomeLogic h = new HomeLogic();
        for (int i = 0; i < 11; i++) h.commitAdd("s", "a" + i + ".com");
        h.remove(3);
        assertTrue(h.showAddTile());
        assertEquals(10, h.shortcuts.size());
    }
    /** BUG (design): the same URL can be added repeatedly. */
    @Test public void add_duplicateRejected() {
        HomeLogic h = new HomeLogic();
        assertTrue(h.commitAdd("A", "a.com"));
        assertFalse("duplicate shortcut accepted", h.commitAdd("A", "a.com"));
    }

    @Test public void load_capsAt11() {
        List<HomeLogic.Shortcut> saved = new ArrayList<>();
        for (int i = 0; i < 20; i++) saved.add(new HomeLogic.Shortcut("n", "https://a" + i + ".com"));
        assertEquals(11, HomeLogic.loadCapped(saved).size());
    }
    @Test public void background_clamp() {
        assertEquals(0, HomeLogic.clampBackground(-1));
        assertEquals(0, HomeLogic.clampBackground(0));
        assertEquals(2, HomeLogic.clampBackground(2));
        assertEquals(0, HomeLogic.clampBackground(3));
        assertEquals(0, HomeLogic.clampBackground(Integer.MAX_VALUE));
    }
}
