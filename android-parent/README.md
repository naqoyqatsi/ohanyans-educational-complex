# Ohanyan's Parent (Օհանյան Ծնող)

A native Android app (Kotlin + Jetpack Compose) for parents at Ohanyan
Educational Complex, backed by the `ohanyan.schoolm.store` portal API.

Application ID and Kotlin package `io.github.naqoyqatsi.ohanyan.parent`; the
planned student app pairs with it as **Ohanyan's Student**
(`io.github.naqoyqatsi.ohanyan.student`). This is an independent, unofficial app,
not a SchoolM or school product. Licensed under GPL-3.0-or-later (see `../LICENSE`).

- **Children** — the start screen lists the parent's children. Adding a child
  is a large button in the empty state; afterwards it sits in the ⋮ menu with
  Settings and About.
- **Add child** — full name, portal username and password. The credentials are
  checked against the portal before saving, then kept on the device encrypted
  with an Android Keystore key (`data/Crypto.kt`, `data/ChildStore.kt`).
- **Edit child** — from the child screen's menu; the same form, filled in.
  Changed credentials are checked against the portal before saving; switching
  to another account drops the cached data of the old one.
- **Child** — two tabs:
  - **Դասացուցակ (Schedule)** — the lessons of one weekday, today by default.
    Each lesson shows its bell times, computed in `ScheduleTab.kt` (first lesson
    09:00, 40-minute lessons, 5-minute breaks). When today is
    selected, the lesson in progress is highlighted. The share button sends that day's
    numbered lessons with their times as plain text.
  - **Տնային (Homework)** — homework for one date, today by default; a week
    strip and a date picker choose another date.
    The share button sends that day's homework as plain text (header with the
    child and date, then each subject and its description).
- **Offline** — every successful schedule and homework response is kept on the
  device, encrypted with the same Keystore key (`data/Cache.kt`). A child's
  screen shows the cached copy at once and refreshes it in the background; when
  the network or server fails, the cached copy stays with an "Offline · updated …"
  banner. Both tabs support pull-to-refresh, including from an error screen.
- **About** — from the ⋮ menu: the installed package (version, package ID,
  server, install/update dates), a link to the source on GitHub and a note
  that the app is open source, made by a parent for parents.
- **Settings** — main screen: the children list (default) or one child's
  screen, opened at launch over the list, so back still reaches the menu. UI language: Armenian (default) or English; theme: System
  (default), Light, Dark or Solarized (light). Both stored in
  `data/settings/Settings.kt`; color schemes are in `ui/theme/Theme.kt`. All copy lives in `ui/Strings.kt` (`EnStrings`,
  `HyStrings`), read in composables through `Str`. In English, subject titles
  are translated through the dictionary in `ui/Subjects.kt`; homework text
  written by teachers is shown as written.

Each child signs in with their own token; when a token is rejected (401) the
app signs in again with the stored credentials and retries once.

## Build / run

Requires the Android SDK (platform 37) and JDK 17.

```bash
./build-next.sh                # bump version (1.2 -> 1.3, versionCode + 1), build, copy to ../apk/
./build-next.sh 2.0            # same, with an explicit versionName
./gradlew assembleRelease      # app/build/outputs/apk/release/app-release.apk
./gradlew installRelease       # build and install on the connected device
```

`build-next.sh` writes `../apk/ohanyans-parent-<versionName>.apk` (the
repository's top-level `apk/`, git-ignored) and puts the version back if the
build fails.

The release build is signed with the debug key so it installs directly.
AGP 9.5, Kotlin 2.4, `minSdk` 26, `targetSdk` 36, `compileSdk` 37.

The API host lives in `app/build.gradle.kts` as `API_BASE_URL`
(`https://ohanyan.schoolm.store/api/am/`). Change the host (and the `am` locale
segment) to target another instance.

## API contract (observed)

The backend is Laravel + Sanctum. The app uses the **token API** under
`/api/{lang}/…`; the website itself uses a parallel cookie/session (Inertia)
layer under `/{lang}/…`.

| Call | Method & path | Notes |
|---|---|---|
| Login | `POST /api/am/login` | Body `{user_name, password}`. 401 `{"message":"Invalid credentials"}`, 422 on missing fields. |
| Logout | `POST /api/am/logout` | Bearer-authenticated. |
| Schedule | `GET /api/am/schedule` | `{"schedule": [grid rows]}` (see below). |
| Homework | `GET /api/am/task?monthId=12` | Bare array of tasks for that month. |

### Schedule shape

The `schedule` array holds the rows. Row 0 is the header (`"0"` = corner label string,
`"1".."5"` = weekday headers `{id,title}`); each later row is a period
(`"0"` = period `{id,title}`, `"1".."5"` = subject `{id,title}` or absent).
Parsed into `ScheduleGrid` in `data/model/Schedule.kt`.

### Homework shape

```json
[{ "id": 687432, "title": "Մաթեմատիկա VI", "description": "<p>…</p>", "date": "2026-12-01", "href": "task/687432" }]
```

`monthId` is the calendar month (verified: 11 and 12 both return that month's
tasks).

`description` is an HTML fragment, rendered via `HtmlCompat` in `HtmlText`.

## Login token

Signing in and `Authorization: Bearer <token>` are confirmed working with real
accounts. `findToken()` (`data/model/Auth.kt`) accepts `token`, `access_token`,
`accessToken` or `plainTextToken`, at the top level or inside
`data`/`authorisation`.


## Structure

```
app/src/main/java/io/github/naqoyqatsi/ohanyan/parent/
  SchoolApp.kt            Application + service locator
  MainActivity.kt         navigation: children → add / child → edit
  data/
    Crypto.kt             Keystore AES-GCM
    Cache.kt              encrypted per-child cache of API responses
    ChildStore.kt         encrypted list of children
    Repository.kt         per-child auth, re-login on 401
    net/                  ApiService, Retrofit
    model/                Auth, Child, Schedule, Task
    settings/             language and theme preferences
  ui/
    children/             start screen
    add/                  add / edit child form
    child/                child screen: ScheduleTab, HomeworkTab, ViewModel
    settings/             language and theme pickers
    about/                package info: version, package ID, server, install dates
    Common.kt             Panel, Avatar, SegmentedTabs, DayCell, states
    Strings.kt            English and Armenian copy, date names
    Subjects.kt           Armenian → English subject dictionary
    Errors.kt             AppError, mapped to text at render time
    theme/
```
