package org.inway.mirror;

import java.util.Locale;

/** MIRROR of AccentColorPreference.parseHex / toHex (62-theme.patch L140-160). */
public final class AccentLogic {
    public static String toHex(int color) {
        return String.format(Locale.US, "#%06X", color & 0xFFFFFF);
    }

    public static Integer parseHex(String text) {
        String s = text.trim();
        if (s.startsWith("#")) s = s.substring(1);
        if (s.length() == 3) {
            s = new String(new char[] {s.charAt(0), s.charAt(0), s.charAt(1), s.charAt(1),
                    s.charAt(2), s.charAt(2)});
        }
        if (s.length() != 6) return null;
        try {
            return Integer.parseInt(s, 16) | 0xFF000000;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
