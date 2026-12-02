# Ohanyan Educational Complex apps

Mobile apps for Ohanyan Educational Complex, backed by the school's SchoolM
portal (`ohanyan.schoolm.store`).

| Directory | App | Package |
|---|---|---|
| [`android-parent/`](android-parent/) | **Ohanyan's Parent** (Օհանյան ԿՀ), Android | `io.github.naqoyqatsi.ohanyan.parent` |
| [`pwa-parent/`](pwa-parent/) | **Ohanyan's Parent**, installable web app (Android, iPhone, desktop) | — |

A student app, **Ohanyan's Student** (`io.github.naqoyqatsi.ohanyan.student`), is planned.

These are independent, unofficial apps made by a parent; they are not
products of SchoolM or the school. Licensed under the GNU GPL v3 or later
(see [`LICENSE`](LICENSE)).

F-Droid packaging (build recipe and release steps) is in [`fdroid/`](fdroid/).

Release APKs built with each app's `build-next.sh` are collected in `apk/`
(git-ignored).
