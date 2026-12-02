# F-Droid

`io.github.naqoyqatsi.ohanyan.parent.yml` is the build recipe for
[fdroiddata](https://gitlab.com/fdroid/fdroiddata). F-Droid reads it from its
own repository, not from here; this copy is what gets submitted.

The store listing (texts, icon, changelogs, screenshots) lives in
`android-parent/app/fastlane/metadata/android/`, where F-Droid picks it up
from the source.

## Releasing

1. `android-parent/build-next.sh` — bumps the version and builds the APK.
2. Add `android-parent/app/fastlane/metadata/android/{en-US,hy-AM}/changelogs/<versionCode>.txt`.
3. Commit, tag the commit `v<versionName>` (e.g. `v1.6`) and push the tag.
   F-Droid's checker finds new `v*` tags and builds them.

## Submitting (first time)

1. Fork https://gitlab.com/fdroid/fdroiddata and add the recipe as
   `metadata/io.github.naqoyqatsi.ohanyan.parent.yml`.
2. Optionally test locally: `fdroid readmeta`, `fdroid lint`, `fdroid build -v -l io.github.naqoyqatsi.ohanyan.parent`.
3. Open a merge request; reviewers may ask for changes.
