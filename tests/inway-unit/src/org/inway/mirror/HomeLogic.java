package org.inway.mirror;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * MIRROR of pure logic in InwayHomeView (60-home.patch): fixUrl (L644-658), nameFromUrl (L660-669),
 * letterOf (L638-643), shortcut add/remove/limit (L498-500, L397), background clamp (L171).
 * Android Uri/TextUtils replaced by MiniUri / isEmpty.
 */
public final class HomeLogic {
    public static final int MAX_SHORTCUTS = 11;
    public static final String[] BACKGROUND_NAMES = {"Glow", "Black", "Graphite"};

    public static final class Shortcut {
        public final String name, url;
        public Shortcut(String n, String u) { name = n; url = u; }
    }

    public final List<Shortcut> shortcuts = new ArrayList<>();

    public static String fixUrl(String input) {
        String value = input.trim();
        if (value.isEmpty() || value.contains(" ")) return null;
        if (!value.contains("://") && !value.startsWith("about:") && !value.startsWith("chrome:")) {
            value = "https://" + value;
        }
        MiniUri uri = MiniUri.parse(value);
        String scheme = uri.scheme;
        if (scheme == null) return null;
        if ((scheme.equals("http") || scheme.equals("https"))
                && (uri.host == null || uri.host.isEmpty())) {
            return null;
        }
        return value;
    }

    public static String nameFromUrl(String url) {
        String host = MiniUri.parse(url).host;
        if (host == null || host.isEmpty()) return url;
        if (host.startsWith("www.")) host = host.substring(4);
        if (host.startsWith("m.")) host = host.substring(2);
        int dot = host.indexOf('.');
        String name = dot > 0 ? host.substring(0, dot) : host;
        if (name.isEmpty()) return host;
        return name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1);
    }

    public static String letterOf(String name, String url) {
        String source = name.trim().isEmpty() ? nameFromUrl(url) : name.trim();
        if (source.isEmpty()) return "?";
        int cp = source.codePointAt(0);
        return new String(Character.toChars(cp)).toUpperCase(Locale.ROOT);
    }

    /** Mirrors the "Add shortcut" commit lambda. Returns false when nothing was added. */
    public boolean commitAdd(String draftName, String draftUrl) {
        String fixed = fixUrl(draftUrl.trim());
        if (fixed == null) return false;
        if (shortcuts.size() >= MAX_SHORTCUTS) return false;
        String n = draftName.trim();
        shortcuts.add(new Shortcut(n.isEmpty() ? nameFromUrl(fixed) : n, fixed));
        return true;
    }

    public boolean showAddTile() { return shortcuts.size() < MAX_SHORTCUTS; }

    public void remove(int index) { shortcuts.remove(index); }

    /** Mirrors load(): at most MAX_SHORTCUTS entries are read. */
    public static List<Shortcut> loadCapped(List<Shortcut> saved) {
        List<Shortcut> out = new ArrayList<>();
        for (int i = 0; i < saved.size() && i < MAX_SHORTCUTS; i++) out.add(saved.get(i));
        return out;
    }

    public static int clampBackground(int saved) {
        return saved < 0 || saved >= BACKGROUND_NAMES.length ? 0 : saved;
    }
}
