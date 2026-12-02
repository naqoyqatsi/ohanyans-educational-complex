#!/usr/bin/env bash
# Bumps the app version, builds the release APK and copies it to ../apk.
#
#   ./build-next.sh          1.2 -> 1.3   (last part of versionName + 1)
#   ./build-next.sh 2.0      versionName set to 2.0
#
# versionCode always goes up by one. If the build fails, the version is put back.
set -euo pipefail

cd "$(dirname "$0")"
GRADLE_FILE=app/build.gradle.kts
APK_DIR=../apk
APK_NAME=ohanyans-parent

code=$(sed -nE 's/^\s*versionCode = ([0-9]+)\s*$/\1/p' "$GRADLE_FILE")
name=$(sed -nE 's/^\s*versionName = "([^"]+)"\s*$/\1/p' "$GRADLE_FILE")
if [[ -z "$code" || -z "$name" ]]; then
    echo "versionCode/versionName not found in $GRADLE_FILE" >&2
    exit 1
fi

next_code=$((code + 1))
if [[ $# -ge 1 ]]; then
    next_name=$1
else
    # 1.9 -> 1.10, 1.2.3 -> 1.2.4
    next_name="${name%.*}.$(( ${name##*.} + 1 ))"
    [[ "$name" == *.* ]] || next_name=$((name + 1))
fi

backup=$(mktemp)
cp "$GRADLE_FILE" "$backup"
trap 'cp "$backup" "$GRADLE_FILE"; rm -f "$backup"; echo "Build failed; version left at $name ($code)." >&2' ERR

sed -i -E \
    -e "s/^(\s*versionCode = )[0-9]+\s*$/\1$next_code/" \
    -e "s/^(\s*versionName = )\"[^\"]+\"\s*$/\1\"$next_name\"/" \
    "$GRADLE_FILE"
echo "Version $name ($code) -> $next_name ($next_code)"

./gradlew assembleRelease

trap - ERR
rm -f "$backup"

mkdir -p "$APK_DIR"
out="$APK_DIR/$APK_NAME-$next_name.apk"
cp app/build/outputs/apk/release/app-release.apk "$out"
echo "Built $out"

changelogs=app/fastlane/metadata/android
for locale in en-US hy-AM; do
    [[ -f "$changelogs/$locale/changelogs/$next_code.txt" ]] ||
        echo "Note: add $changelogs/$locale/changelogs/$next_code.txt (F-Droid release notes)."
done
echo "After committing: git tag v$next_name && git push --tags"
