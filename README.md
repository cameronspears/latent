# Latent for the Sony A5100

*Shoot the roll. Develop it later.*

An in-camera app that develops your photos like a roll of film. On film, a photo you've taken is a
*latent image* until it's developed; this works the same way. Load a film stock, shoot the roll,
then develop it. Each frame is printed through its film's **look** (colour and tone, from a model of
film printed on paper) with the film's own **grain**, and lands in the camera's own playback. Latent
shows your developed photos too, without a trip to the camera's Playback.

| | |
|---|---|
| ![Choose film: your last photo in Cuban Neg, the roll length beside it](docs/images/choose-film.jpg) | ![The viewfinder: live view in the film look, focus locked in green](docs/images/viewfinder.jpg) |
| **Choose film** on your own photo | **The viewfinder**, the film look live |
| ![The darkroom: frame 5 of 12 developing under a red safelight](docs/images/darkroom.jpg) | ![Photos: every developed frame, grouped by roll](docs/images/photos.jpg) |
| **The darkroom**, developing the roll | **Photos**, every developed frame |

*The screens as Latent draws them, rendered on a Mac from the same code the camera runs
(`tools/readme-images.sh`). The photos in them are the test photos credited below.*

Status: **v0.48.0**. v0.47.0 runs on the A5100 (installed 2026-10-18): rolls (12, 24, 36 or ∞),
Latent's own viewfinder with the film look live, the darkroom into the camera roll on three cores,
negatives, Photos and the five looks all work there. v0.45.0 made Latent lighter (no Lab, no settings,
no camera tests) and added Photos, a faster viewfinder and a screen that saves the battery; v0.46.0
rebuilt the looks: five films on a new film model, with new grain (below). v0.47.0 adds smarter focus:
the viewfinder shows where the camera really focuses, a slow shot waits for the camera to hold still,
and every photo is checked for focus once it's on the card (`docs/AUTOFOCUS.md`). v0.48.0 makes every
shot Latent takes neutral, whatever the camera was set to, and adds **Exit Latent** to the menu: your
own camera settings back, then the camera's own shooting. v0.48.0 is tested on a Mac, not yet on
the camera: the figures below marked as estimates wait for the camera's logs. See
`docs/HANDOVER.md` for where things stand.

## Install (about 2 minutes)

You need two files first:

