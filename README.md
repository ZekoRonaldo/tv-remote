# TV Remote

An offline infrared remote for a Samsung TV, built for the POCO F7 (onyx, 25053RT47C) running a custom AOSP ROM, and aimed at a Samsung CU7000 55".

- Kotlin, Jetpack Compose, Material 3, MVVM.
- `android.hardware.ConsumerIrManager` only. Samsung32 protocol, 38 kHz.
- No `INTERNET` permission, no analytics, no network code of any kind.
- Package `com.personal.samsungirremote`, app name "TV Remote", minSdk 26, targetSdk/compileSdk 35.

## What was actually run, and what was not

Built and tested on a Linux machine with JDK 17, Android SDK platform 35, build-tools 35.0.0 and Gradle 8.9:

| Check | Result |
| --- | --- |
| `./gradlew testDebugUnitTest` | **passed**, 27 tests, 0 failures |
| `./gradlew assembleDebug` | **passed**, `app-debug.apk`, 17,345,883 bytes |
| APK inspected with `aapt2 dump badging` | package `com.personal.samsungirremote`, label "TV Remote", minSdk 26, targetSdk 35, only `TRANSMIT_IR` requested, `android.hardware.consumerir` declared **not required** |
| `./gradlew assembleRelease` (R8 on) | **not verified.** `compileReleaseKotlin` compiles; the minification step killed the Gradle daemon on a 2 GB machine. That is a memory limit of this build machine, not a compile error. GitHub's runners have more memory, so the workflow runs it as its last step. |

Never run, and cannot be run without the phone and the TV:

- Nothing in this project has been installed on a phone.
- No IR frame has ever been sent to a TV.
- No button has been confirmed to work on a CU7000.
- The no-emitter diagnostic screen has never been seen on a device.

If `assembleRelease` fails on the runner, the download link is already published before that step runs, so the debug APK still arrives.

## Requirements

- JDK 17 (AGP 8.7.3 requires it).
- Android SDK platform 35 and build-tools 35.0.0. Set `ANDROID_HOME`, or create `local.properties` with `sdk.dir=/path/to/Android/sdk`.
- No other setup: the Gradle wrapper is committed.

## Build

```bash
# debug APK, the one you install while testing
./gradlew assembleDebug
# app/build/outputs/apk/debug/app-debug.apk

# unit tests
./gradlew testDebugUnitTest

# release APK with R8 (unsigned unless keystore.properties exists)
./gradlew assembleRelease
```

## Signing a release APK

```bash
keytool -genkeypair -v \
  -keystore tvremote-release.jks \
  -alias tvremote \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -storepass 'CHANGE_ME' -keypass 'CHANGE_ME' \
  -dname "CN=TV Remote, O=Personal, C=EG"

# Option A: let Gradle sign it. Create keystore.properties in the project root:
#   storeFile=/absolute/path/tvremote-release.jks
#   storePassword=CHANGE_ME
#   keyAlias=tvremote
#   keyPassword=CHANGE_ME
./gradlew assembleRelease
# app/build/outputs/apk/release/app-release.apk

# Option B: sign the unsigned APK yourself
$ANDROID_HOME/build-tools/35.0.0/apksigner sign \
  --ks tvremote-release.jks --ks-key-alias tvremote \
  --out app-release-signed.apk app/build/outputs/apk/release/app-release-unsigned.apk

# confirm the signature
$ANDROID_HOME/build-tools/35.0.0/apksigner verify --print-certs app-release-signed.apk
```

Keep the keystore and its passwords off GitHub. `.gitignore` already excludes `*.jks`, `*.keystore` and `keystore.properties`.

## Install

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## GitHub Actions

`.github/workflows/build-debug.yml` runs on every push to `main`, on every pull request and on demand:

1. JDK 17, Gradle cache.
2. `testDebugUnitTest` with `-PversionCodeOverride=<run number>` and `-PversionNameOverride=0.<run number>`, so every build installs over the last one.
3. `assembleDebug`.
4. Uploads the APK as a workflow artifact.
5. On `main` only: publishes a release tagged `debug-0.<run number>` with the APK attached. The download link is then stable per build:
   `https://github.com/<owner>/<repo>/releases/download/debug-0.<N>/tv-remote-debug-0.<N>.apk`
