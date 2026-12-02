# Ohanyan's Parent (Օհանյան ԿՀ), web app

An installable web app (PWA) for parents at Ohanyan Educational Complex: the
same screens and data as the Android app in [`../android-parent`](../android-parent/),
for any phone with a modern browser, iPhones included. Plain HTML, CSS and
JavaScript modules: no dependencies, no build step.

This is an independent, unofficial app, not a SchoolM or school product.
Licensed under GPL-3.0-or-later (see `../LICENSE`).

## Features

The same as the Android app (see its README for details):

- **Children** — the start screen: the parent's children, then every child's
  notifications merged into one list. Only as many notifications as fit on the
  first screen are shown; "Show all" opens the full list.
- **Add / edit child** — full name, portal username and password, checked
  against the portal before saving.
- **Child** — four tabs: **Schedule** (one weekday, the lesson in progress
  highlighted, bell times from 09:00 with 40-minute lessons and 5-minute breaks),
  **Homework** (one date, with a week strip and the browser's date picker),
  **Journal** (marks for one month) and **Absences** (missed lessons per subject
  for one semester). Schedule and homework can be shared as plain text.
- **Offline** — every successful response is kept on the device; a screen shows
  the cached copy at once, refreshes it, and keeps it with an
  "Offline · updated …" banner when the network or server fails. Pull down to refresh.
- **Settings** — main screen (children list or one child), theme (System,
  Light, Dark, Solarized). The app is in Armenian only.
- **About** — version, server, whether the browser keeps the app's data
  persistently, and a link to the source.

On a phone with no share sheet in the browser, Share copies the text to the
clipboard instead.

## Installing

Open the app's address in the phone's browser, then:

- **Android (Chrome)** — menu ⋮ → *Install* (some versions show *Add to Home
  screen*, then *Install*). Choose *Install*, not *Create shortcut*: a shortcut
  opens the site in a browser tab, with the address bar.
- **iPhone (Safari)** — Share → *Add to Home Screen*.

Installed, it opens full screen like a native app. On iPhone, install it to the
home screen: Safari may clear the data of sites that are only visited in the
browser after a few weeks without use, which would remove the added children.

## Running locally

Any static file server works. Service workers need `localhost` or HTTPS:

```bash
cd pwa-parent
python3 -m http.server 8000      # http://localhost:8000/
npm test                         # parser, date and string tests (Node 20+)
```

**`test/mock.html`** runs the app against canned portal data instead of the
real server: any username and password sign in, and the console's
`mockApi.offline = true` simulates losing the network. It shares its storage
with the real page on the same origin, so a child added there must not be used
on `index.html`, which would sign in to the real portal with it.

The service worker serves the app's files from its cache first. While editing,
tick *Update on reload* (DevTools → Application → Service workers), or the
browser keeps showing the cached files.

## Releasing

1. Bump `APP_VERSION` in `version.js`. Browsers check the service worker on each
   launch; a changed version makes them fetch every file again.
2. When adding a file, list it in `FILES` in `sw.js`, or it will not work offline.
3. Publish the directory as is, e.g. with GitHub Pages. All paths are relative,
   so it works from a subdirectory such as `…github.io/ohanyans-educational-complex/pwa-parent/`.

The page must be served over HTTPS. The school portal allows calls from any
origin (`Access-Control-Allow-Origin: *`), so no proxy is needed. If the portal
ever restricts that, the web app stops working while the Android app is unaffected.

## Security

- Credentials and cached responses are kept in IndexedDB, encrypted with
  AES-GCM under a non-extractable Web Crypto key (`js/storage.js`). Scripts on
  the page can use the key but cannot read it out, so a copy of the browser's
  files alone does not reveal the passwords. This is weaker than the Android
  Keystore: anything that runs script on this origin can decrypt.
- Homework and notification texts are HTML written by teachers. `richText` in
  `js/ui.js` rebuilds them from an allow-list of formatting tags, dropping every
  attribute except web, mail and phone link targets.
- `index.html` sets a Content Security Policy: scripts and styles only from the
  app's own origin, network calls only to the portal.
- Calls go straight from the phone to the portal; there is no server of ours.

## Structure

```
index.html              page shell, CSP, manifest and icon links
manifest.webmanifest    install metadata
version.js              APP_VERSION, read by the page and the service worker
sw.js                   offline cache of the app's own files
css/app.css             the three color schemes and all styles
icons/                  SVG sources and rendered PNGs (rsvg-convert)
js/
  app.js                hash router, rendering, theme, service worker registration
  context.js            what screens share: copy, navigation, refresh
  storage.js            IndexedDB + Web Crypto: children, response cache; preferences
  repository.js         portal API: per-child tokens, re-login on 401, caching
  models.js             response parsers (schedule, tasks, journal, absences, notifications)
  viewmodels.js         notification list and per-child loaders, cached-then-fresh
  strings.js            Armenian copy, date names
  subjects.js           subject title cleanup
  dates.js              "yyyy-MM-dd" date helpers
  ui.js                 element builder, icons, panels, sanitizer, menus, pull-to-refresh
  screens/              children, notifications, child (four tabs), add/edit, settings, about
test/
  models.test.js        node --test
  mock.html, mock-api.js
```

Screens are functions that rebuild their DOM on every state change; the shell
batches changes to one render per frame and keeps scroll positions. The add/edit
form renders once and updates itself, so typing never loses focus.

The API calls, response shapes and token handling are the Android app's; see
"API contract" in [`../android-parent/README.md`](../android-parent/README.md).
