# Releasing

Pushing a tag like `v1.0` triggers `.github/workflows/release.yml`, which builds every
platform and attaches the results to a GitHub Release automatically. You can also run it
manually from the **Actions** tab (`workflow_dispatch`). Tags don't need three numeric
parts — `v1.0`, `v1`, and `v1.0.0` all work.

```
git tag v1.0
git push origin v1.0
```

## What gets built, and where it comes from

| Platform | Job | Output | Needs secrets? |
|---|---|---|---|
| Windows | `desktop-installer` | `SonicRunner-WindowsInstaller-X.Y.exe` — real installer, bundles its own Java runtime | No |
| macOS | `desktop-installer` | `SonicRunner-MacOSInstaller-X.Y.dmg` — bundles its own Java runtime | No |
| Debian/Ubuntu Linux | `desktop-installer` | `SonicRunner-DebianLinuxInstaller-X.Y.deb` — bundles its own Java runtime | No |
| Any other platform (Fedora, Arch, macOS/Windows without an installer, etc.) | `desktop-legacy` | `SonicRunner-AllPlatforms-X.Y.jar` (needs a JRE installed) | No |
| Android | `android` | `SonicRunner-Android-X.Y.apk` | No (falls back to debug signing — see below) |

Everything builds and publishes with zero configuration. The Windows/macOS/Debian
installers are built with `jpackage` (bundled with the JDK), which packages a private,
trimmed-down Java runtime *inside* the installer — the person downloading it does not
need Java installed, and never sees a JVM. This does mean those three builds need to run
on OS-matched runners (`jpackage` can't cross-compile the way the project's `construo`
setup can), so unlike the other jobs this one uses a 3-way OS matrix instead of a single
`ubuntu-latest` runner.

The `.deb` installer only works on Debian, Ubuntu, and close derivatives — it will not
install on Fedora, openSUSE, Arch, etc. There's no universal Linux package built here
(that would mean adding an AppImage or Flatpak pipeline, which isn't set up); anyone on
a non-Debian distro should install a JRE and run the `AllPlatforms` jar instead
(`java -jar SonicRunner-AllPlatforms-X.Y.jar`), which works on any OS with Java 17+.

## Android signing (optional, recommended before a real release)

Without secrets, `android:assembleRelease` automatically falls back to the Android
debug keystore (see `android/build.gradle`), so the APK is still installable — just not
suitable for the Play Store, and every CI run effectively re-signs with a fresh identity
unless you fix the debug keystore too.

To sign properly, generate a keystore once:
```
keytool -genkey -v -keystore release.keystore -alias sonicrunner -keyalg RSA -keysize 2048 -validity 10000
```
then add these repo secrets (**Settings → Secrets and variables → Actions**):
- `ANDROID_KEYSTORE_BASE64` — output of `base64 -i release.keystore`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

## iOS

Not part of the automated pipeline. The project still uses `ios-moe` (Multi-OS Engine)
to target iOS, and those files are untouched in the repo if you want to build manually
in Xcode — but MOE hasn't had a meaningful update in years, and its native-image build
step (`moeMainReleaseArm64IphonesimulatorNativeImage`, via an old GraalVM Substrate/SVM
integration) fails outright against current Xcode/iOS SDK versions on GitHub's macOS
runners, with no known fix. Automating a build that reliably fails isn't useful, so it
was removed rather than left as permanently red CI. If you want to pursue this further
yourself, the first thing worth trying is pinning an older Xcode version on the runner
(`sudo xcode-select -s /Applications/Xcode_<version>.app`, if an old enough one is
available on the image) to match whatever toolchain MOE 2.0.0-beta1 was actually built
against — but this is genuinely unverified and may not be worth the effort compared to
a modern alternative iOS backend for libGDX.