6. Last: `assembleRelease`, so a minification problem shows up as a red run after the APK is already published.

A `concurrency` group cancels superseded runs on the same branch, so a burst of commits does not queue up a pile of builds. Pull requests never publish a release, so a PR cannot replace the download link on the phone.

## Diagnostics: what it is for, and what the adb checks mean

Diagnostics is the first screen to open, because it answers one question before any button matters: **does this ROM expose an IR emitter at all?** If it does not, no app can send infrared on this phone, and everything else here is decoration.

What the screen shows, top to bottom:

- **Emitter state.** One of three, in plain words:
  - *Emitter ready*: `getSystemService(CONSUMER_IR_SERVICE)` returned a manager and `hasIrEmitter()` is true. The app will send.
  - *No consumer IR service on this ROM*: the system service returned null. The ROM has no consumer IR service registered, so there is nothing to talk to.
  - *Service present, no emitter*: the service exists but `hasIrEmitter()` is false, which normally means the `consumerir` HAL is missing, failed to start, or is not permitted by the ROM's sepolicy.
- **`PackageManager.FEATURE_CONSUMER_IR`: present or absent.** What the ROM tells apps about itself. A ROM can have the service and still not declare the feature, so this line is a second opinion, not the verdict.
- **Carrier ranges.** What the HAL says it can transmit at, for example `30000-56000 Hz`. `none reported by the IR HAL` means it did not answer, and the app then assumes 38 kHz.
- **Frequency used.** 38000 Hz when a reported range covers it, otherwise the nearest reported edge. This is the number actually handed to the emitter on every frame.
- **Last transmit error**, if the emitter has thrown on a send. An empty line means no error was seen.
- **Every `Build` field** the ROM reports: manufacturer, brand, model, device, product, hardware, board, display, build id, type, tags, fingerprint, Android release, SDK level, security patch. This is what identifies the ROM when something needs reporting to its maintainer.
- **Your TV's model code** field. Yours to fill in, for example `UE55CU7000UXZT`. It is stored on the phone and used for nothing else.
- **The adb checks**, selectable so you can copy them.
- **"Send one Power frame and report"**, which sends a single frame on the calling thread and tells you what happened, so a send that throws is visible rather than silent.
- **Not available over IR**, the honest list of what the TV's Bluetooth remote can do and infrared cannot.

### The three adb checks, and how to read them

Run these on a computer with the phone plugged in and USB debugging on:

```
adb shell pm list features | grep consumer
```
Prints `feature:android.hardware.consumerir` when the ROM declares the feature. If nothing prints, the ROM does not advertise consumer IR. Apps that gate on the feature will hide or disable themselves. This alone does not prove the service is missing.

```
adb shell service list | grep consumer_ir
```
Prints a line such as `consumer_ir: [android.hardware.IConsumerIrService]` when the binder service is registered. **If nothing prints, there is no consumer IR service on the ROM at all, and no app can send IR on this phone.** That is a ROM build issue: the device tree is not building the consumerir HAL, or its service is not being started. Nothing in this app can work around it.

```
adb shell dumpsys consumer_ir
```
Asks the service for its own state. With the service present you get its frequency ranges and recent transmissions. `Can't find service: consumer_ir` is the same answer as the previous check, from the other direction.

Two more that help a ROM maintainer, when the service is missing:

```
adb shell ls /vendor/lib64/hw | grep -i -E 'consumerir|ir'
adb logcat -b all | grep -i -E 'consumerir|consumer_ir|IR HAL'
```
The first shows whether the HAL library was built into the vendor image (its name depends on the HAL version the ROM uses). The second shows whether it tried to start and failed.

### What each outcome means for you

- **Emitter ready, and the TV reacts to Power.** The path works. Carry on with the test plan below.
- **Emitter ready, and nothing happens on any button.** The phone sent; the TV did not act. Work through it in this order: try the Diagnostics test frame and read the last error, then point the phone directly at the TV's receiver with nothing in between, then use the scanner, because a code that is right for a 2016 Samsung can be wrong for a CU7000. Do not conclude the emitter is broken until the scanner has tried a range of command bytes.
- **No service, or service with no emitter.** Infrared is not available on this ROM as built. Send the `Build` fields and the adb output to whoever maintains the ROM and ask whether the consumerir HAL is built for `onyx` and started. Until that changes, the app cannot send, and it will keep saying so instead of pretending.

