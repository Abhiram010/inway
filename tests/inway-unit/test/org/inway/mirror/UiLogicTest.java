package org.inway.mirror;

import static org.inway.mirror.UiLogic.*;
import static org.junit.Assert.*;
import org.junit.Test;

/** Exercises MIRRORS of SplitViewCoordinator, InwayBarHandle, TabListCoordinator, card tint. */
public class UiLogicTest {
    private Split split(int avail) { Split s = new Split(); s.open(avail); return s; }

    @Test public void split_opensAt50() { Split s = split(1000); assertEquals(500, s.height); assertEquals(0.5f, s.ratio, 0f); }
    @Test public void split_clampEdges() {
        Split s = split(1000);            // min 200, max 800
        assertEquals(200, s.clampHeight(0));
        assertEquals(200, s.clampHeight(199));
        assertEquals(200, s.clampHeight(200));
        assertEquals(201, s.clampHeight(201));
        assertEquals(800, s.clampHeight(800));
        assertEquals(800, s.clampHeight(801));
        assertEquals(800, s.clampHeight(5000));
        assertEquals(200, s.clampHeight(-50));
    }
    @Test public void split_percentEdges() {
        Split s = split(100);
        s.setPaneHeight(19); assertEquals(20, s.height);
        s.setPaneHeight(20); assertEquals(20, s.height);
        s.setPaneHeight(80); assertEquals(80, s.height);
        s.setPaneHeight(81); assertEquals(80, s.height);
    }
    @Test public void split_ratioTracksDrag() { Split s = split(1000); s.setPaneHeight(300); assertEquals(0.3f, s.ratio, 1e-6f); s.setPaneHeight(9999); assertEquals(0.8f, s.ratio, 1e-6f); }
    @Test public void split_doubleTapResets() { Split s = split(1000); s.setPaneHeight(250); s.doubleTapReset(); assertEquals(500, s.height); assertEquals(0.5f, s.ratio, 1e-6f); }
    @Test public void split_zeroAvailableIgnored() { Split s = new Split(); s.setPaneHeight(100); assertEquals(0, s.height); }
    /** BUG: the ratio is documented as kept while open, but a re-layout with a new available height ignores it. */
    @Test public void split_ratioSurvivesResize() {
        Split s = split(1000); s.setPaneHeight(300);
        float kept = s.ratio;
        s.open(2000);  // same code path as the next show(): ratio reset to 0.5 and never read
        assertEquals("ratio not persisted", kept, s.ratio, 1e-6f);
    }

    @Test public void gesture_tapInsideSlop() {
        assertEquals(Gesture.TAP_TOGGLE, classify(0, 0, true, 20));
        assertEquals(Gesture.TAP_TOGGLE, classify(20, 20, true, 20));
        assertEquals(Gesture.TAP_TOGGLE, classify(-20, 0, false, 20));
    }
    @Test public void gesture_bottomBarPullUpOpens() { assertEquals(Gesture.OPEN_ROW, classify(0, -21, true, 20)); assertEquals(Gesture.CLOSE_ROW, classify(0, 21, true, 20)); }
    @Test public void gesture_topBarPullDownOpens() { assertEquals(Gesture.OPEN_ROW, classify(0, 21, false, 20)); assertEquals(Gesture.CLOSE_ROW, classify(0, -21, false, 20)); }
    @Test public void gesture_horizontal() { assertEquals(Gesture.NEW_TAB, classify(-30, 5, true, 20)); assertEquals(Gesture.LAST_TAB, classify(30, 5, true, 20)); }
    @Test public void gesture_diagonalTieGoesVertical() { assertEquals(Gesture.OPEN_ROW, classify(30, -30, true, 20)); assertEquals(Gesture.NEW_TAB, classify(-31, 30, true, 20)); }
    @Test public void gesture_largeDyWithSmallDxIsVertical() { assertEquals(Gesture.OPEN_ROW, classify(19, -100, true, 20)); }

    @Test public void stack_firstCardNoOverlap() { assertEquals(0, stackTop(0, 800, 2f)); }
    @Test public void stack_overlapKeepsTitleVisible() {
        // height 800, density 2: visible = max(288, 300) = 300 -> -500
        assertEquals(-500, stackTop(1, 800, 2f));
        // height 2000: visible = max(720,300)=720 -> -1280
        assertEquals(-1280, stackTop(3, 2000, 2f));
    }
    @Test public void stack_shortCardNeverPositive() { assertEquals(0, stackTop(1, 100, 2f)); assertEquals(0, stackTop(1, 0, 2f)); assertEquals(0, stackTop(1, -5, 2f)); }

    @Test public void tint_stableAndInRange() {
        for (String s : new String[] {"a.com", "github.com", "", "日本語.jp", "x".repeat(500)}) {
            float h = tintHue(s, false);
            assertTrue(s, h >= 0 && h < 360);
            assertEquals(h, tintHue(s, false), 0f);
        }
    }
    @Test public void tint_wwwIgnored() { assertEquals(tintHue("github.com", false), tintHue("www.github.com", false), 0f); }
    @Test public void tint_incognitoPurple() { assertEquals(270f, tintHue("anything", true), 0f); }
    @Test public void tint_minValueHash() {
        // "polygenelubricants".hashCode() == Integer.MIN_VALUE: the mask keeps the hue non-negative.
        assertEquals(Integer.MIN_VALUE, "polygenelubricants".hashCode());
        assertTrue(tintHue("polygenelubricants", false) >= 0);
    }
    @Test public void tint_differentSitesUsuallyDiffer() { assertNotEquals(tintHue("a.com", false), tintHue("b.org", false), 0f); }
}
