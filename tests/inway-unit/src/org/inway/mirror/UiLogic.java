package org.inway.mirror;

/**
 * MIRRORS: SplitViewCoordinator clamp/ratio (150-split-drag.patch L121-137), double tap reset
 * (L109); InwayBarHandle.onHandleGesture classification (68-pullup.patch L242-266);
 * recents stack offset (160-recents-stack.patch L48-61); inwayTitleTint hue (161 L193-198).
 */
public final class UiLogic {
    /** Split pane. */
    public static final class Split {
        public int available;
        public int height;
        public float ratio = 0.5f;

        public int clampHeight(int h) {
            int min = Math.round(available * 0.2f);
            int max = Math.round(available * 0.8f);
            return Math.max(min, Math.min(max, h));
        }

        public void open(int avail) {
            available = avail;
            ratio = 0.5f;
            height = clampHeight(Math.round(available * ratio));
        }

        public void setPaneHeight(int h) {
            if (available <= 0) return;
            int c = clampHeight(h);
            if (c == height) return;
            height = c;
            ratio = (float) c / available;
        }

        public void doubleTapReset() { setPaneHeight(Math.round(available * 0.5f)); }
    }

    public enum Gesture { OPEN_ROW, CLOSE_ROW, NEW_TAB, LAST_TAB, TAP_TOGGLE }

    public static Gesture classify(float dx, float dy, boolean barAtBottom, int slop) {
        if (Math.abs(dy) > slop && Math.abs(dy) >= Math.abs(dx)) {
            boolean open = barAtBottom ? dy < 0 : dy > 0;
            return open ? Gesture.OPEN_ROW : Gesture.CLOSE_ROW;
        } else if (Math.abs(dx) > slop) {
            return dx < 0 ? Gesture.NEW_TAB : Gesture.LAST_TAB;
        }
        return Gesture.TAP_TOGGLE;
    }

    /** ItemDecoration top offset for card at position pos (px). */
    public static int stackTop(int pos, int cardHeight, float density) {
        if (pos <= 0 || cardHeight <= 0) return 0;
        int visible = Math.max(Math.round(cardHeight * 0.36f), Math.round(150 * density));
        return -Math.max(0, cardHeight - visible);
    }

    public static float tintHue(String seed, boolean incognito) {
        if (incognito) return 270f;
        String key = seed.startsWith("www.") ? seed.substring(4) : seed;
        return (key.hashCode() & 0x7FFFFFFF) % 360;
    }
}