## Test plan

1. **Diagnostics first**, as above: confirm the emitter state and the frequency, and run the adb checks if the app says there is no emitter.
2. **Type the TV model code** in Diagnostics or Settings, for example `UE55CU7000UXZT`. It is only stored for your reference.
3. **Power.** Point the phone at the TV and press Power. If the TV reacts, IR works end to end.
4. **Volume and channel.** Press once, then hold. A held key should repeat about every 110 ms. If a single press double-fires, the TV is seeing two frames; raise `debounceMs` in `HoldRepeater`.
5. **Everything else** in Learn / Test: fire each button and mark Works or Doesn't work. The verdict and any code you edit are saved with DataStore and survive a restart.
6. **Scanner.** For anything that does not respond, open Code scanner, step through command bytes with Next/Previous, and fire each one. When something happens, name it and save it as your own button.
7. **Macros.** Build one (for example Power, wait 1500 ms, Source) and run it.
8. **Export** the JSON from Settings before you change much, so you can get your overrides back.

## Button codes: what is documented and what is a guess

All 38 codes are the published, widely reused Samsung TV set that the specification lists. They are the codes that appear across Samsung remote databases and are the standard ones for this protocol. None of them has been tested against a CU7000, and Samsung has changed individual buttons between years, so treat every one as unverified until you press it.

- **High confidence (the classic set, unchanged for many years):** Power `E0E040BF`, Source `E0E0807F`, Mute `E0E0F00F`, Vol +/- `E0E0E01F` / `E0E0D02F`, Ch +/- `E0E048B7` / `E0E008F7`, the D-pad `E0E006F9` / `E0E08679` / `E0E0A659` / `E0E046B9`, OK `E0E016E9`, digits `0`-`9`, the four colour keys, and Play/Pause/Stop/Rewind/Fast-forward.
- **Medium confidence (present in the published sets, but most likely to differ by model year or region):** Back `E0E01AE5`, Exit `E0E0B44B`, Menu `E0E058A7`, Home/Smart Hub `E0E09E61`, Info `E0E0F807`, Guide `E0E0F20D`, Tools `E0E0D22D`.
- **Not guessed at all:** there are no invented codes here. Anything extra (Samsung TV Plus, Netflix, Prime, Ambient, Game bar, Settings) is left to the scanner, which walks all 256 command bytes on address `E0E0` so you can find what your TV actually answers to.

The codes live in one file, `app/src/main/assets/ir_codes.json`, so a change there needs no UI work. Every code in that file is checked at load time: it must be eight hex digits, on the Samsung32 form, and its two low bytes must be a command and its inverse. A typo shows up as a clear message instead of a dead button. At runtime you can override any code on the Learn / Test screen without rebuilding.

## Screens

- **Remote.** One screen, no scrolling for the core keys: Power / Source / Mute, a circular D-pad with OK, Vol and Ch rockers, Back / Home / Menu, a number pad in a bottom sheet, and a collapsible row of colour and media keys. Landscape rearranges to three columns. Edge-to-edge with insets, 48 dp minimum touch targets, ripple and a press-scale animation.
- **Learn / Test.** Every button with its code, a Fire button, and a Works / Doesn't work / Untested verdict. Edit a code, use the default again, or clear your overrides.
- **Code scanner.** Steps through command bytes 0x00-0xFF on address 0xE0E0, shows the full hex code, says when a code is already a known button, fires it, and saves a named code as your own button.
- **Macros.** Named lists of codes with a delay after each step, run from one button.
- **Settings.** Theme (dark default, light, AMOLED, or follow the system), dynamic colour, haptics, keep-screen-awake, hardware volume keys, TV model code, JSON export/import, clear overrides.
- **Diagnostics.** Emitter state, whether the ROM reports `FEATURE_CONSUMER_IR`, the carrier ranges the HAL reports, the frequency actually used, the last transmit error, every `Build` field, the adb checks, and the list of things a Bluetooth Smart remote can do that IR cannot.

