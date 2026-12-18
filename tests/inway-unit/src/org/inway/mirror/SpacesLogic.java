package org.inway.mirror;

import java.util.ArrayList;
import java.util.List;

/**
 * MIRROR of pure parts of SpacesDialog (64-spaces.patch): age() L791-797, tidy() L348-366,
 * addFavorite L650-668, getSpaces dedupe L150-170, promptForName validation L700-720.
 */
public final class SpacesLogic {
    public static final long TIDY_AGE_MS = 12L * 60 * 60 * 1000;
    public static final int MAX_FAVORITES = 8;

    public static String age(long millis) {
        long minutes = Math.max(0, millis / 60000);
        if (minutes < 60) return minutes + " min";
        long hours = minutes / 60;
        if (hours < 48) return hours + " h";
        return (hours / 24) + " d";
    }

    public static final class TabInfo {
        public final String id; public final long lastShown; public final boolean pinned;
        public TabInfo(String id, long lastShown, boolean pinned) {
            this.id = id; this.lastShown = lastShown; this.pinned = pinned;
        }
    }

    /** Stale = unpinned (spaceTabs filter), not the opener tab, idle >= 12h. */
    public static List<String> tidy(List<TabInfo> tabs, String openerId, long now) {
        List<String> stale = new ArrayList<>();
        for (TabInfo t : tabs) {
            if (t.pinned) continue;
            if (!t.id.equals(openerId) && now - t.lastShown >= TIDY_AGE_MS) stale.add(t.id);
        }
        return stale;
    }

    /** favorites: list of {url,title}. Returns false if not added. */
    public static boolean addFavorite(List<String[]> favorites, String url, String scheme, String title) {
        if (!"http".equals(scheme) && !"https".equals(scheme)) return false;
        for (String[] f : favorites) if (f[0].equals(url)) return false;
        if (favorites.size() >= MAX_FAVORITES) favorites.remove(0);
        favorites.add(new String[] {url, title});
        return true;
    }

    /** getSpaces(): drop empty and duplicate names, fall back to a default. */
    public static List<String> cleanSpaces(List<String> saved, String defaultName) {
        List<String> spaces = new ArrayList<>();
        for (String n : saved) if (n != null && !n.isEmpty() && !spaces.contains(n)) spaces.add(n);
        if (spaces.isEmpty()) spaces.add(defaultName);
        return spaces;
    }

    /** promptForName(): create (oldName==null) or rename. Returns the new list or null if rejected. */
    public static List<String> createOrRename(List<String> spaces, String oldName, String rawName) {
        String name = rawName.trim();
        if (name.isEmpty() || spaces.contains(name)) return null;
        List<String> out = new ArrayList<>(spaces);
        if (oldName == null) {
            out.add(name);
        } else {
            int i = out.indexOf(oldName);
            if (i < 0) return null;
            out.set(i, name);
        }
        return out;
    }

    /** getCurrentSpace(). */
    public static String current(List<String> spaces, String saved) {
        return saved != null && spaces.contains(saved) ? saved : spaces.get(0);
    }
}
