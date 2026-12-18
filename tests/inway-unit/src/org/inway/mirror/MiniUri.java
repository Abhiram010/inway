package org.inway.mirror;

/** Tiny lenient stand-in for android.net.Uri (scheme/host/port/userinfo/query/fragment only). */
final class MiniUri {
    final String scheme, host, userInfo, query, fragment;
    final int port;

    private MiniUri(String s, String h, String u, String q, String f, int p) {
        scheme = s; host = h; userInfo = u; query = q; fragment = f; port = p;
    }

    static MiniUri parse(String in) {
        String rest = in;
        String fragment = null, query = null, scheme = null, host = null, user = null;
        int port = -1;
        int hash = rest.indexOf('#');
        if (hash >= 0) { fragment = rest.substring(hash + 1); rest = rest.substring(0, hash); }
        int q = rest.indexOf('?');
        if (q >= 0) { query = rest.substring(q + 1); rest = rest.substring(0, q); }
        int colon = rest.indexOf(':');
        if (colon > 0 && rest.substring(0, colon).matches("[A-Za-z][A-Za-z0-9+.\\-]*")) {
            scheme = rest.substring(0, colon);
            rest = rest.substring(colon + 1);
        }
        if (rest.startsWith("//")) {
            rest = rest.substring(2);
            int slash = rest.indexOf('/');
            String auth = slash >= 0 ? rest.substring(0, slash) : rest;
            int at = auth.lastIndexOf('@');
            if (at >= 0) { user = auth.substring(0, at); auth = auth.substring(at + 1); }
            if (auth.startsWith("[")) {
                int end = auth.indexOf(']');
                if (end > 0) {
                    host = auth.substring(0, end + 1);
                    String p = auth.substring(end + 1);
                    if (p.startsWith(":") && p.length() > 1) port = parsePort(p.substring(1));
                }
            } else {
                int pc = auth.lastIndexOf(':');
                if (pc >= 0) {
                    host = auth.substring(0, pc);
                    port = parsePort(auth.substring(pc + 1));
                } else {
                    host = auth;
                }
            }
            if (host != null && host.isEmpty()) host = null;
        }
        return new MiniUri(scheme, host, user, query, fragment, port);
    }

    private static int parsePort(String p) {
        try { return Integer.parseInt(p); } catch (NumberFormatException e) { return -1; }
    }
}