## Behaviour details

- **Startup check.** `getSystemService(CONSUMER_IR_SERVICE)`; null or `hasIrEmitter() == false` shows a full-screen diagnostic with the Build fields and the adb commands. Nothing crashes and no button pretends to work. You can still open the app to read the diagnostics.
- **Frequency.** `getCarrierFrequencies()`; 38000 Hz if a reported range covers it, otherwise the nearest reported edge, otherwise 38000 Hz with the Diagnostics screen saying no range was reported.
- **Frame.** Header 4500/4500 us, bit mark 560 us, one 1690 us, zero 560 us, trailing mark 560 us, 32 data bits MSB first. Built by one encoder from the 32-bit code; no pattern array is hard-coded.
- **Hold to repeat.** Volume, channel, D-pad, rewind and forward resend every 110 ms while held and stop on release. A press of the same code inside 60 ms is ignored.
- **Threading.** Frames are sent on a single background thread; the UI never blocks.
- **Haptics** on every press, toggleable. **Keep screen awake** is a setting, off by default. **Hardware volume keys** can send Vol +/- while the app is in front, off by default.

## Project layout

```
app/src/main/assets/ir_codes.json          every button code, editable without touching UI code
app/src/main/java/com/personal/samsungirremote/
  TvRemoteApp.kt                           Application, owns the container
  MainActivity.kt                          edge-to-edge, theme, hardware volume keys
  ir/Samsung32.kt                          encoder, decoder, checksum, hex parse/format
  ir/FrequencySelection.kt                38 kHz or the nearest supported edge
  ir/HoldRepeater.kt                       press, repeat every 110 ms, 60 ms debounce
  ir/TvRemoteRepository.kt                 the only class that touches ConsumerIrManager
  data/CodeCatalog.kt                      catalog model, loader, validation
  data/CatalogRepository.kt                reads assets/ir_codes.json
  data/AppSettings.kt                      settings model
  data/SettingsRepository.kt               DataStore settings
  data/UserData.kt                         overrides, custom buttons, macros, backup format
  data/UserDataRepository.kt               DataStore user data, export/import
  data/AppContainer.kt                     wiring
  ui/AppRoot.kt                            navigation, top bar, snackbar, no-emitter gate
  ui/RemoteScreen.kt                       the remote
  ui/LearnTestScreen.kt                    fire, edit, Works / Doesn't work
  ui/ScannerScreen.kt                      the 0x00-0xFF scanner
  ui/MacrosScreen.kt                       macros
  ui/SettingsScreen.kt                     settings, export/import
  ui/DiagnosticsScreen.kt                  diagnostics
  ui/NoEmitterScreen.kt                    the full-screen no-IR explanation
  ui/components/                           key button, D-pad, rocker
  ui/theme/Theme.kt                        dark, light, AMOLED, dynamic colour
  vm/                                      ViewModels
app/src/test/java/...                      Samsung32, catalog, frequency, hold repeat, backup JSON
```

## Unit tests

- `Samsung32Test`: 67-entry pattern, encode/decode round trip, header and bit timings, command XOR inverse, `build()`, malformed frames rejected, hex parsing.
- `CodeCatalogParserTest`: the shipped asset loads, all 38 buttons present, the documented codes match, every code is a valid Samsung32 frame on address E0E0, hold is set on exactly the repeat keys, a non-hex code, a missing inverse and a duplicate id are each refused.
- `FrequencySelectionTest`: 38 kHz when covered, nearest edge otherwise, 38 kHz assumed when the HAL reports nothing.
- `HoldRepeaterTest`: one frame on press then one per 110 ms, no repeat for a non-hold key, a press inside 60 ms ignored, different codes not debounced against each other.
- `BackupFileTest`: export/import round trip, unknown keys from a newer version tolerated.

## Known limits

- The CU7000's own remote is Bluetooth. Voice, pointer/air-mouse movement, motion gestures and Bluetooth pairing cannot be done over IR, and this app does not pretend to offer them.
- Codes are only proven when a TV responds. The scanner exists because the published set is not a guarantee for one specific model.
- The app cannot detect whether the TV received a frame; IR is one-way.
