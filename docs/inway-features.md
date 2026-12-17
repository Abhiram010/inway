# inway features

Design: https://claude.ai/artifact/LtTCuGjGhL5oANwn55tWjP (private)

Status:
- **Engine**: Chromium or Cromite already has it. Needs checking on the phone.
- **Small**: a default, setting or small change.
- **Big**: new Android screens or behaviour.

Nothing here is verified until it runs on a phone.

## Rule

Every browser setting stays. The new design adds to them and hides nothing for good.

## Stage 1: first APK

| Feature | Status |
|---|---|
| Ad and tracker blocking | Engine |
| Crash reports, metrics, experiments off | Engine |
| Google service addresses blocked | Written, not yet compiled |
| Safe Browsing off, Google API keys blank | Written, not yet compiled |
| "Google in English" search removed | Written, not yet compiled |

## Stage 2: quick wins

| Feature | Status |
|---|---|
| Custom DNS (DNS over HTTPS) | Engine |
| Extensions (experimental, turned on in developer options) | Engine |
| Bitwarden through Android autofill | Engine |
| Toolbar at the bottom | Engine |
| Private tabs, bookmarks, history, downloads, find in page, desktop site | Engine |
| Lock private tabs with fingerprint or device lock | Small |
| Choose your search engine (all choices stay) | Engine |
| DuckDuckGo as the default search | Small |
| inway name, icon and package id | Small |
| Delete browsing data as one sheet | Small |

## Stage 3: the inway look

| Feature | Status |
|---|---|
| Full screen, handle that hides on scroll | Big |
| Pull-up bar: back/forward, address, reload, read mode, menu | Big |
| Apple-style screens, simple menu, matching top buttons | Big |
| Theme color | Big |
| New tab: edit shortcuts and background | Big |
| Search suggestions, offline page with illustration | Big |
| First launch, site info, permission sheets, long-press menu | Big |
| Read mode: page color, font, size, spacing, width, alignment | Big |

## Stage 4: Arc-style features

Organize
- Spaces
- Favorites and pinned tabs
- Auto-archive unused tabs

View
- Split view, top and bottom
- Peek at a link
- Small window for links from other apps
- Picture in picture

Shortcuts and tweaks
- Swipe the handle for a new tab or the last tab
- Command bar
- Your own CSS and JavaScript per site

All Big, except picture in picture (Engine).

## Stage 5: AI with your own key

| Feature | Status |
|---|---|
| Provider: Anthropic, OpenAI, Mistral, OpenRouter, Ollama, custom | Big |
| Find with AI, summarize page, only when asked | Big |
| Key stored on the phone only | Big |
| Local model on your own computer (Ollama) | Big |
| Local model running on the phone itself | Big |
