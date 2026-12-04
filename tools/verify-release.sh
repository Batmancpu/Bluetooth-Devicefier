#!/usr/bin/env bash
set -euo pipefail
umask 077
: "${T700_KEYSTORE_BASE64:?missing permanent keystore}"
: "${T700_KEYSTORE_PASSWORD:?missing keystore password}"
: "${T700_KEY_ALIAS:?missing key alias}"
: "${T700_KEY_PASSWORD:?missing key password}"
: "${T700_CERT_SHA256:?missing pinned cert fingerprint}"
test "${T700_KEY_BACKUP_CONFIRMED:-}" = true
expected="$(printf '%s' "$T700_CERT_SHA256" | tr -d ':' | tr '[:upper:]' '[:lower:]')"
[[ "$expected" =~ ^[a-f0-9]{64}$ ]]
test "$T700_KEY_ALIAS" != androiddebugkey
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
printf '%s' "$T700_KEYSTORE_BASE64" | base64 -d > "$work/key.p12"
sdk="$ANDROID_HOME/build-tools/35.0.0"
version="$(sed -nE 's/^[[:space:]]*versionName = "([0-9]+\.[0-9]+\.[0-9]+)"$/\1/p' companion/build.gradle.kts)"
code="$(sed -nE 's/^[[:space:]]*versionCode = ([0-9]+)$/\1/p' companion/build.gradle.kts)"
[[ "$version" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]
[[ "$code" =~ ^[1-9][0-9]*$ ]]
mkdir -p release-output
apk="release-output/T700-Companion-v$version.apk"
"$sdk/zipalign" -P 16 -f 4 "$1" "$work/aligned.apk"
"$sdk/apksigner" sign --ks "$work/key.p12" --ks-type PKCS12 --ks-key-alias "$T700_KEY_ALIAS" \
  --ks-pass env:T700_KEYSTORE_PASSWORD --key-pass env:T700_KEY_PASSWORD --out "$apk" "$work/aligned.apk"
"$sdk/zipalign" -c -P 16 4 "$apk"
"$sdk/apksigner" verify --min-sdk-version 26 --verbose --print-certs "$apk" > "$work/cert.txt"
actual="$(sed -n 's/^Signer #1 certificate SHA-256 digest: //p' "$work/cert.txt")"
test "$actual" = "$expected"
printf 'Verified release certificate SHA-256: %s\n' "$actual"
test "$(grep -c 'certificate SHA-256 digest:' "$work/cert.txt")" = 1
! grep -qi 'CN=Android Debug' "$work/cert.txt"
"$sdk/aapt" dump badging "$apk" > "$work/badging.txt"
grep -F "package: name='io.github.batmancpu.watchcompanion' versionCode='$code' versionName='$version'" "$work/badging.txt"
grep -Fx "sdkVersion:'26'" "$work/badging.txt"
grep -Fx "targetSdkVersion:'35'" "$work/badging.txt"
"$sdk/aapt" dump permissions "$apk" > "$work/permissions.txt"
# Deny any permission beyond the watch-only baseline, including transitive additions.
while IFS= read -r permission; do
  case "$permission" in
    android.permission.BLUETOOTH|android.permission.BLUETOOTH_ADMIN|android.permission.ACCESS_FINE_LOCATION|android.permission.ACCESS_COARSE_LOCATION|android.permission.BLUETOOTH_SCAN|android.permission.BLUETOOTH_CONNECT|io.github.batmancpu.watchcompanion.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION) ;;
    *) echo "Unexpected permission: $permission" >&2; exit 1 ;;
  esac
done < <(sed -n "s/^uses-permission: name='\([^']*\)'.*/\1/p" "$work/permissions.txt")
grep -F "android.permission.BLUETOOTH_SCAN" "$work/permissions.txt"
grep -F "android.permission.BLUETOOTH_CONNECT" "$work/permissions.txt"
"$sdk/aapt" dump xmltree "$apk" AndroidManifest.xml > "$work/manifest.txt"
! grep -q 'BIND_NOTIFICATION_LISTENER_SERVICE' "$work/manifest.txt"
printf '%s\n' "$version" > release-output/version
printf '%s\n' "$code" > release-output/version-code.txt
(cd release-output; sha256sum "$(basename "$apk")" > "$(basename "$apk").sha256")
