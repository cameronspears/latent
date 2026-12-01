# How Latent works

For developers: building, testing, where the code lives, and how the develop, the looks and live view work. `docs/HANDOVER.md` is the working context for whoever picks the project up next.

## Build and test

Most people should install the ready-made `Latent.apk` from the README. To build it yourself, on a
Mac only (about an hour the first time, mostly a 2.5 GB download), get the code with
`git clone https://github.com/cameronspears/latent.git`, install the requirements below, then:

```bash
tools/setup-toolchain.sh
```

```bash
./build.sh
```

`setup-toolchain.sh` downloads Android NDK r16b plus SDK build-tools 30.0.3 and android-28 into
`~/.latent-toolchain` (about 2.5 GB). `build.sh` produces `Latent.apk`. Requirements:

- JDK 11 for the build (`build.sh` picks it, because `d8` 30.0.3 fails on JDK 21 class files)
- JDK 17 or newer for `setup-toolchain.sh` (the SDK's command-line tools 12.0 need it)
- Rosetta on Apple Silicon (NDK r16b is Intel-only)
- Python 3 for the build's checks (Apple's command-line tools have it: `xcode-select --install`)
- `latent.keystore` signs the APK. `build.sh` makes one if it's missing; keep it, or later builds
  won't install over earlier ones. Your key isn't the one the downloads are signed with, so remove
  a downloaded Latent from the camera before installing your own build

