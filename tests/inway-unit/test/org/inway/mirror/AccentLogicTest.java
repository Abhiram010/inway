package org.inway.mirror;

import static org.junit.Assert.*;
import org.junit.Test;

/** Exercises a MIRROR of AccentColorPreference.parseHex/toHex (62-theme.patch). */
public class AccentLogicTest {
    @Test public void sixDigits() { assertEquals(Integer.valueOf(0xFF64A8FF), AccentLogic.parseHex("#64A8FF")); }
    @Test public void noHash() { assertEquals(Integer.valueOf(0xFF64A8FF), AccentLogic.parseHex("64A8FF")); }
    @Test public void lowercase() { assertEquals(Integer.valueOf(0xFF64A8FF), AccentLogic.parseHex("#64a8ff")); }
    @Test public void uppercaseAndMixed() { assertEquals(Integer.valueOf(0xFFAABBCC), AccentLogic.parseHex("#aAbBcC")); }
    @Test public void shortForm() { assertEquals(Integer.valueOf(0xFFFFCC00), AccentLogic.parseHex("#FC0")); }
    @Test public void shortFormNoHash() { assertEquals(Integer.valueOf(0xFF112233), AccentLogic.parseHex("123")); }
    @Test public void whitespace() { assertEquals(Integer.valueOf(0xFF000000), AccentLogic.parseHex("  #000000 ")); }
    @Test public void emptyNull() { assertNull(AccentLogic.parseHex("")); assertNull(AccentLogic.parseHex("#")); }
    @Test public void wrongLengths() {
        for (String s : new String[] {"#1", "#12", "#1234", "#12345", "#1234567", "#12345678"}) assertNull(s, AccentLogic.parseHex(s));
    }
    @Test public void nonHex() { assertNull(AccentLogic.parseHex("#GGGGGG")); assertNull(AccentLogic.parseHex("#xyz")); }
    @Test public void doubleHash() { assertNull(AccentLogic.parseHex("##fff")); }
    @Test public void alwaysOpaque() { assertEquals(0xFF, AccentLogic.parseHex("#000001") >>> 24); }
    @Test public void toHexRoundTrip() { assertEquals("#64A8FF", AccentLogic.toHex(0xFF64A8FF)); assertEquals("#000000", AccentLogic.toHex(0)); }
    @Test public void roundTripAll() {
        for (int c : new int[] {0x000000, 0xFFFFFF, 0x123456, 0xABCDEF})
            assertEquals(Integer.valueOf(c | 0xFF000000), AccentLogic.parseHex(AccentLogic.toHex(c)));
    }
    /** BUG: Integer.parseInt accepts a sign, so "+FFFFF" and "-FFFFF" are taken as colors. */
    @Test public void rejectsSignedInput() {
        assertNull("+FFFFF accepted", AccentLogic.parseHex("#+FFFFF"));
        assertNull("-FFFFF accepted", AccentLogic.parseHex("#-FFFFF"));
    }
}