- **`Latent.apk`**, the app. There's no download yet, so build it with the two commands in
  [Build from source](#build-from-source). It lands in this project's folder.
- **The installer**, `pmca-console-v0.18-osx`, from
  [Sony-PMCA-RE v0.18](https://github.com/ma1co/Sony-PMCA-RE/releases/tag/v0.18). Put it in
  `tools/pmca/` and make it runnable with `chmod +x tools/pmca/pmca-console-v0.18-osx`.

Then:

1. Charge the battery and set **Setup → USB Connection → Mass Storage**. Connect the camera.
2. In Terminal, from this project's folder, run:

   ```bash
   sudo tools/pmca/pmca-console-v0.18-osx install -f Latent.apk
   ```

   Wait for `Task completed successfully` and don't unplug before then.
3. Turn the camera off and on. Open **MENU → Application → Application List → Latent**.

To remove it later: **MENU → Application → Application Management → Manage and Remove**.

## Use

**Choose film.** With the camera empty, Latent opens on your last photo in a film look.
- Turn the wheel to change film. The row of canisters shows where you are among them.
- UP / DOWN sets the roll: 12, 24, 36 or ∞.
- Press the centre button to load the film, or half-press to load it and go straight to shooting.
- MENU goes back to the roll in the camera, or to the menu when there isn't one.

**The camera back.** With a roll loaded, it shows the film and the frame counter ("09 of 24", the
roll's last three frames in the film's colour).
- The centre button or a half-press opens Latent's viewfinder.
- DOWN shows your photos.
- MENU opens the menu.
- When Latent has just set the camera to neutral (you loaded film, or changed something in the
  camera's own menu since you last shot with Latent), the camera needs about 6 seconds before it
  can shoot: shooting sooner restarts the A5100. The camera back counts it down ("Shooting in 4 s")
  and then opens the viewfinder.

<img src="docs/images/camera-back.jpg" width="426" alt="The camera back: frame 09 of 24 in Cuban Neg, the roll's ticks below">

Every photo you take is an exposure on the roll. Rolls count by the camera's photo numbers
(DSC04592, DSC04593, …), because file times can shift by hours between power-ons.

**The viewfinder.** Live view in the roll's film look. Along the top: the film, the frame counter
("09 / 24", outlined in the film's colour when 3 or fewer are left) and the battery. Along the
foot: shutter, aperture and ISO, each in a fixed place so nothing jumps when one changes, and the
exposure scale when it isn't at 0. The picture is 3:2, so the 16:9 panel leaves a black bar each
side. The left bar shows the focus mode and area, the right one how many photos are left on the
card (and the AF light, when it's on). The foot of each bar names the key beside it.

- **Half-press** focuses. The bracket stands where the camera's focus area is: on Center, the middle
  of the picture the camera chooses from (about 60% of it each way); on Flexible Spot, the spot where
  you put it in the camera's menu; on Wide or Zone, a bracket in the middle. It tightens while it
  searches, and on a lock the areas the camera actually focused on turn green (with a green dot by the
  exposure). It turns amber when it can't lock.
- **Full press** takes the picture once focus has locked, as AF-S does. The print develops in the
  corner. Slower than 1/30 the shutter speed in the foot is amber, and a full press waits for the
  camera to hold still ("Hold still", at most 0.6 s): the live view shows when the jolt of the press
  has settled, and the picture is taken then. Letting go doesn't cancel it.
- **The wheel** (or LEFT / RIGHT) changes the film. On an ∞ roll it's from this frame on, and each
  frame keeps the film it was shot in. A roll of 12, 24 or 36 is one film: it can change only until
  the first frame, and after that the wheel shows the film's card.
- **UP** changes the display: Standard, Grid (thirds, and a histogram of the picture as it will
  develop in this film), Clean.
- **DOWN** opens the exposure scale in the right bar, beside the wheel that moves it: −3 to +3 in
  thirds, the value in the film's colour when it isn't 0. The picture stays clear. DOWN, centre, a
  half-press or MENU closes it, and it closes by itself after 5 seconds untouched. It's the camera's
  own exposure compensation, so shooting mode has it too.
- **Centre** ("Look") turns the film look off for this visit: the camera's own live view shows,
  marked LOOK OFF. Press it again to bring the look back.
- **MENU** ("Back") goes back to the camera back. On an ∞ roll once you've shot this visit, or on a
  roll you've just shot to its last frame, it says "Develop": Latent restarts and develops the new
  pictures in the darkroom. Part-way through a roll of 12, 24 or 36 it still says "Back" after a
  shot: Latent restarts (a few seconds on a red screen) and shows the camera back, and those frames
  develop once the roll is finished, or with Develop now. (A roll waiting to develop, below,
  develops then.) Once Latent has opened the camera, the image memory the darkroom needs comes back
  only when Latent closes. With nothing shot, MENU keeps the camera open behind the camera back, so
  the viewfinder is back at once, on whichever roll is loaded by then: after Change film, the new
  one's film and count.

| | |
|---|---|
| ![The film's card after a turn of the wheel: Tri-X, its tagline and the row of canisters](docs/images/viewfinder-film.jpg) | ![The exposure scale in the right bar, beside the wheel, at +1/3](docs/images/viewfinder-exposure.jpg) |
| **The wheel** shows the film's card | **DOWN**: the exposure scale beside the wheel |

The first time you open the viewfinder, a line at the foot shows these keys for a few seconds. If
the camera falls behind, Latent gives it back its own live view ("Film look paused: the camera is
busy"). If a picture ever won't save, the viewfinder says so and nothing else: turn the camera off
(take the battery out if it won't). Your other photos are safe.

Live view ran at about 11 frames a second in v0.44.1 (up to ~15). v0.45.0 makes each frame with an
estimated half to three quarters of the work, so expect more, up to the 19 a second the camera
sends; `LATENT/VIEWFIND.TXT` will say. When the camera is set down and nothing moves (9 seconds
untouched, 2 seconds still), the viewfinder only checks the scene about four times a second and
redraws it once a second. Any key, or anything moving, and it's back to full rate at once.

**Focus check.** The camera's "in focus" means the lens said it got there, and a lens can say so and
land off. So each photo is checked once it's on the card: the camera's own preview inside the JPEG,
the areas the camera focused on against the rest of the frame. The camera doesn't let Latent read a
photo it has just taken while the viewfinder has it, so the check runs when you leave the viewfinder
(Latent's restart), and the camera back names a soft one: "Frame 9: missed focus" (sharp somewhere
else), "Frame 9: blurred, the camera moved" (soft everywhere, slower than 1/30), or "Frame 9: not
sharp". A sharp photo says nothing. Nothing is thrown away: the frame stays on the roll, as on film.
Every check goes into `LATENT/DEVELOP.TXT`. (If the camera ever does let Latent read a photo in the
viewfinder, the print in the corner turns amber with "Missed focus" at once.)

**Develop.**
- A finished roll develops by itself as soon as you open Latent again.
- The darkroom shows each frame, the time left and the battery.
- The screen goes down to a red safelight at about 5% brightness. Turn the wheel or press an arrow
  to brighten it for 5 seconds.
- MENU pauses after the frame in hand. A roll of 12, 24 or 36 in the camera then carries on with
  the centre button on the camera back (or by itself the next time you open Latent). A roll
  developing by itself (an ∞ roll's new photos, a roll changed part-way, below) waits for the next
  time you open Latent: "Paused. It carries on the next time you open Latent."
- A half-press pauses it after the frame in hand and goes to shoot.
- If nobody touched the camera while it developed, the screen stays dim when the roll is done. The
  first press only wakes it.
- At 5% battery or less (and not on a charger) no new frame starts: "Battery low. This roll is safe;
  charge to carry on." Once it's charged, open Latent again and the roll carries on where it
  stopped: a roll of 12, 24 or 36 at once (or with the centre button on the camera back, if Latent
  stayed open), a roll developing by itself once the buttons have been left alone for 4 seconds.
  On an ∞ roll the centre button shoots.
- When a roll of 12, 24 or 36 is done, Photos opens on it.
- **An ∞ roll never ends:** each time you come back, the photos shot since develop in the red
  darkroom. It opens by itself once the buttons have been left alone for 4 seconds on the camera
  back, Choose film or the menu, never over Photos (it waits until you leave them). When they're
  done you're back on the camera back, with the newest ones under the counter.
- **A roll changed part-way** (Change film on a roll of 12, 24 or 36) keeps the frames shot so
  far, and they develop the same way: in the red darkroom once the buttons have been left alone
  for 4 seconds, never over Photos. Photos then opens on that roll.
- A frame that can't be developed (a damaged original, a full card) is tried once each time you
  open Latent, and Photos says how many couldn't be. Its original stays in the camera roll.
- A develop after you've opened the viewfinder starts with a restart of Latent (a few seconds on a
  red screen): the camera's image memory comes back only then.

Looks are previewed on the newest photo Latent shot neutral, so they start from the same plain
picture they're developed from, never one with your own style. Until Latent has shot one (a fresh
card, say), they're shown on your newest photo as it is.

**Photos.** Every developed frame, newest first, on one contact sheet grouped by roll: each roll
starts a row of its own, with its canister and number in the margin. Open it from the menu, with
DOWN on the camera back, or with the camera's **Playback** button if the camera passes that button to
apps (press it again to go back).
- The wheel, LEFT and RIGHT move a frame, from one roll into the next. UP and DOWN move a row.
- The title names the roll. At the top right: when the frame was taken, and which frame of the roll
  it is. "Filing 2 negatives…" means that roll's originals are still moving to its `NEG` folder.
- Centre shows the frame full screen. A caption says its film, roll and frame, when it was taken
  and its exposure (the shutter speed as the camera names it: 1/60, 1/320), for 2 seconds; UP shows
  it again. The wheel, LEFT and RIGHT go to the next and previous frame.
- Centre again shows it at **100%**: the middle 854 × 480 of the developed photo at its true shape.
  Each photo row is one of the screen's 480 lines; across, the 16:9 panel's 640 dots are wider than
  they are tall, so four photo columns share three dots. The arrows move half a screen at a time, as
  far as the photo's edges, and a small map at the top right shows where you are; the wheel still
  steps frames. The first move on a photo takes a moment: the camera reads the whole photo through
  first. Centre goes back to the whole frame.
- MENU goes back: from a frame to the sheet, and from the sheet to wherever you opened it.

<img src="docs/images/photos-viewer.jpg" width="426" alt="A frame full screen, with its film, roll, frame, date and exposure">

Nothing in Photos develops or ends a roll, and no develop starts while you're in it: a roll waiting
to develop waits until you leave. You can't open Photos from the viewfinder or the darkroom.

**MENU** holds:
- **This roll:** Develop now (on a roll of 12, 24 or 36 part-way through: it ends the roll there
  and develops what's shot, after a restart if you've opened the viewfinder), Change film (the
  frames shot so far develop by themselves, as above).
- **All rolls:** Photos.
- **Latent:** Exit Latent: your own camera settings back, then the camera's own shooting (below).

The line at the foot says what the chosen row does, or why it can't right now. On Exit Latent it
ends with Latent's version.

<img src="docs/images/menu.jpg" width="426" alt="The menu: This roll (Develop now, Change film), All rolls (Photos) and Latent (Exit Latent)">

**A screen left alone** (the camera back, Choose film, the menu, the contact sheet) dims to about
30% after 30 seconds untouched, as a phone dims before it locks. The first press only wakes it; a
half-press wakes it and shoots. The viewfinder and a photo shown full screen never dim, and nor
does any screen while Latent holds the camera: once you've opened the viewfinder and gone back
with MENU without shooting, the camera stays open behind every screen until Latent gives it back
(when you leave, or to develop). The camera's own power-saving setting isn't touched for this.

**Neutral whenever you shoot with Latent.** Every photo Latent takes starts from a neutral camera:
white balance Auto with fine-tune 0 / 0, Creative Style Standard 0 / 0 / 0, DRO off. Your own
settings are kept in `LATENT/NEUTRAL.TXT` and come back with **Exit Latent**.
- **On the way to shooting** (loading film, and the first shot of each visit), Latent reads those
  settings back. Anything you changed in the camera's own menu since it last set them (say, a white
  balance shift) becomes your setting, kept with the rest, and is set neutral again. That costs
  the 6-second wait above, once, only when something changed.
- **In its own viewfinder**, Latent also sets the camera interface's own contrast, saturation and
  sharpness to 0 (the first shot of that visit waits 3 s after it). The camera keeps these apart from its menus, and before v0.48.0 every photo
  Latent took came out at contrast −1, saturation +1, sharpness −1 (most likely left there by Recipe
  Lab). The camera's own mode doesn't use them, so your own shooting isn't affected.
- **Exit Latent** (MENU) puts your settings back, then hands over to the camera's own shooting
  once it's safe: "Your camera settings are back · Leaving in 6 s". MENU there stays in Latent.
  Photos you take in the camera's own mode after Exit are yours: they never join a roll. The next
  time you shoot with Latent, it sets neutral again. If you leave Latent another way (the camera's
  buttons, or switching off), the camera stays neutral until you come back and Exit.
- With no roll loaded (a roll of 12, 24 or 36 developed), your settings come back by themselves.
- Latent writes only those few settings, within their menu ranges, only while it's on screen and
  never with the camera open in its own process. A setting outside what Latent may write (DRO as
  Auto HDR leaves it, say) is left as it is, and the camera back says so.
- Every frame the darkroom develops is checked: `LATENT/DEVELOP.TXT` gets a line saying what it
  was shot with ("picture DSC04910.JPG: Standard 0/0/0, WB shift 0 · 0, DRO off: neutral"). The
  darkroom says so when frames weren't shot neutral ("2 not shot neutral").

### Where developed frames go

Each frame is developed **into the camera roll**. It shows in Latent's Photos, the camera's own
playback, Wi-Fi transfer and Imaging Edge, as a new photo with the next DSC number and the
original's date, exposure and orientation. The original becomes the roll's **negative**: it moves to
`LATENT/ROLLnnn/NEG/` on the card, so the camera roll holds only the developed frame. Nothing is
ever overwritten or lost:

- An original leaves the camera roll only when three things are true: its developed photo is in the
  camera's catalogue, its negative has been copied and checked byte for byte, and that negative
  has had 30 seconds to reach the card and still checks out when read back.
- This happens in the background, alongside the next frame, so it doesn't slow the darkroom. The
  last frame's original moves about 30 seconds after the roll finishes, but only while Latent is
  on screen. If you leave sooner, it moves the next time you open Latent.
- The original is removed with Sony's own delete, the same one playback uses, so the camera's photo
  database stays right.
- If any step doesn't check out, the original simply stays in the camera roll, and the reason goes
  to `LATENT/DEVELOP.TXT`.

If the camera-roll develop isn't available or fails, that frame and the rest of the visit develop
in software instead. Software-developed frames are saved as `LATENT/ROLLnnn/01_04547.JPG` (frame
number, then the original's number). Latent's Photos shows those too, but the camera's playback
can't, and the original stays in the camera roll.

### Best results

- The looks are tuned for the camera's **Standard** creative style at 0/0/0 with auto white
  balance, and Latent sets that itself (above). Don't run Recipe Lab alongside Latent: it changes
  the same settings, and a Recipe Lab look plus a Latent look stacks.
- Shoot **JPEG** (Fine or Extra Fine). Latent can't read RAW files, or progressive JPEGs from
  other software.

The icon is the camera back's frame counter: shot frames in white, the frame in hand in orange.
`tools/make_icon.py` draws it.

## The looks

Five looks, each one whole: no strength to set, no settings.

| Look | Character | Texture |
|---|---|---|
| **Natural 100** | True colour with depth, true whites, a long soft roll into the highlights. For anything. | Very fine grain |
| **Portra 400** | Soft and warm: golden skin, creamy highlights, olive greens, gentle blues, a matte black. For people. | Fine grain |
| **Cuban Neg 400** | Fuji's Classic Negative pushed warm: hard tone, deep teal shadows, golden highlights, brick reds, mustard yellows. For sunny days. | Medium grain |
| **Painterly** | After Alex Kittoe's photographs and collages: a matte, luminous print with colour kept in every shadow, azure skies, amber light, sage greens and lavender twilight. For travel. | A watercolour paper's tooth |
| **Tri-X 400** | Black and white through an orange filter: dark skies, glowing skin, inky blacks, bright paper whites. For people and night. | Coarse, gritty grain |

**How they're made.** Each look is a small model of a film printed on paper (`tools/make_luts.py`),
not a grade. The camera's picture is turned back into light, passed through the film's colour
sensitivity, exposed onto a negative whose layers push colours apart, then printed: a curve for each
dye layer (toe, straight line, shoulder), in dyes that each absorb a little of the others' colours, on
paper with its own white and black. So contrast and colour move together as they do on film: colours
are richest in the midtones and quieten into the highlights and shadows, saturated colours deepen
instead of glowing, and a film's colour cast sits in the midtones while its whites stay clean.

**Painterly** comes from a study of Alex Kittoe's work (236 photographs and 77 collages, measured
against the A5100's own JPEGs): his blacks sit well above black and his whites below paper white,
his shadows and midtones carry about half again a camera's colour, warm in the shadows, and his skies
lean from the camera's purple-blue toward azure. Painterly prints that way, then finishes like a
painter, lifting muted colours more than strong ones so nothing turns neon. Its texture is the tooth
of cold-press paper, lit from the upper left, with a fibre here and there, as his collages are printed.

**Grain** is made the way film forms it: grains of many sizes, scattered at random, overlap, and how
much of each point they cover is the grain. It clumps and has crisp edges as film's does, shows most
in the lower midtones, eases into the shadows and fades through the highlights. It's monochrome.

Classic Neg and Afterparty were retired in v0.46.0. Rolls already shot in them still develop in them
and show their names, but they're no longer offered. The first time v0.46.0 runs, each look an
earlier Latent put on the card is replaced by the new one; a look you've made yourself is never
touched.

### Your own looks

Any `.cube` 3D LUT works (sizes 2–65). Rename it to 8 characters or fewer with a `.CUB` extension,
for example `KODAK.CUB`, because the camera's card system only accepts short names. Then copy it
into `LATENT/LUTS/` on the card. Your own looks develop with a little fine grain and no change to
the highlights or shadows.

The bundled looks come from `tools/make_luts.py`; their grain is set in `Stock.java`. Change the
numbers in `make_luts.py` and rebuild:

```bash
python3 tools/make_luts.py assets/luts
```

You can then copy the new `.CUB` files to the card. You only need to rebuild the app for new
looks to ship inside it. When you do, raise `LOOKS_VERSION` in `make_luts.py`: a card keeps the
looks an earlier version put there until their first line says they're older.

To preview a look on your Mac without the camera:

```bash
tools/build-host.sh
```

```bash
out/host/fltool process IN.JPG OUT.JPG --lut assets/luts/CUBANNEG.CUB --grain 5 --size 2
```

`tools/look-sheet.py OUT.png` develops every look on the test photos side by side, with a 100%
crop of each for the grain.

## Build from source

```bash
tools/setup-toolchain.sh
```

```bash
./build.sh
```

`setup-toolchain.sh` downloads Android NDK r16b plus SDK build-tools 30.0.3 and android-28 into
`~/.latent-toolchain` (about 2.5 GB). `build.sh` produces `Latent.apk`. Requirements:

- a JDK 11 or newer (`build.sh` picks JDK 11, because `d8` 30.0.3 fails on JDK 21 class files)
- Rosetta on Apple Silicon

The build also runs these checks:

- **`tools/check_so.py`:** the native library must load on Android 2.3 (SysV hash table, no text
  relocations, only system libraries).
- **`tools/check_api.py`:** no Java API newer than API 10 may be used.

The Mac tests run separately; `docs/HANDOVER.md` lists them all. The main ones:

- **`tools/test-jni.sh testdata/STREET.JPG`:** exercises the real JNI bridge on a desktop JVM.
- **`tools/preview.sh`:** draws every screen to `out/preview/`, and as the camera's panel shows
  them in `out/preview/camera/`.
- **`tools/sony-test.sh`:** every darkroom develop must match the reference bit for bit.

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

## Known limits, and what the camera hasn't confirmed yet

- **Neutral in Latent's viewfinder (v0.48.0):** setting the camera interface's contrast, saturation
  and sharpness is a kind of camera change Latent hasn't made before (it has changed exposure that
  way about a hundred times). The first visit after installing shows in `VIEWFIND.TXT` whether it
  took (`picture: setting to 0: ...` then `picture: neutral`), and the first developed frame's
  `picture` line in `DEVELOP.TXT` shows what the photo recorded. If the camera puts its own values
  back at every open, the first shot of each visit waits 3 s after the change.
- **Focus (v0.47.0):** where the camera's 25 AF areas lie on the picture is worked out from its own
  photos (a 5 x 5 grid over the whole picture), and Flexible Spot's place and sizes are a reading of
  numbers the camera hasn't explained; the first roll shows whether the boxes land on what it focused
  on (`VIEWFIND.TXT` logs the camera's numbers). The focus check's limits come from one lens (the
  TTArtisan 24mm f/3.8) and 61 photos, and each check should take about a second on the camera
  (estimated). The steady shutter's measure is good to a tenth of a pixel on the Mac; how still a
  hand reads at 320 px on the camera is to be seen.
- **Darkroom speed:** a frame develops into the camera roll in about 6–7 s (v0.44, measured), down
  from about 19 s in v0.11. v0.45.0 prefetches the look's rows and overlaps Sony's 300 ms settle
  after each save with finding the new photo: an estimated 0.2–0.5 s less a frame, to be measured.
- **Live view:** about 11 frames a second in v0.44.1 (measured, up to ~15). v0.45.0's frames take an
  estimated 70–100 ms of work each against 135–150 ms, so more frames a second, up to the camera's
  19; to be measured. The camera's own live view is faster because its image chip isn't open to apps.
- **Battery:** the darkroom's light, the dimmed idle screen and the still viewfinder should all
  save power, but by how much is unmeasured. `TIMING.TXT` and `VIEWFIND.TXT` now log the battery
  so the next rolls can tell.
- **Portrait photos:** the orientation fix is confirmed on the A5100 (v0.12).
- **Power cut during a save:** if the battery dies in the second between Sony's save and Latent
  recording it, that frame may develop again next time, leaving one extra photo in the camera roll.
  The original is safe either way. The 5% battery guard is there so this shouldn't happen.
- **The Playback button** opens Photos only if the camera passes it to apps: if Photos opens, it
  does. If the button arrives under a code Latent doesn't recognise, `DEVELOP.TXT`'s `keys: not used
  here …` line lists it, with the scan code the camera names for Playback.
- **Shutter speeds in captions:** Android 2.3 gives a photo's shutter speed as a rounded decimal,
  and Latent puts it back on the camera's own scale. 1/3200 and 1/4000 come back the same (0.0003 s),
  so a photo shot at 1/3200 is captioned 1/4000.
- **Wheel direction:** if turning the wheel feels backwards, that's a one-line change in
  `MainActivity.java`.

## Credits and licences

Latent itself is MIT-licensed (`LICENSE`). The parts below keep their own licences.

- Test photos (`testdata/`): Wikimedia Commons, CC BY-SA, by Michael Barera and Ted Eytan; see
  `testdata/SOURCES.txt`. They're used by the tests on a Mac, and they're the photos in the
  pictures of the screens (`docs/images/`), which are shared under CC BY-SA 4.0 as well.

- JPEG coding: libjpeg-turbo 2.1.5.1, plain C build (`vendor/libjpeg-turbo-2.1.5.1`, IJG and BSD
  licences, see its LICENSE.md). This software is based in part on the work of the Independent JPEG
  Group.
- Fonts: Inter and IBM Plex Mono (SIL Open Font License, `assets/fonts/OFL-*.txt`), subset by
  `tools/make_fonts.py`.
- The looks are original values. They're inspired by Osan Bilgi's "Classic Cuban Neg" Fujifilm
  recipe, Fuji X Weekly's "Kodak Portra 400" recipe and, for Painterly, the photographs and collages
  of Alex Kittoe (alexkittoe.com), studied for their tone and colour; none of his images are used or
  shipped. Colour moves are made in Björn Ottosson's Oklab colour space. The grain follows the idea of
  film grain as overlapping random grains (Newson, Delon and Galerne's Boolean model); no code was
  copied.
- The camera-app approach (Android 2.3 / API 10, armeabi, v1 signing, scan codes, 8.3 card names)
  follows what the OpenMemories, Recipe Lab and Grain Lab projects documented. No code was copied
  from them.