`setup-toolchain.sh` ends with `toolchain ready`, and `build.sh` with `BUILD OK`. To install your
build, put `pmca-console-v0.18-osx` in `tools/pmca/` (it's gitignored) and run
`sudo tools/pmca/pmca-console-v0.18-osx install -f Latent.apk` with the camera connected as Mass
Storage.

The build also runs these checks:

- **`tools/check_so.py`:** the native library must load on Android 2.3 (SysV hash table, no text
  relocations, only system libraries).
- **`tools/check_api.py`:** no Java API newer than API 10 may be used.

The Mac tests run separately, with no camera: each script builds what it needs and fails loudly.
`docs/HANDOVER.md` has the full table (14 scripts). The ones to run before sending a change:

- **`tools/test-jni.sh testdata/STREET.JPG`:** exercises the real JNI bridge on a desktop JVM.
- **`tools/preview.sh`:** draws every screen to `out/preview/`, and as the camera's panel shows
  them in `out/preview/camera/`.
- **`tools/sony-test.sh`:** every darkroom develop must match the reference bit for bit, against a
  stand-in for Sony's libraries.
- **`tools/roll-test.sh`** and **`tools/viewfinder-test.sh`:** the rolls, Photos and the
  viewfinder's rules.

**Sending a fix:** open an issue or a pull request on GitHub. Say which of these you ran, and
whether you tried it on a camera.

## Where the code lives

| Part | Files |
|---|---|
| The app: screens, keys, rolls, the darkroom's order of work | `src/com/latent/camera/MainActivity.java`, `Ui.java` (drawing), `Roll.java` (rolls), `Library.java` (files on the card) |
| The viewfinder | `Viewfinder.java`, `Focus.java` (where the camera focused, the focus check), `Steady.java` (the steady shutter), `Release.java` |
| Camera-roll develop | `HardwareDevelop.java`, `jni/sony_bridge.c` |
| The look, grain and JPEG work (C) | `jni/filmcore.c`, `jni/jni_bridge.c`; `FilmCore.java` is its Java side |
| Neutral camera settings, Exit Latent | `NeutralSettings.java`, `jni/settings_bridge.c`; `PictureCheck.java` reads what each photo was shot with |
| Photos | `Photos.java` |
| The looks' numbers | `tools/make_luts.py` (colour and tone), `Stock.java` (grain) |
| Mac tests and previews | `tools/*.sh`, with their full list in `docs/HANDOVER.md` |

## How it works

**Camera-roll develop** (`HardwareDevelop.java`, `jni/sony_bridge.c`):

1. Sony's hardware decoder opens the original from its catalogue entry, with its EXIF.
2. Sony's scaler makes a separate output image. It must not overlap the source in memory.
3. Latent reads the decoded pixels (YCbCr, as the camera holds them) in 2 MB blocks, applies the
   look, and writes them into the output image. The private read/write functions are first checked
   against Sony's public buffer API on a scratch buffer, and every transfer is bounds-checked.
4. Sony's JPEG encoder saves and catalogues the result as a new photo. Its orientation is matched
   to the original with Sony's own rotate, then read back.

Every Sony call has a time limit. If one never answers, Latent leaves its resources alone and
stops using the hardware until it is restarted.

**The look:**

- The tone curve and the LUT are combined into one 25-point table on the camera's own YCbCr values,
  once per roll. Each pixel then needs no conversion to RGB and back. Grain is a change to
  brightness alone. (The bundled looks carry their whole tone in the LUT; the tone curve is flat.)
- Up to eight parsed films are kept in memory, shared by every part of the app, so a film is read
  from the card once rather than once per frame or per preview.
- The LUT uses tetrahedral interpolation in integer maths.
- Grain comes from a seamlessly tiling 1024×1024 texture, made once per grain size: grains of many
  sizes scattered at random and overlapping (fine, medium and coarse), or Painterly's paper tooth.
  It's weighted by brightness: grain strongest in the lower midtones, lighter in the shadows,
  lightest in the highlights; the paper strongest in the light midtones and staying on into the
  highlights. It's monochrome, like real film grain. Integer maths and fixed tables make it the
  same on every machine.

**Software develop** (the fallback):

- Streams the JPEG through libjpeg-turbo a strip at a time, so a 24 MP frame fits in the 24 MB
  that Java apps get.
- Re-renders the EXIF thumbnail into its original slot.
- Writes `.TMP` and renames it, so a dead battery never leaves a half-written `.JPG`.
- On the same cores: decoding and encoding on core 3, the look on cores 1 and 2. Never core 0.

**Live view:** the camera sends small JPEG frames (320 px) alongside its own live view. Three
threads, on cores 1, 2 and 3, each turn one into the screen's picture in one pass: decoded, the
film's look, stretched to the screen, Latent's type laid in, and dithered to the 4 bits a channel the
camera's screen plane holds. Core 0 is the camera's own and is never used.

## Speed, battery and the logs

Saving a photo is CPU-heavy, so the app keeps the work, and the time the camera is awake, as short
as it can:

- **Native code for the A5100's chip:** `armeabi-v7a` with the hardware FPU, in ARM mode at `-O3`.
  `armeabi` is kept as a fallback for older bodies.
- **No division in any per-pixel loop:** this ARM core has no divide instruction, so a division
  becomes a slow library call. The JPEG encoder uses the float DCT, which avoids libjpeg's
  per-coefficient division.
- **Three cores for the look:** Latent's own thread on core 3, and two helpers on cores 1 and 2 at
  lower priority. Never core 0.
- **One decode, not two:** the EXIF thumbnail is built during the main pass and patched into the
  finished file.
- **256 KB reads and writes** instead of 4 KB. Each one is a round trip through Sony's card layer.
- **Grain texture cached** per grain size, so it's built once per session instead of once per save
  or preview. v0.46.0's grain takes more work to build than v0.45.0's noise (an estimated 0.2–0.4 s
  on the camera, once per session).
- **Each frame's film made ready ahead,** on core 1: its look file read, its grain texture and its
  colour table made while Sony saves the frame before, or, for a develop's first frame, while Sony
  decodes it (about a second), so the develop starts at once. `setup=` in `TIMING.TXT` shows
  `(ready)` when it did.
- **The backlight** is the largest share of the camera's power while a screen is up (the panel is a
  backlit LCD, so Latent's black saves nothing by itself). The darkroom runs at about 5%, a screen
  left alone rests at about 30%, and an unattended roll stays dim when it's done. Whether the A5100
  honours an app's brightness at all is still to be seen on the camera.
- **Power-saving timer raised** to the camera's longest setting once for each develop, so the camera
  can't sleep halfway through. A develop, and so the raise, only starts while Latent is on screen.
  Your own setting is put back afterwards, even after a crash, as you leave Latent, and before the
  camera opens to shoot. If the camera doesn't offer this API, set **Setup → Power Saving Start
  Time** to its longest value yourself.
- **A still viewfinder slows down:** see the viewfinder above. Behind MENU, with the camera still
  open, the viewfinder makes nothing at all.

Every developed frame appends a line to **`LATENT/TIMING.TXT`**. A camera-roll develop records
decode, output image, develop, save, find (with Sony's settle) and orientation times, then the
look's read, look and write times and its threads, the total, the battery's percent, voltage and
temperature, and last what was done about the photo's orientation. (The negative's copy runs
alongside and isn't timed.) A software develop records read, look and write times plus CPU details
and the battery. The A5100 has no NEON.

**`LATENT/DEVELOP.TXT`** records the darkroom's decisions: when it fell back to software, and why
an original stayed in the camera roll. **`LATENT/VIEWFIND.TXT`** is the viewfinder's: a line every
10 seconds while live (frames, milliseconds per stage, each core's load, the battery) and a summary
when it closes.
