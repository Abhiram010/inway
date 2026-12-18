# inway unit tests (JVM, no Android)

Run (one command, JDK 17, junit 4.13.2 + hamcrest-core 1.3 found automatically in ~/.gradle):

    ./run.sh

Override jars with `JUNIT=... HAMCREST=... ./run.sh`. Result at last run: 109 tests, 102 pass, 7 fail (the 7 are real bugs, see below).

**Every test here exercises a MIRROR** (a hand-copied version of the pure logic in `src/org/inway/mirror/`),
not the real class, because the real classes import Android/Chromium types. Mirrors can drift: when a patch
changes, update the mirror. Android `Uri` is replaced by a small lenient parser (`MiniUri`); its edge cases
may differ from `android.net.Uri`. Encryption (Keystore) and SharedPreferences are replaced by identity/Map.

| Test | Mirror | Source patch / class |
|---|---|---|
| HomeLogicTest | HomeLogic | patches/60-home.patch, InwayHomeView (fixUrl, nameFromUrl, letterOf, add/limit, load cap, background clamp) |
| AccentLogicTest | AccentLogic | 62-theme.patch, AccentColorPreference.parseHex/toHex |
| SummarizeSettingsLogicTest | SummarizeSettingsLogic | 50-summarize.patch + 65-ai.patch, SummarizeSettings (presets, load migration, save key wipe, sameServer, normalizeBaseUrl) |
| SpacesLogicTest | SpacesLogic | 64-spaces.patch, SpacesDialog (age, tidy, favorites, space names) |
| UiLogicTest | UiLogic | /tmp/inway-work/split/150-split-drag.patch (SplitViewCoordinator clamp/ratio), 68-pullup.patch (InwayBarHandle gesture), 160-recents-stack.patch (stack offset), 161-card-style.patch (tint hue) |

Not covered: redirect refusal is native C++ (`redirect_mode = kError` in endpoint_fetcher_android.cc, 65-ai.patch),
so it needs a native/instrumented test. InwayReadStyle only has index clamping (`get()`), which needs SharedPreferences; not mirrored.

To move into the Chromium tree: copy each Test to `chrome/android/junit/src/org/chromium/chrome/browser/...`,
delete the mirror, and call the real classes (make the pure methods package-private/static first, and use
Robolectric for `Uri`). Tests named after real bugs fail until the patch is fixed.
