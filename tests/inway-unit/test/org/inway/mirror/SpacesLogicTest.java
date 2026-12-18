package org.inway.mirror;

import static org.inway.mirror.SpacesLogic.*;
import static org.junit.Assert.*;

import java.util.*;
import org.junit.Test;

/** Exercises a MIRROR of SpacesDialog (64-spaces.patch). */
public class SpacesLogicTest {
    static final long MIN = 60_000L, H = 60 * MIN;

    @Test public void age_minutes() { assertEquals("0 min", age(0)); assertEquals("59 min", age(59 * MIN)); assertEquals("59 min", age(59 * MIN + 59_999)); }
    @Test public void age_hourBoundary() { assertEquals("1 h", age(60 * MIN)); assertEquals("23 h", age(23 * H)); }
    @Test public void age_negativeClamped() { assertEquals("0 min", age(-5 * H)); }
    /** Documents actual behaviour: 24h still shows hours, days begin at 48h. */
    @Test public void age_24hShowsHours() { assertEquals("24 h", age(24 * H)); assertEquals("47 h", age(47 * H)); }
    @Test public void age_days() { assertEquals("2 d", age(48 * H)); assertEquals("3 d", age(72 * H + 1)); }

    @Test public void tidy_boundary() {
        long now = 1_000_000_000L;
        List<TabInfo> tabs = Arrays.asList(
                new TabInfo("just_under", now - (12 * H - 1), false),
                new TabInfo("exact", now - 12 * H, false),
                new TabInfo("over", now - 13 * H, false));
        assertEquals(Arrays.asList("exact", "over"), tidy(tabs, "none", now));
    }
    @Test public void tidy_skipsOpenerAndPinned() {
        long now = 1_000_000_000L;
        List<TabInfo> tabs = Arrays.asList(
                new TabInfo("opener", now - 99 * H, false),
                new TabInfo("pinned", now - 99 * H, true),
                new TabInfo("old", now - 99 * H, false));
        assertEquals(Collections.singletonList("old"), tidy(tabs, "opener", now));
    }
    @Test public void tidy_nothingToDo() { assertTrue(tidy(new ArrayList<>(), "x", 5).isEmpty()); }

    private static List<String[]> favs(int n) {
        List<String[]> l = new ArrayList<>();
        for (int i = 0; i < n; i++) l.add(new String[] {"https://s" + i + ".com", "S" + i});
        return l;
    }
    @Test public void fav_add() { List<String[]> f = favs(0); assertTrue(addFavorite(f, "https://a.com", "https", "A")); assertEquals(1, f.size()); }
    @Test public void fav_duplicateIgnored() { List<String[]> f = favs(1); assertFalse(addFavorite(f, "https://s0.com", "https", "x")); assertEquals(1, f.size()); }
    @Test public void fav_nonHttpRejected() { assertFalse(addFavorite(favs(0), "file:///a", "file", "a")); assertFalse(addFavorite(favs(0), "chrome://x", "chrome", "a")); assertFalse(addFavorite(favs(0), "x", null, "a")); }
    @Test public void fav_limit8EvictsOldest() {
        List<String[]> f = favs(8);
        assertTrue(addFavorite(f, "https://new.com", "https", "N"));
        assertEquals(8, f.size());
        assertEquals("https://s1.com", f.get(0)[0]);
        assertEquals("https://new.com", f.get(7)[0]);
    }
    @Test public void fav_sevenGrowsToEight() { List<String[]> f = favs(7); addFavorite(f, "https://n.com", "http", "N"); assertEquals(8, f.size()); assertEquals("https://s0.com", f.get(0)[0]); }

    @Test public void spaces_cleanDedupesAndDropsEmpty() {
        assertEquals(Arrays.asList("A", "B"), cleanSpaces(Arrays.asList("A", "", "A", null, "B"), "P"));
        assertEquals(Collections.singletonList("P"), cleanSpaces(Collections.emptyList(), "P"));
    }
    @Test public void spaces_createTrimsAndRejects() {
        List<String> s = Arrays.asList("P", "W");
        assertEquals(Arrays.asList("P", "W", "X"), createOrRename(s, null, "  X "));
        assertNull(createOrRename(s, null, "   "));
        assertNull(createOrRename(s, null, "W"));
    }
    @Test public void spaces_renameKeepsPosition() {
        assertEquals(Arrays.asList("P", "Z"), createOrRename(Arrays.asList("P", "W"), "W", "Z"));
        assertNull(createOrRename(Arrays.asList("P", "W"), "gone", "Z"));
        assertNull(createOrRename(Arrays.asList("P", "W"), "W", "W"));
    }
    @Test public void spaces_caseSensitiveDuplicatesAllowed() {
        // Documents behaviour: "work" and "Work" can coexist.
        assertNotNull(createOrRename(Arrays.asList("Work"), null, "work"));
    }
    @Test public void spaces_currentFallsBackToFirst() {
        List<String> s = Arrays.asList("P", "W");
        assertEquals("W", current(s, "W")); assertEquals("P", current(s, "deleted")); assertEquals("P", current(s, null));
    }
}
