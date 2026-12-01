# Latent: notes for the next session

Written 2026-10-17 at **v0.45.0**, brought up to **v0.46.0** on 2026-10-18 (the looks rebuilt), then
**v0.46.1** (the neutral settings read back), **v0.47.0** (focus: Phase 1 of `docs/AUTOFOCUS.md`, built in its
own session and merged here) and **v0.48.0** (neutral for every Latent shot, and Exit Latent). The camera has
**v0.48.0**, installed from the Mac and in use. By 2026-12-01 the user confirmed on the camera: neutral (v0.48.0),
the focus boxes and Flexible Spot (v0.47.0). The screen brightness does NOT work: the A5100 ignores
`screenBrightness`, so the darkroom and a screen left alone don't dim (the first press still only wakes). v0.48.0
is also the first public download (GitHub release v0.48.0); installing from Windows hasn't been tried.
`README.md` is the front door (what it is, install, a first roll); `docs/GUIDE.md` is the full user guide and
`docs/HOW-IT-WORKS.md` explains the build and the develop pipeline. This file is the working context.

## The project in one paragraph

Latent is a PlayMemories Camera App for the user's Sony A5100 (Android 2.3.7, API 10). You load a
film look, shoot a roll, and Latent develops it in the camera. Each frame gets a 3D LUT, a tone curve
and grain, and lands in the camera's playback. The original is kept as a negative in
`LATENT/ROLLnnn/NEG/`. Latent's Photos shows every developed frame without the camera's Playback.
The user wants Apple and Fujifilm design: simple, beautiful, one obvious action per screen. They like
the current designs, and they asked for less: v0.45.0 took out the Lab, every setting and the
on-camera tests.

## Working with the user

- They install builds themselves: `sudo tools/pmca/pmca-console-v0.18-osx install -f Latent.apk`,
  run from the project folder. Start it in a Terminal tab when they ask, and they type the password.
  A hook allows at most 6 tabs, and tabs they typed in can't be closed for them, so ask them to close
  old ones.
- Always ask before an install.
- When the camera is plugged in as Mass Storage, the card is at `/Volumes/Untitled`, and the logs are
  in `LATENT/`.
- For anything that touches camera settings or new camera functions: investigate first, explain the
  risks, then build. The user doesn't want the camera harmed.
- A darkroom change must keep every developed picture bit-identical (`tools/sony-test.sh`,
  `tools/compare-builds.sh`). A live-view change may move pixels by one 4-bit level, on a small share
  of them, and no more unless the user agrees.
- No settings, no test screens. What a test proves becomes the default in code (prefs set by a test
  were lost when the camera crashed, v0.41.0). A one-off camera check, if one is ever needed again,
  is the user's call: each costs an install, and some save test photos.
- `latent.keystore` signs every build. It's gitignored and must be kept, or new builds won't install
  over old ones.
- In a git worktree, `latent.keystore` and `tools/pmca/` are missing (both gitignored). Link the key
  from the main checkout first (`ln -s ~/Projects/latent/latent.keystore latent.keystore`),
  or `./build.sh` makes a new key and the APK won't install. Run the installer by its full path,
  `~/Projects/latent/tools/pmca/pmca-console-v0.18-osx`, from the worktree.

## Build and test

| Task | Command |
|---|---|
| Toolchain (once) | `tools/setup-toolchain.sh` (installs to `~/.latent-toolchain`) |
| Build the APK | `./build.sh` (JDK 11; runs the API-10 and native-library checks; must end `BUILD OK`) |
| Screen previews | `tools/preview.sh [-sun]`: every screen to `out/preview/`, and as the panel shows it in `out/preview/camera/` (640 dots, 4 bits a channel, the viewfinder in its parts with the composer's dither); `-sun` adds a daylight veil; with an earlier version's renders in `out/preview-base/`, `compare/` pairs them. Fails on any check: text 13 px or more (sentences 15), contrast 4.5:1 (3:1 from 18 px), no text over text, the palette on the 4-bit grid, the overlay inside its bands, `Ui.windowKey` complete, partial redraws inside their rects, the viewfinder's layers adding up |
| README pictures | `tools/readme-images.sh`: the nine screens in `docs/images/` (JPEG, from `tools/preview.sh`). Run it after changing a screen the README shows. |
| Roll model and the app's small rules | `tools/roll-test.sh` (RollTest: rolls on a fake card, every developed frame for Photos; LogicTest: Backlight, the save's settle, Slots, the thumbnail cache, Photos' sheet and caption) |
| Viewfinder logic | `tools/viewfinder-test.sh` (ViewfinderTest: Release, FrameScheduler, Pacer, the store quiet, `/proc` readings, the overlay's bands, when a presented state runs out; v0.47.0: Focus's cells and areas, its verdicts on the card's own scores, TOCHECK.TXT and the camera back's words, Steady) |
| JNI and the live composer | `tools/test-jni.sh testdata/STREET.JPG` (also PEOPLE, HOUSE, CHART; the camera's build, then one dither threshold against v0.44.1's composer pixel for pixel; v0.47.0: the focus check on a Sony-like JPEG it builds, sharp and with its focused cells blurred, and the motion measure on frames moved by known half pixels) |
| The composer against v0.44.1's | `tools/frame-test.sh testdata/*.JPG` (`--bench` Mac ratios, `--render DIR` frames as PPMs to judge by eye; UBSan) |
| Hot loops' instruction budget | `tools/asm-budget.sh` (the camera's own compiler and flags; each loop marked `hot:` in `jni/filmcore.c`; fails when one is over budget) |
| Shared caches under load | `tools/cache-test.sh` (3 frame composers changing films, 2 threads previewing, reading ahead, prewarming and forgetting; UBSan, Guard Malloc) |
| Sony memory bridge | `tools/sony-test.sh` (every develop bit for bit against the reference; 1 and 3 threads, the lookup memory, prewarm, helpers refused their cores; UBSan, Guard Malloc) |
| The software develop's threads | `tools/threads-test.sh` (the writer on core 3, a look worker on 1 and 2; with cores refused through `FL_REFUSE_CORES`, every develop the same as one thread's and on the threads expected; UBSan) |
| Darkroom outputs unchanged | `tools/compare-builds.sh OLD_FLTOOL NEW_FLTOOL testdata/*.JPG` |
| Sanitizer | `tools/sanitize-test.sh testdata/*.JPG` |
| Neutral settings | `tools/settings-test.sh` (the write fence; neutral on the way to shooting with a menu change adopted, the gate, a refused or hung call, the note's safe replace, Exit's restore; against a stand-in service) |
| The .cube reader | `tools/cube-test.sh` |
| Image core on the Mac | `tools/build-host.sh`, then `out/host/fltool` (`fltool focus PHOTO.JPG...`: the focus check's scores) |

Build with your own `TMPDIR` when another session may build too: `build.sh` works in `$TMPDIR/latent-build`
(and `asm-budget.sh` in `$TMPDIR/latent-asm`), and two builds there at once mix their objects.

New in v0.45.0: `asm-budget.sh` (with `tools/asm_budget.py`), `frame-test.sh` (with `tools/frame_ref.h`,
v0.44.1's whole live frame path, built into host tests under `FL_FRAME_REFERENCE` so the composer can be
compared with it), `cache-test.sh`, and the camera-true previews (`tools/preview/CameraTrue.java`).

Mac timings run ~70x faster than the camera and don't rank ARM code. Instruction counts from
`asm-budget.sh` do: the camera runs ~250 M simple instructions a second, plus ~430 ns for each memory
line it misses.

## Where things are

- `MainActivity.java`: screens, keys, rolls, the darkroom and the rolls that develop by themselves,
  Photos, the light, the battery guard.
- `Ui.java` / `UiState.java`: all drawing, design system v2 (one palette on the 4-bit grid, one type
  scale, one hint bar with MENU last). `Ui.menuRows` (the menu, shared with the previews),
  `Ui.windowKey` and `Ui.overlayKey` (when the viewfinder's window and overlay need drawing again),
  `Ui.dirty` (partial redraws after a key). The Mac preview tool renders the same code.
- `Roll.java`, `Library.java`: rolls on the card, counted by the camera's photo numbers. The card is
  the record of the loaded roll; prefs are only a hint. `Roll.developedAll` is Photos' list;
  `Roll.undeveloped` the rolls that develop by themselves (see the rest of the app, below).
- `Photos.java`: the contact sheet's rows, keys and pages, 100%'s edges, the caption's words from EXIF.
  `Loupe.java`: Android's region decoder, for 100% away from the centre.
- `Backlight.java`: the screen's light (the darkroom's, the rest, the peek). `Slots.java`: what the
  viewer keeps decoded, and the bounded caches.
- `HardwareDevelop.java`, `SonyMemory.java`, `jni/sony_bridge.c`, `jni/filmcore.c`: the develop into
  the camera roll. The look runs in YCbCr, on three cores, with pipelined blocks.
- `NeutralSettings.java`, `jni/settings_bridge.c`: neutral camera settings while a roll is loaded,
  with your own settings put back afterwards. Writes are limited to 11 allowlisted settings.
- `Viewfinder.java`, with `FrameScheduler.java`, `Pacer.java` and `Release.java` (all plain logic,
  tested on the Mac): the live view with the film look (see below).
- `FilmCore.java`, `jni/filmcore.h`, `jni/jni_bridge.c`: the native image core's interface.
- `Relaunch.java`: restarts Latent (its own process) to develop after the viewfinder, drawing the darkroom.
- `PowerSave.java`: the camera's power-save timer, raised for a develop and put back.
- `Probe.java`: Sony's catalogue, read only (all that's left of the first camera-roll test).
- `tools/preview/RenderScreens.java`, `CameraTrue.java`: the previews and their checks.
- `docs/DEVELOP-SPEED.md`: every darkroom speed idea since v0.38, with the camera's numbers.
- `docs/CALLBACK-FINDINGS.md`: why capture-time processing is closed.
- `docs/AUTOFOCUS.md`: what the camera's focus does on this lens, and the plan to do better (Phase 1 built in v0.47.0).
- `tools/make_luts.py`: the five looks (Natural, Portra, Cuban Neg, Painterly, Tri-X), each a model of
  film printed on paper; `tools/look-sheet.py` develops them all on the test photos through the core.

## What works on the camera (v0.44.1; v0.46.0 and v0.47.0 since 2026-10-18; v0.48.0 since)

- Home screen:
  - Choose film full screen.
  - The roll length is 12, 24, 36 or ∞.
  - A half-press loads the film and shoots.
- The frame counter.
- Finished rolls develop as soon as Latent opens.
- ∞ rolls' new photos develop in the red darkroom each time you come back, once nothing has been
  pressed for 4 s.
- A darkroom frame takes about 6–7 s (develop ~2.7 s, Sony's save ~1.75 s). Startup takes about
  0.2–0.4 s to the first frame.
- Latent's own viewfinder with the film look live: ~11 frames a second (up to ~15).
- Test shots are kept off rolls through `LATENT/IGNORE.TXT`.

## What v0.48.0 changes (Mac-tested only): every Latent shot neutral, and Exit Latent

The user's rule: "ANY time I'm shooting with Latent, it needs to use a neutral base." v0.47.0's run (2026-10-18,
18:52-18:56, below) showed it didn't hold, on two counts. Every photo Latent's viewfinder has ever taken (99 on
the card) records Creative Style Standard at contrast -1, saturation +1, sharpness -1: the camera interface's own
`contrast`/`saturation`/`sharpness` keys, separate from the 11 stored settings (which read 0/0/0), and not used by
the camera's own mode (DSC04708, DSC04864: 0/0/0). Whether that's Recipe Lab's leftover or what the interface
gives every app session is unknown. And the user's WB fine-tune A2/M2, set in the menu at about 11:31 for their
own shooting, sat in the stored settings, which v0.46.1 only read. The user asked for neutral while shooting
with Latent and a menu option that gives their settings back ("I don't really care how it gets done").

- **Neutral on the way to shooting** (`NeutralSettings.neutralize`, from `goShoot` once a visit and from
  `loadRoll`): with no note, as `apply()`. With one, the 11 are read back (each read 1.5 s at most, as v0.46.1's
  check); a setting changed since Latent set it and inside its menu range is adopted as yours (the note first;
  a changed WB mode brings the grid read with it, and restore leaves the grid alone on a mode you chose since),
  then set neutral again (`writeAll`: each write read back; a WB mode write is followed by a look at its four
  fine-tune copies; on a failure this batch is put back). Outside its range: said, left. `apply()` too now
  leaves a value outside the write fence where it is (as 'ours'), so restore can always complete. `goShoot` shows "Getting ready…", then the
  6 s settle only if something was written. The card read's v0.46.1 check is gone (neutralize reads the same).
- **The gate** (`NeutralSettings.Gate`, MainActivity's `inFront`: `resumed && !Viewfinder.opened`), asked before
  every write, every undo and the sync. Writes run under `HardwareDevelop.SONY` (never beside Sony's delete), on
  the worker. `loadRoll` with the viewfinder hidden writes nothing (it was set when that viewfinder opened).
- **Safety fixes to the existing write paths** (found by the review of the plan): `lastWriteAt` is stamped before
  each request (a refused or unanswered write arms the settle too); a call that hung makes `unanswered()` true for
  the rest of the run (it fenced only check()'s reads), and `call()` refuses once stuck; `NEUTRAL.TXT` is synced
  and replaced by way of `NEUTRAL.OLD` (found again after a crash between the renames); the restore when no roll
  is loaded is gated and under `SONY`; Sony's delete waits out the settle after any setting change (checked
  again under `SONY` in `removeOriginal`, where every stored write stamps it), and a develop's worker waits it
  out before Sony's pipeline is set up (`prepare`) and again before each hardware frame.
- **Latent's camera session** (`Viewfinder.neutralPicture`, `NEUTRAL_PICTURE`): after `startPreview`, in
  `readSettings`, any of `contrast`, `saturation`, `sharpness` not 0 is set to 0 with `createEmptyParameters` and
  one `setParameters`
  (as `applyEvNow` sends the exposure), then read back and logged (`picture: setting to 0: ...`, `picture:
  neutral (N ms)`). A breadcrumb is flushed first. Not once closing or with Latent away (`Host.inFront`). The
  first picture waits `NEUTRAL_HOLD_MS` (3 s) after it; `closeStep` keeps the camera until `SETTLE_MS` after the
  last picture-key or exposure change, so the camera's own mode can't shoot sooner. Nothing is put back: the
  camera's own mode doesn't use these keys. The WB shift keys are left alone: they follow the menus' stored
  shift, which only NeutralSettings writes (noting yours first). This is the one new kind of camera write; EV
  through the same call ran 92 times on this body without a restart, and Picture Effect three times in
  v0.27.0's test.
- **Exit Latent** (the menu's last row, under "Latent"): `restore(gate)` (only settings still at Latent's
  values; `restored` says what the camera now has), `Library.markAway` (LATENT/AWAY.TXT: the highest photo
  number), then "Your camera settings are back · Leaving in N s" until `SETTLE_MS` after the last write (at least
  1.5 s, and the power-save hold released first with its own 1 s settle, and never mid-press), then `handOver`
  (HOME, as goShoot with no roll). MENU there stays in Latent, clears AWAY.TXT, and the next shoot sets
  neutral again (Exit clears `neutralForShoot`). With the camera opened in
  this process, Latent first restarts (`restartToExit`, Relaunch with why "exit", drawing the same screen) and
  the new process does it once its card is read. The next card read moves photos numbered above AWAY.TXT's (the
  camera's own mode, with the user's settings) into IGNORE.TXT, so no roll takes them (`Library.settleAway`).
- **Proof on every frame** (`PictureCheck`, `pictureLine`): each original the darkroom develops gets
  `picture DSC....JPG: Standard 0/0/0, WB shift 0 · 0, DRO off: neutral` (or what isn't) in DEVELOP.TXT, from
  Sony's makernote (0x2004-6, 0x2014, 0xB020, 0xB025, 0x200E, 0x200A, each only in the A5100's own form), else
  EXIF's levels; the darkroom's message adds "N not shot neutral". A makernote match can't prove everything the
  interface might do (it also reports `pro-color-mode=pro-vivid`, recorded nowhere): an A/B of one scene, own
  mode against Latent, would.
- Reviewed by two workflow rounds (each finding verified by a skeptic): round 1, 18 of 34 verdicts real, 9 distinct
  fixes; round 2 on those fixes, 4 more (the develop's settle moved onto its worker, an out-of-range value left by
  apply() made neutral once back in range, MENU stays only once your settings are back, the hand-over waits for
  filing and card reads), and a 5th: a finished roll gets no neutral write, and the darkroom drops a shoot still
  waiting. All in.
- Tests: SettingsTest (48 checks), RollTest (`away`), LogicTest (`pictureCheck`, STREET.JPG and built EXIF),
  ViewfinderTest (`neutralKeys`, from the run's real parameter list). Every screen renders as v0.47.0's except the
  menus (the new row; the version moves to it) and three new ones (6g, 6h, 6i).

## What v0.47.0 changes (on the camera since 2026-10-18): focus

First run (2026-10-18 18:52-18:56, Roll 005, 4 shots): the steady shutter took DSC04899 and DSC04900 at 1/25
"on a still frame" 175 and 108 ms after the press; every focus check said sharp. In the first visit the check
ran inside the viewfinder about 5 s after each shot (Linux did see those photos), in the two short visits after
it they went to TOCHECK.TXT and were checked after the restart. The boxes and Flexible Spot weren't tried then; the user has since confirmed both.

`docs/AUTOFOCUS.md` has the evidence and the plan; this is Phase 1, with no new camera call or setting.

- **Where the camera focused** (`Focus`): the focus report's areas (1-25, a 5 x 5 grid) become green
  boxes on a lock (`UiState.afAreas`, drawn by `Ui.afBrackets` since v0.3x but never set until now).
  The bracket stands where the camera's own area is (`UiState.afBox`, from `focus-area-type`,
  `focus-area-flexible-spot-size`, `focus-point-x/y`, read once with the rest): Center as the middle
  3 x 3 cells, Flexible Spot at its point read as -1000..1000. The grid's place (`Focus.GRID`) and
  the spot's mapping and sizes (`Focus.SPOT`) were inferred, and are confirmed on the camera.
- **The steady shutter** (`Steady`): slower than 1/30 (the speed read at each lock, and again before
  a shot pressed through focus in a dim scene), `shoot()` waits for a frame pair that moved less
  than would blur the photo by `STEADY_PX` (or the least a 320 px frame can tell), at most `MAX_MS`
  (600 ms; `BLIND_MS` 250 with no frame to judge). Frames asked with `F_MOTION` keep their centre
  (128 x 96, brightness) under their number in the native core; `FilmCore.motion` pairs them on the
  UI thread (a coarse search at half size, down the slope at full size, a parabola for the part of a
  pixel). Release is unchanged: the wait is inside `shoot()`, so letting go doesn't cancel it.
  Hidden or closing mid-wait drops the shot (`dropSteady`). Amber shutter speed in the foot
  (`UiState.shutterSlow`, in `overlayKey`), "Hold still" under the bracket.
- **The focus check** (`fl_focus_check`, `Focus.verdict`): a photo's MPF preview decoded at half size,
  brightness only, 25 cells scored (gradient over local range at strong edges, 98th percentile), the
  cells from Sony's makernote (`0x201F`) or else the lock's report, the exposure from EXIF.
  `fltool focus PHOTO.JPG...` prints the same. The viewfinder tries each photo once on a look thread
  after the store quiet; Linux can't see it then (below), so it goes to `LATENT/TOCHECK.TXT` at close,
  and after the restart `MainActivity.checkFocusLater` checks it on the filer's thread (giving way to
  the darkroom's look) and toasts "Frame 9: missed focus". ~13 ms a photo on the Mac: about a second
  on the camera, estimated. A focused cell blurred past its last edge has no score and gets no
  verdict (as a plain wall); the log shows it as `--`.
- Nothing else moves: every other screen renders pixel for pixel as v0.46.1's (the menu's version
  number aside; checked on the merge), the composer's pictures are unchanged with or without
  `F_MOTION`, `mpf_preview` (Choose film) only had its index reading split out (`mpf_locate`), and
  every develop is identical to v0.46.1's (`compare-builds.sh`, 32 of 32; LAKE.JPG is refused by both).


## What v0.46.1 changes (on the camera since 2026-10-18; check() replaced by neutralize in v0.48.0): neutral read back

v0.46.0's first camera run (Roll 005) showed Latent's frames are not neutral: every photo shot through
Latent's viewfinder since Oct 16 (95 of them) records contrast -1, saturation +1, sharpness -1, while the
only two shot in the camera's own mode (DSC04708, DSC04864) are Standard 0/0/0 with no shift. So the
stored settings Latent writes were neutral, and the camera interface Latent shoots through keeps picture
settings of its own, most likely left by Recipe Lab (the user used it, uninstalled it a few days ago).
The WB fine-tune A2/M2 on frames 4-7 is a real change to the stored settings: the user set it in the
camera's menu at about 11:00 for their own shooting. Nothing re-checked any of this: NeutralSettings.apply()
returns at once while NEUTRAL.TXT exists (since v0.35.1 on this card), yet loading film said "camera set
to neutral". The user's rule: any time they shoot with Latent, the base is neutral.

- `NeutralSettings.check()`: once a visit with a roll loaded (the first card read in front, the camera
  closed, not beside Sony's delete of an original: `SONY.tryLock`), it
  reads the 11 settings back and logs `neutral: read back in N ms: <all 11 as numbers>`, then
  `neutral: as Latent set them` or `neutral: changed since Latent set them: <id> a->b, ... (the camera
  now: ...); read only, nothing written`. Reads only: no write, no sync, no settle. Each read has a 1.5 s
  limit; a hang (or 'did not answer') writes `LATENT/NOANSWER.TXT` (8.3) and no check asks for 30 min. While
  that call's thread is still waiting (`NeutralSettings.unanswered()`), nothing of Sony's runs beside it: the
  filer's delete (also re-checked under `SONY`), a hardware develop (that frame develops in software) and
  opening the camera (a toast says why). It doesn't set `stuck`, so apply() and restore() run as in v0.46.0.
  No check after a Sony call has hung (`HardwareDevelop.hung()`, now set before `removeOriginal` lets `SONY`
  go). Every skipped check says why once. A damaged note is logged and left. apply() keeps the note when a
  write failed so that it may have reached the camera (an exception, or no answer), and says "not fully set
  to neutral" then; v0.46.0 deleted the note and said "left as it was". The check also runs on a Relaunch's
  first visit: it reads the settings right after Latent's own viewfinder visit.
- The viewfinder logs `picture: <the camera interface's picture keys>` and the full `parameters N:`
  list once a visit (from the parameters it already read; no new camera call), to find the keys that hold
  -1/+1/-1.
- Loading film says "camera set to neutral" only when it was (no earlier note), and the card read right
  after checks. `apply()`'s message no longer claims "left as it was" when its undo failed. A failure in
  the neutral step can no longer end a card read.
- Next (the user's call; each is a new camera write): make Latent's shots neutral at capture, in its own
  camera session (the interface's picture keys, once the log names them), which would leave the camera's
  own mode with the user's settings; and decide what happens to stored-setting drift (re-apply, adopt).

## What v0.46.0 changes (on the camera since 2026-10-18): the looks

The user asked for the best film emulation Latent can have, few options and no settings: they liked
Tri-X, Cuban Neg and Natural, not the others. They chose the lineup: those three rebuilt, Portra rebuilt
from scratch, and a new look, Painterly, after the photographer Alex Kittoe (alexkittoe.com).

- **A new film model** (`tools/make_luts.py`): the camera's sRGB back to light; hue moves in Oklab (the
  film's sensitivity); log exposure with interlayer effects; a print curve per dye layer (line, shoulder,
  toe, an eased slope above middle grey); dye crosstalk in density; a tinted paper black (`fade`) and
  white. Each print is scaled by the same film printed neutral, so its colour balance sits in the
  midtones. Cuban Neg's and Tri-X's tone curves and casts were fitted to v0.45.0's (which the user
  liked) and their colour now comes from the model. Painterly adds a `finish`: Oklab vibrance and tint
  by lightness. All tone is in the LUT now; every built-in's highlight and shadow are 0.
- **Painterly** was designed from measurements of 236 of Kittoe's photographs and 77 collages (Oklab
  percentiles, colour by tone band and hue, against the A5100 JPEGs in `testdata/` and the user's own):
  lifted blacks, whites below paper white, about 1.5x a camera's chroma in shadows and midtones,
  warm shadows, skies toward azure. No image of his is in the repository or the app. Its look file is
  `PAINTRLY.CUB` (8.3), and it has no ISO.
- **New grain** (`grain_tile_make` in `jni/filmcore.c`): overlapping random discs (lognormal radii,
  fixed per-size tables, a fixed count to each 16 px cell so writes stay in cache), a 3-tap blur, and a
  share of per-pixel noise; 1 fine, 2 medium, 3 coarse. Size 4 is Painterly's paper (`paper_finish`):
  rounded bumps lit from the upper left, fibres, a 32 px mottle. The amplitude by brightness changed too
  (`grain_init`; the paper has its own). Integer maths and fixed tables: the same tile on every machine.
  The hot loops are untouched (`asm-budget.sh`); only the tiles and the amplitude table changed, so
  every develop path still matches the others bit for bit.
- **Retired:** Classic Neg and Afterparty (`Stock.RETIRED`). `Stock.all` lists them last when their
  look is on the card, `Stock.offered` leaves them out of Choose film and the wheel, and MainActivity
  keeps two lists: `stocks` (offered) and `films` (every film a roll can be in, for `Stock.byId`). A
  roll in a retired film shows it in the viewfinder after the offered ones (`vfLooks`), and the wheel
  leaves it for the first or last offered film.
- **Looks on the card are upgraded once:** `Library.installLuts` replaces a bundled look whose first line
  is an earlier Latent's (`# Latent look.` or `# Film Lab look.`) but not this version's
  (`# Latent look 2.`, `LOOKS_VERSION` in `make_luts.py`); anything else is the user's and stays. Raise
  `LOOKS_VERSION` whenever the looks change, or cameras keep the old files.
- Choose film, the viewfinder's wheel and the previews show five films; the test tools use the five
  (the cache test puts each under three names, 15 files through its 8 slots).
- **Live view against the full lookup:** the composer is unchanged, but Cuban Neg's and Painterly's tables
  bend colour more, so the viewfinder's Y'CbCr table (17 points across colour) puts more values at a 4-bit
  level's edge than v0.45.0's looks did: up to 7.2% of screen values differ from the RGB lookup by one
  level, none by more (v0.45.0's looks: about 4%). The table's mean error stays at most 1.24/255 (limit
  1.5). `JniTest` and `frametest.c` allowed 6%; they now allow 8%, and JniTest also fails any value off
  by more than a level. The user was told; a finer live table is the fix if it ever shows.
- **The first frame's film made ready early** (`MainActivity.developNext`, `fl_prewarm`): a develop's
  first frame, or one after a frame that never reached its save, has its film read, its grain tile and
  its Y'CbCr table made on core 1 as the darkroom picks it, while the worker opens the catalogue and
  Sony decodes and scales the photo (~1 s), not in the develop's setup. Until now only a frame after a
  save had that (v0.43.0). `fl_prewarm` never waits any more (it's called on the UI thread): one asked
  for while another is being made runs right after it on the same thread, the latest only. The thread
  runs on core 1 or not at all (the pin is checked, as the develop helpers' are), and it lets go of
  Choose film's decoded previews first, as a block develop does. So memory never peaks above the
  develop's own setup: a new grain tile's workings are ~3.2 MB (1 MB of it the tile, kept), the film
  30 KB, the Y'CbCr table 94 KB, all in Latent's heap, while Sony's decode sits in its image memory, as
  the next frame's prewarm has sat beside Sony's encoder since v0.43.0. No Sony calls; every develop
  identical (`sony-test.sh` now also asks for the right film while the wrong one is still being made,
  and checks that the develop used it).
- The APK is 2.17 MB (five looks, down from six).

## What v0.45.0 changes (on the camera since 2026-10-18, with v0.46.0)

- **Debloat.** Gone with their code: the Lab; the Settings check, Speed, Screen, Shooting, Restart,
  Live look, Live view, Hardware and Develop tests and their PROBE screen; the menu's switches; the
  level. What they proved is fixed in code: Latent's viewfinder, focus first (a full press shoots once
  focus locks), the film look on live view (centre turns it off per visit), shooting neutral while a
  roll is loaded, three cores for the darkroom (`MainActivity.DEVELOP_THREADS`; helpers on cores 1
  and 2), the per-pair develop with its 1K lookup memory, the fast .cube reader, 2 MB transfers, the
  picture on its own 16-bit surface. The menu is This roll (Develop now when it applies, Change film;
  shown only when the roll has one of them) and All rolls (Photos). A half-press still waiting for
  the 6 s settle is dropped when the menu or Photos opens. The APK is ~2.48 MB, down from 2.59.
- **Photos.** One screen for every developed frame (see docs/GUIDE.md). Opened from the menu, DOWN on the
  camera back, the Playback button (if the camera passes it on), and after a roll of 12, 24 or 36
  develops. Never from the viewfinder or the darkroom. Nothing in it develops or ends a roll, and
  no develop starts over it: a waiting roll waits until it's left.
- **Rolls closed part-shot develop again.** v0.44.1 developed a roll of 12, 24 or 36 that Change
  film (or `Roll.tidy`) closed part-way only from its contact sheet, which Photos replaced. They now
  wait with ∞ batches and develop by themselves in the darkroom (the rest of the app, below).
- **The viewfinder:** the composer in one pass, Y'CbCr frames, a leaner look kernel, still-scene
  pacing, nothing made while hidden, the surface kept across MENU and the roll taken afresh when
  it's shown again (Change film behind MENU), the keys and the exposure scale in the side bars
  (`MENU Develop` only when the restart develops), notes and the film card on opaque plates.
- **The app:** the backlight (the darkroom's light, a 5 s peek, an idle rest), the battery guard,
  one power-save hold per develop, the save's settle overlapped, previews decoded once, the darkroom
  started with nothing queued ahead of it.
- **No camera write with Latent away** (see the rest of the app, below): an earlier v0.45.0 commit
  could finish a roll after Latent was left and then put the user's settings back behind the
  camera's own mode.
- Darkroom outputs are bit-identical to v0.44.1's (`tools/sony-test.sh`, and the develops compared at
  each step). Live view stays within one 4-bit level of v0.44.1's (but 2 of 46,656,000 values in
  `tools/frame-test.sh`), with the same mean. With one dither threshold (`FL_DITHER_GREEN` 0, the
  host tests' second build) about 5-8% of pixels differ (the Y'CbCr film and the one-pass dither:
  92.2-94.6% identical). The camera's build gives green the opposite threshold
  (`FL_DITHER_GREEN` 1), which moves green a level on about half the pixels by design, so only
  39-46% of pixels match v0.44.1's (frame-test 39.4%, `tools/test-jni.sh` 43.5-45.8%). That is more
  than the small share the rule above allows: it's the user's call (by eye, below;
  `FL_DITHER_GREEN` 0 is one threshold again).

## The software develop's cores (Mac-tested only)

The software develop (`fl_process_file`: the fallback when Sony's hardware develop is unavailable or a
frame falls back) started its look workers and its writer unpinned. They took the calling thread's
cores: core 3 alone, only as long as nothing had widened it (camera facts, below). Its threads now sit where
the block develop's do, and none can be on core 0:

- **A look worker on core 1 and one on core 2**, at the helpers' lower priority (`HELPER_CORES`,
  `HELPER_NICE`), each pin checked (`pin_checked`, which the block develop's helpers now share). A
  worker that can't have its core doesn't join; rows are independent, so the picture is the same.
- **The writer on core 3**, Latent's own, at Latent's priority, beside the decoding. It can't simply
  stay out (the frame needs its encoding). On core 3 its pin is never refused short of something badly
  wrong (the camera starts Latent there); it doesn't share the camera's leftovers on core 1 with a look
  worker at the helpers' lower priority; and the decoding and the encoding take turns, each running
  while the other waits on the card, leaving cores 1 and 2 to the look, as in the block develop. Core 1
  would spread the encoding further, but at the helpers' priority beside the camera's own work, for a
  path that runs only when the hardware fails.
- **No writer on core 3, or no worker on its core,** and the others leave before the first strip: the
  calling thread does it all, as with one thread. A thread that can't be started at all counts the same
  (before, that failed the frame with "cannot start worker threads").
- At most two workers, one per helper core (there were up to three). The darkroom asks for
  `availableProcessors` threads (4: the caller, the writer, two workers) unless `adaptThreads` has
  stored 1. It never raises it again: a camera whose software develop once ran time-sliced on core 3
  (CPU under 1.3x wall time) keeps the fallback on one thread, on core 3. Safe; only slower.
- The software line in `TIMING.TXT` has `ran=N` after `threads=`, and why a thread stayed out (as the
  hardware line's `threads=` does), e.g. `ran=3 (core 2 refused (errno 22))`.
- Every develop identical to the build without it (on its own branch, v0.45.0's: `compare-builds.sh`, 24
  of 24 at 1 and 3 threads and 12 of 12 at 4; LAKE.JPG is progressive and refused by both),
  `threads-test.sh` (39 develops with cores refused), `sanitize-test.sh`, `cache-test.sh`,
  `sony-test.sh`. No Sony or camera calls. Merged onto v0.46.0 with the first frame's prewarm: every
  develop identical to v0.46.0's (`compare-builds.sh` against 438a790's fltool, 32 of 32 with
  Painterly's paper; against v0.45.0 the grain differs, as v0.46.0 meant), `threads-test.sh` 52 of 52.

## Camera facts learned the hard way

- **A photo Latent's viewfinder just took isn't visible to Linux until the card is read afresh**
  (v0.22.1: catalogued 79 ms after the shutter, the file not seen in 30 s). Its name comes from the
  catalogue; its bytes only after the camera is given back. v0.47.0's focus check plan assumed
  otherwise; the check now runs after the restart.

- **Settings writes:** shooting mode must not start within about 6 s of a settings write, or the
  camera restarts. `goShoot` waits for this, and the camera back counts it down. That guards only
  Latent's own way to shooting, so no setting is written once Latent has left the front (the
  camera's own mode may be there, and may shoot at once). The power-save timer goes back in
  `onPause`, before the next screen resumes.
- **Handing over to the camera:** do it on shutter key release, or the camera won't focus.
- **File names:** the card only accepts 8.3 names.
- **No shelling out:** apps can't start other programs (`sync` and `logcat` both hung).
- **Photo times:** the camera reports file times that shift between power-ons, so rolls count by
  photo number.
- **Live view and capture inside Latent:** these work through Sony's camera API, from the UI thread:
  - focus with retries;
  - one photo, in Sony's catalogue within about 0.1 s;
  - live frames as small JPEGs, up to 19 a second;
  - a look on a 320 px frame took about 140 ms in v0.44.1.
- **Image memory:** once the app has opened the camera, Sony's image memory isn't available until the
  app closes. Photos shot inside Latent can only develop on the next open.
- **No tilt sensor:** the motion sensors give no readings on this body. (The level, made from live
  frames instead, is gone since v0.45.0.)
- **In-camera capture processing:** this isn't available to Latent. It was investigated to the end
  in v0.25.0–v0.30.0; `docs/CALLBACK-FINDINGS.md` has the evidence. The hook (`0x0120`) needs a memory
  map loaded first (`MemoryMapConfig.loadExtraMap`), and the only map this body ships (Portrait
  Lighting's) stops the camera hardware from opening. The experiment's code left with `ShootingTest`
  in v0.45.0 (it's in git before that). It's a closed topic; don't revisit it.

From the viewfinder work (each cost an install or a battery pull):

- **The screen plane must be 16-bit (RGBA4444) while the camera is open:** with Latent's 32-bit OSD
  the camera stores only the first picture (`Display.fullColour(false)` before opening, true only
  after giving it back).
- **Never use core 0:** it is the camera's own. A look thread and the overlay thread there (v0.41-0.42)
  starved its video path: live view tore into green and pink lines and the camera restarted itself.
  Where the camera starts Latent is no fence: Sony's Dalvik gives the process core 3 alone (logcat's
  `Application process N: cpumask=0x8`, the Speed test's `Cpus_allowed_list` 3), and a new thread takes
  the cores of the thread that made it, but there is no cpuset (the Speed test asked for all four cores,
  got them, and its helper ran on core 0). So the develops' helper threads pin themselves and check the
  kernel's answer (`pin_checked`), and one refused its core does no work. The viewfinder's threads pin
  with `fl_pin_core` and, refused, run on the cores they were started with (`Latent's core (…)` in
  `VIEWFIND.TXT`).
- **These cores are slow:** ~54 M dependent multiply-adds a second; memory reads ~60-90 MB/s, ~430 ns
  a missed line. The look is limited by memory traffic more than by arithmetic.
- **Asking for a 16-bit window does nothing here** (setFormat); a SurfaceView with its own format works.
- **Never free a bitmap a look thread or the presenter may still be using:** give it back, don't
  recycle it, on the live path. A reaper waits for the threads (v0.41.0's crash).
- **Never flush the catalogue while a picture may be storing** (`AvindexStore.loadMedia`,
  `waitAndUpdateDatabase`). The camera catalogues its pictures itself within ~0.5-2 s. Queries are
  fine.
- **No new camera calls, settings writes or camera-option values** (the preview sequence's options,
  picture sizes, compression) without a guarded check first. v0.45.0 adds none; it only makes fewer
  calls of the same kinds.
- Sony's DSP preview plugin exists but needs Sony's DSP programs; none ship on this body. The
  camera's own rendering (Creative Style, WB shift) could do looks natively, but the user ruled out
  camera recipes.

## The viewfinder (v0.45.0)

Shoot or a half-press opens Latent's viewfinder: live frames from the camera with the roll's film
look on them, Latent's type over them, the print developing in the corner, exposure compensation
(DOWN, the wheel), the film changed with the wheel (per frame on ∞ rolls). MENU with pictures shot
restarts Latent (Relaunch): the camera's image memory comes back only when the process ends. The
new process develops them in the red darkroom only on an ∞ roll or a roll they finished
(`wantsDeveloping`, or `developWaiting` at once with `developNow`); on a roll of 12, 24 or 36 still
part-way it develops any other roll waiting, else unprepares to the camera back, and the frames
develop once the roll is finished or with Develop now. The right bar says so: `MENU Develop` only
then (`UiState.menuDevelops`: shots, and an ∞ roll or `vfBase + taken >= length`), `MENU Back`
otherwise, as on the coach line. With nothing shot, MENU hides the viewfinder and keeps the camera
open; shown again, it takes the roll afresh (`vfResync`: the frame base, the roll's film with
`setFilm` and the wheel's neighbours prewarmed, and on another roll the picture numbering from the
card's highest), because Change film may have loaded another roll behind MENU (v0.44.1 kept the old
film and count, and could lock the new roll's shutter early). Nothing is shot while it's hidden, so
`vf.shots` is 0 there. Log: `LATENT/VIEWFIND.TXT`.

**How a frame is made (read before changing it):**

- **Asking for frames** (`FrameScheduler`, UI thread): the camera's preview sequence gives 320 px
  JPEG frames (compression 1/8, unchanged). A frame is asked for as soon as a look thread is free, in
  core order 2, then 1, then 3 (at background priority, only when the other two are busy), never
  closer than `MIN_FRAME_MS` (45 ms) after the last. None during the store quiet: at least
  `QUIET_FLOOR_MS` (1.5 s) after the shutter's answer, and on until the picture is in the catalogue,
  at most 3 s. Hidden behind MENU, or with the look off, one frame is taken and dropped every 400 ms,
  so the camera's frames are drained as they always were and nothing is made. A 100 ms watchdog keeps
  the stats and the quiet's end going (it was a 10-20 ms poll).
- **The pace** (`Pacer`, `PACE`): after 9 s untouched and 2 s still, a frame is only checked about
  every 250 ms, with a whole frame each second. A check (`FilmCore.F_STILL`) decodes the frame, takes
  its signature (mean brightness of 8 x 6 cells) and stops if no cell moved more than 4 from the still
  reference (`setStillRef`). Any key, the half-press, the scale, the film card or a picture storing,
  or a moved cell, and it's full rate at once. Off for the visit if the image core gives no signature.
  The constants are first guesses.
- **The composer** (`fl_frame` in `jni/filmcore.c`, one per look thread): the JPEG decoded as Y'CbCr
  as libjpeg holds it (no colour conversion; RGB only with no film, or for the host tests' `FL_F_RGB`);
  its signature; the look through a table indexed by (Y, Cb, Cr) holding the look's R'G'B', built per
  thread from the cached film as the darkroom builds its own (25 points along Y where the tone curve
  bends, 17 across colour, 28.9 KB); the histogram of the looked picture for Grid (every other pixel
  of every other row); a stretch to the screen's 540 x 480 (one word a source pixel). Then each screen
  row is **one pass**: the two stretched rows, the row's fade and the blue-noise threshold in one chain
  of multiply-adds that lands on 4 bits in each 16-bit lane, two pixels a store (37 instructions a
  pair), packed straight into an RGB565 bitmap that holds the 4-bit values exactly. Green takes the
  opposite threshold to red's and blue's (`FL_DITHER_GREEN` 1: faint colour speckle instead of
  brightness noise, smoother skies). Latent's type follows per run; opaque type is moved to the nearest
  4-bit colour, so it's solid instead of fizzing with the dither. The packing tables and thresholds
  live with the composer, made once for a screen format.
- **The overlay** (Latent's type and fades over the picture): drawn by Skia on the overlay thread
  (core 1, the look threads' priority) only when `Ui.overlayKey` changes, and laid into every frame
  by the composer. Unless Grid is on, the type keeps to two bands, rows 0-64 and 384-480
  (`Ui.OVL_TOP_END`, `Ui.OVL_BOTTOM_START`), and once a whole render has shown that, only the bands
  are cleared, drawn and read back.
- **The presenter** (core 3): puts the newest bitmap up on a 16-bit SurfaceView over the picture's
  area (the Screen test, v0.43: 31.5 frames a second there against 20.9 through Latent's 32-bit window)
  and draws what moves over it (`UiState.PART_PICTURE`): focus, the print, the histogram, toasts,
  and on opaque near-black plates (`0xFF111111`: the 565 surface bands anything translucent) the notes,
  the film card and the first visit's keys. The surface is made once, before the camera opens,
  and kept for the visit: behind MENU or with the look off it's moved off the screen, never made again
  with the camera open. A presented state carries when it runs out (`outOfDateAt`), so a card or a
  note leaves on time with frames or without.
- **Latent's window** draws only the side bars (`PART_WINDOW`), and only when `Ui.windowKey`
  changes: focus steps without the AF light, or what the exposure scale covers, don't redraw it.
- **The shutter:** focus first; the picture asked for before the print is kept; two print bitmaps
  drawn in turn, never freed while the presenter may draw them. A picture that won't save is
  `UiState.fatal`, full screen in every part, and the camera isn't given back until it stores (or the
  camera is switched off).
- **Logs** go out on a thread of their own (core 3, background priority), except the breadcrumbs
  that must be on the card before the camera is asked something that could hang it: opening, a full
  press, Latent's shutter, closing, holding the camera, a crash. Those are written at once on the
  thread that asks, the UI thread (`flushLog`; a crash's on the thread that crashed).
  MainActivity's DEVELOP.TXT and TIMING.TXT lines are appended where they're logged, on whichever
  thread logs them (`devLog`, `appendLog`), the UI thread included.
- **EV** isn't written to the camera once the viewfinder is closing (`applyEvNow` returns when
  `closing`): a wheel turn in the last 150 ms before leaving or a restart is dropped, not written on
  the way out.

**The shared caches** (`jni/filmcore.c`, any thread): up to 8 parsed films (least recently used
dropped) under a mutex, each look holding a reference, so a film dropped meanwhile is freed only when
the last look lets go. `FilmCore.cacheLut` reads a film ahead: the viewfinder warms the roll's film at
open and the films either side of each wheel turn, never while a picture may be storing. Grain tiles
are built under a lock and never freed; the darkroom's Y'CbCr table is reference-counted; the fixed
tables are made once (`pthread_once`). `fl_preview` keeps the last two neutral decodes, so Choose
film's full-size picture and its samples cost two decodes, not seven, and a wheel turn none. A block
develop drops them first (up to 1.4 MB). `forgetLut` forgets everything (the host tests start cold).
Each thread has its own last error (a pthread key: Android 2.3 has no `__thread`).

## The rest of the app (v0.45.0)

- **The light** (`Backlight`, through `MainActivity.applyLight` and `work`; nothing else in
  MainActivity sets `screenBrightness`, and Relaunch, its own process, sets only the darkroom's): the
  darkroom at 0.05; the wheel or an arrow there peeks at full for 5 s; a roll that developed with
  nobody pressing anything stays at 0.05 until a press. Still screens (the
  camera back, Choose film, the menu, the contact sheet) rest at 0.3 after 30 s. On a resting or
  rested screen the first press only wakes it, except the shutter, which wakes and acts. Never the
  viewfinder, the viewer, or anything while the camera is Latent's (`stillScreen` is false while
  `vf != null`: once the viewfinder has been hidden with nothing shot, no screen rests until Latent
  is left). Relaunch keeps the darkroom's light and has no peek. The camera's power-save timer is
  never touched for any of it.
- **Power:** one power-save hold per develop (no write per frame); an unwatched roll keeps the hold
  until its last originals are filed (at most 60 s); given back before the camera opens, with
  `POWER_SETTLE_MS` (1 s) after it before shooting, and in `onPause`.
- **The battery guard:** at 5% or less, not on a charger, no darkroom frame starts. A roll whose
  frames are all developed still finishes (in front; see below). Each TIMING.TXT line carries the
  battery's %, mV and temperature. After a charge, a roll of 12, 24 or 36 in the camera carries on at
  the next open, or with the centre button; a waiting roll by itself after 4 s untouched (the centre
  button on an ∞ roll shoots: `wantsDeveloping` is never true for one).
- **No camera write with Latent away.** A settings write within ~6 s of shooting restarts the
  A5100, and `goShoot`'s settle guards only Latent's own way to shooting, so nothing writes while
  the camera's own mode may be in front:
  - `refresh` reconciles neutral settings only while `resumed`; a card read finishing after
    `onPause` leaves it to `onResume`'s.
  - `loadRoll` applies them only while resumed; otherwise it logs `load film: Roll nnn loaded with
    Latent away; the camera is set neutral on the next open` and leaves `neutralTried` false, so
    the next refresh in front does it.
  - `startDevelop` returns unless resumed (its power-save hold is a write; a card read's answer can
    land after `onPause`).
  - `developNext` finishes a roll with nothing left only while resumed. Left during the last frame
    (`onPause` set `paused`), it stops still developing, as v0.44.1 did, and finishes on the next
    open: finishing ends the roll, and the card read after it would put the settings back.
  - The viewfinder's EV isn't written once it's closing (above).
  - Left as it was: `PowerSave.release()` in `onPause` (it runs before the next activity resumes,
    as it has since before v0.44.1, and dropping it would leave the longest timer set) and in
    `onCreate` (crash repair). A release after `onPause` (`endDarkroom`, the filing hold's) writes
    nothing: `onPause`'s already gave the timer back, and `release` returns with nothing kept.
- **Rolls that develop by themselves** (`Roll.undeveloped`, `rollsWaiting`, `developWaiting`): an
  ∞ roll's new photos, in the camera or replaced, and rolls of 12, 24 or 36 closed part-shot (Change
  film, or `Roll.tidy` after a crash). They develop in the red darkroom, oldest first, once nothing
  has been pressed for 4 s (`IDLE_BEFORE_DEVELOP_MS`) on the camera back, Choose film or the menu,
  never in Photos or its viewer (`developWaiting` returns there; `leavePhotos` counts the 4 s from
  leaving and asks again). After a restart to develop (`developNow`) they start at once.
  - The roll in the camera is left out by its folder, not by `isOpen()`: a closed roll that
    v0.44.1's sheet left `DEVELOPING` still waits. A frame whose original is gone from both the
    camera roll and NEG doesn't count (`toDevelop`), or a roll of only those would start and fail on
    every visit.
  - A closed roll keeps its state while it develops (`replaced()`: until or untilNo set). Marked
    developing, it would be an open roll, "in the camera" with nothing else loaded, and
    `reconcileNeutral` would set the camera neutral for it. `finishDevelop` marks it developed and
    opens Photos on it.
  - MENU on one holds every waiting roll until the next open (`waitingHeld`, cleared in
    `onResume`; "Paused. It carries on the next time you open Latent."). MENU isn't a press the 4 s
    counts, and the frame in hand outlasts it, so before this the darkroom came straight back.
  - One whose develop ended with frames that wouldn't develop isn't started by itself again this
    visit unless it has more frames (`waitingFailed`, cleared in `onResume`).
- **Any develop once the camera has been opened** (`Viewfinder.opened`) restarts Latent first
  (`restartToDevelop(why, roll, frames)`: the getting-ready screen shows that roll's film and about
  how many frames). Develop now there ends the roll on the card before the restart, so the restarted
  Latent finds it developing: its frames frozen from the last card read's `photos`, refused with no
  exposures or a low battery (the roll left as it was), `DEVELOPING` saved (rolled back if the save
  fails). Before, the restarted Latent found the roll still loaded part-way and showed the camera
  back. If anything was shot in this process (`vfWaiting`, `vf.shots`: only once the viewfinder
  closed itself), `photos` lacks those shots, so it only restarts, as before.
- **The darkroom:** Sony's 300 ms settle after each save now overlaps looking for the new photo on
  the card (`HardwareDevelop.Settle`): Sony sees the same calls in the same order with the same gap.
  `save=` in TIMING.TXT is now to the encoder's answer, and `find=` holds the settle as `(settle M)`.
  The look kernel prefetches its rows. The roll is asked about once per develop; progress posts at
  most four a second; nothing of Choose film's is queued ahead of a develop.
- **Photos:** `Roll.developedAll` lists every roll's folder once and finds the prints in the last card
  read's listing. The viewer keeps the frame on show and its neighbours decoded (three previews of
  ~1.4 MB, `Slots`), the thumbnail standing in, never a black screen. 100% is a photo pixel to a
  layout pixel, not to a dot: the crop is `zoomViewW()` x 480 = 854 x 480 (the layout is 853.3
  wide), drawn onto the panel's 640 dots, so 4 photo columns are filtered into 3 dots and rows are
  1:1 (the photo keeps its shape; 640 columns would stretch it). At the centre it is
  `FilmCore.preview`'s crop (it decodes only those rows and columns; no film, no grain); a move goes
  through `Loupe`, opened on the first move (which reads the photo through) and closed on the worker.
  Every way out of Photos lets go of all of it (`closePhotos`, `photosLeft`); late decodes are dropped
  by generation. The thumbnail cache holds at most 64.
  - A decode on the worker that runs out of memory is caught there, where an uncaught one would end
    Latent (with the camera open, at worst). A thumbnail's (`loadThumb`) lets the thumbnail cache
    go, and the cell stays grey until the next page turn asks again (`thumbnails: out of memory at
    X, the cache let go`, at most 3 lines); Choose film's hero keeps its sample standing in, and a
    sample is simply left out.
  - A viewer preview is remade only if it meets neither side of 720 x 480 (v0.44 and earlier's
    fitted 640 x 480); a 16:9 photo's is 720 x 405, and was remade on every view.
  - The camera back's ∞ prints are loaded again by every way back to it (`toBack`, `hideViewfinder`,
    `leavePhotos`), in case Photos' pages pushed them out of the cache. Leaving Photos for Choose
    film keeps the film and length being browsed.
  - The caption's shutter speed: API 10's ExifInterface (jhead) gives a rounded decimal ("%6.4f"
    below 0.010 s, "%5.3f" above, of a float), so 1/60 reads 0.017 and 1/320 0.0031. `Photos.shutter`
    takes an exact speed first, then the speed whose jhead string matches (1/4000 for 0.0003, which
    1/3200 shares), then the nearest within half a third-stop; anything else shows as it is.
    LogicTest checks every speed's string and rational.
- **Playback:** `ISV_KEY_PLAY`, read once by reflection from `ScalarInput`'s static fields (nothing is
  called on the camera). Buttons Latent doesn't use are noted, one line a visit in DEVELOP.TXT.

## The next camera visit: what to check, and the lines that answer it

**Confirmed by the user (by 2026-12-01):** neutral and Exit Latent (v0.48.0), the focus boxes and Flexible Spot
(v0.47.0). **`screenBrightness` is not honoured** (the user, 2026-12-01): nothing dims. The checklists for those are
kept below as the record of what to look for if they ever regress. Everything else here (the speed and cache
figures, the power-save API, the Playback key, the final review's fixes) hasn't been reported back yet.

Neutral (v0.48.0), confirmed (its first visit was the first time Latent set the interface's picture keys):

- **Install, open Latent, half-press.** The camera back says "Getting ready…", then "Shooting in N s" (the A2/M2
  the user set is written back to 0 and adopted as theirs). DEVELOP.TXT: `neutral: changed since Latent set
  them: 0x01070017 0->2, ...` then `wrote ...` lines and `neutral: set again for shooting`.
- **In the viewfinder**, VIEWFIND.TXT: `picture: setting to 0: contrast -1, saturation 1, sharpness -1` then
  `picture: neutral (N ms)`. Take one test shot (into IGNORE.TXT afterwards if the user wants), after the 3 s
  hold. `start: camera on for N s` must keep climbing on the next start (no restart).
- **The next visit's `picture:` line** says whether the keys stayed 0 (written once) or came back -1/+1/-1
  (then each visit writes them, and the first shot waits 3 s each time).
- **The developed frame**: DEVELOP.TXT `picture DSC....JPG: Standard 0/0/0, WB shift 0 · 0, DRO off: neutral`.
  Compare it by eye with an own-mode shot of the same scene (the `pro-color-mode` question).
- **Exit Latent** from the menu: "Your camera settings are back: A2 · M2, contrast +1, saturation +1, DRO Auto"
  (NEUTRAL.TXT's Oct 16 values with today's A2/M2), the countdown, then the camera's own shooting. Shoot one
  frame there: its EXIF should show A2/M2 and contrast +1 (the user's own). Open Latent again: DEVELOP.TXT `exit:
  1 photo(s) shot in the camera's own mode since Exit Latent, kept off the rolls`, and that photo isn't on Roll 005.
- If anything restarts the camera: `NEUTRAL_PICTURE = false` in Viewfinder turns the session write off alone.

The looks (v0.46.0): the first run (2026-10-18, Roll 005) confirmed the five looks replaced on the card,
the first frame's film ready (`setup=14 (ready)`) and the prints within about a level of the Mac's. Still open:

- By eye, on the user's own photos: every look, and Painterly's paper on a phone or computer at full
  size. The user judges these; the numbers in `make_luts.py` and `Stock.java` are where to change them.

Then, before anything else:

- **MENU from a viewfinder with nothing shot**, then about 20 s on the camera back and the menu. No
  frozen picture may sit over the camera back (the surface is moved off the screen, not removed;
  whether Android 2.3 moves it is the one thing the Mac can't show). Then half-press back in: the look
  should return on its surface.
- **No green or pink tearing in live view, and every picture stores.** None is expected: core 0 is
  untouched, the OSD stays 16-bit, and there's no new camera call.
- **Is `screenBrightness` honoured?** No (the user, 2026-12-01). Is the darkroom visibly dimmer than the camera back, and does a
  still screen drop after 30 s? If neither, Sony ignores it and the light saves nothing (it costs
  nothing either). A names-only listing of Sony's `DisplayManager` methods might then find its own
  backlight control (nothing invoked).

Focus (v0.47.0); the boxes and Flexible Spot are confirmed:

- **The boxes.** Point the bracket at something small right of the middle (on Center) and half-press:
  the green box should sit on it. `VIEWFIND.TXT`'s `camera's focus: status 1, areas [...]` lines name
  the cells. If the boxes are off, the grid isn't the whole picture: fix `Focus.GRID`.
- `focus area center, spot midium at -752, 361: drawn at …`: the camera's own area as read. Switch the
  camera to Flexible Spot, move it, open Latent: the bracket should follow (else `Focus.areaBox`'s
  mapping and `Focus.SPOT` need the camera's numbers).
- **A miss on purpose.** Half-press on something near, keep holding, turn to something far, shoot,
  leave with MENU: the camera back should say "Frame N: missed focus". `DEVELOP.TXT`'s
  `focus check DSC0….JPG: …` line gives the scores, the cells (`from the photo` or `from the lock`) and
  `read + measure` ms (the estimate is about a second). `VIEWFIND.TXT` should say `focus check: …
  not readable here` for each shot (if it says a verdict instead, Linux does see new photos: the
  amber print then works in the viewfinder).
- **A dim room**, slower than 1/30: `steady: … waiting`, `steady: frames a-b moved x, y px …` and
  `steady: taken on a still frame / at the limit / with no frame to judge by, N ms after the press`.
  Compare the soft ones with the card's (about half of its ten slow frames were soft).
- **Shutter lag at 1/60 and faster:** `picture asked for N ms after the full press`, as v0.45.0's.

`VIEWFIND.TXT`:

- `speed: …; a load chased through 8/16/32/64/128/256 KB: a/b/c/d/e/f ns` (once a visit, at frame
  40): where the time jumps is the end of the level-1 cache, and a second step shows a level 2. It
  decides how big the live film may be (the Y'CbCr film is 28.9 KB; 19.6 KB as single words).
- `cpu: … part 0x…`: Cortex-A5 (0xc05) or A9 (0xc09).
- `live: N frames in 10 s, M ms each (decode, sig+sharpen, look, compose, of it one pass, type)`:
  look and compose against v0.44.1's (decode 23-50, look 23-25, compose 80-86 ms; ~11.1 frames a
  second). The estimate is 70-100 ms a frame. The same line has `late a+b+c`, `N ms from the camera to
  the screen`, `N without a bitmap`, `still pace N s`, `N drained` and the battery.
- `pace: still, nothing touched for 9 s …` and `pace: full rate (why) after N s slow`: whether the
  signature jitters on a still scene. Set the camera on a table for 15 s; any key or a pan should go
  back to full rate at once.
- `live again N ms after the shutter`: about 1.5-3 s with today's floor. Whether to lower
  `QUIET_FLOOR_MS` is the user's call, once these are in.
- `the picture's surface off the screen (kept for the return)`, `… on the screen again, N ms after
  the return`, `hidden (MENU): …`, `shown again after N s hidden (M frames drained)`; no `live:` line
  while hidden.
- `overlay: the type keeps to rows 0-64 and 384-480, only those drawn from now on`, and `overlays of
  N ms` lower than v0.44.1's.
- `film cached: X in N ms` at open; the wheel's film on the next frame.
- `look off by you: the camera's own view` after centre: the camera's own live view should move, not
  freeze, and the next `live:` line shows no frames made and `N drained`.
- `catalogue: N photos in M ms (folder and number only)`, and no `answered differently` line.
- `visit: N min, battery A -> B, N s of it at the still pace`: with the stats lines' battery, the mV
  slope per minute, still against moving.

`TIMING.TXT`, each hardware line. It runs `decode= image= develop= save= find=N (settle M)
orient=`, then `(read … look … write …)` and the look's details (`xfine` or `fine`, `rows=`,
`block=`, `threads=`, `setup=`, `draws=`), then `total=`, the battery, and last the orientation's
outcome in brackets. No time is logged for the negative's copy (it runs on the filer).

- `develop=N` and the `(read … look … write …)` after `orient=`, against a v0.44.1 roll in the same
  film: the prefetch should take an estimated 0.15-0.25 s off the look. `save=` about 300 ms lower
  than v0.44.1's (the settle moved); `find=`'s `(settle M)` is the part of the 300 ms the card
  listing didn't cover; `total=` lower by up to 300 ms. Every print still in the catalogue and the
  right way up.
- `battery=N% NmV T C` after `total=`: the mV slope per frame.
- Only if a frame falls back to software: its line's `threads=4 ran=4` (the caller and the writer on
  core 3, workers on 1 and 2). `ran=1` with a note in brackets: a core was refused, and the frame
  developed on one thread. `threads=1`: `adaptThreads` stored it earlier.

`DEVELOP.TXT`:

- `Roll nnn: developing N frame(s); power-save A->B` (or `already longest`, `unchanged (…)`): whether
  Sony's power-save API works on the A5100, and its units.
- `leaving: … N s since the last press`: after the camera's own power-save sends Latent away from the
  viewfinder, N should be near the Power Saving Start Time.
- `keys: not used here […]; Playback is scan code N` (or `not named by the camera`): the Playback key
  census. If it isn't `ISV_KEY_PLAY`, map the scan code it reports.
- `Photos: X opened for 100% in N ms`: what the region decoder's first move costs here; `Photos: X at
  100%: …` when a view couldn't be made.
- No `kept the original` lines after an unattended roll; the sheet shows `Filing N negatives…`, then
  they're filed in the same visit.
- `viewfinder: shown again on Roll nnn (N exposed): the roll changed behind MENU` after Change film
  with the viewfinder hidden; the live view in the new roll's film, its count from its own frames.
- `restarting to develop: Roll nnn to develop` after Develop now with the viewfinder hidden, then
  `Roll nnn: developing N frame(s)` from the restarted Latent (before, it came back with the roll
  still loaded).
- Rarely: `load film: Roll nnn loaded with Latent away; the camera is set neutral on the next
  open`; `thumbnails: out of memory at X, the cache let go`.

The final review's fixes, to try on the camera:

- **Change film part-way** through a roll of 12, 24 or 36, then leave the camera back alone for
  4 s: the old roll develops in the red darkroom (after a restart, if the viewfinder was opened in
  this process), and Photos opens on it. Not while Photos is up: it waits until Photos is left,
  then 4 s. MENU in that darkroom: "Paused. It carries on the next time you open Latent", and it
  doesn't come back by itself in this visit.
- **Change film with the viewfinder hidden** (half-press, MENU with nothing shot, MENU, This roll,
  Change film, load, half-press at once): the new roll's film live and its own count, and the wheel
  can change its film until its first frame.
- **Develop now with the viewfinder hidden:** one restart, then the darkroom on that roll.
- **Leave during a roll's last frame** (the power button, or plugging in USB): nothing finishes in
  the background. On the next open the roll finishes in front, and "Your camera settings are back"
  shows then.
- **Captions:** shutter speeds as the camera shows them (1/60, 1/320, 1/1600; not 1/59, 1/323,
  1/1667).

Also by eye:

- A half-press right after an ∞ roll's batch ends may show "Getting ready…" on the camera back for
  up to 1 s (the power-save settle), then the picture stores as usual. After the camera's roll of
  12, 24 or 36 finishes, Photos is up, and a half-press there waits with nothing on screen for up
  to 6 s while your settings are put back (plus up to 1 s if a filing hold was kept), then goes to
  the camera's own shooting mode.
- The battery guard's message at 5%; the darkroom's text readable at 5% light.
- The side bars' labels, and `⦿ Look` / `MENU Back` turning `MENU Develop` after a shot on an ∞
  roll, or on the last frame of a roll of 12, 24 or 36 (part-way it stays `MENU Back`, and MENU
  then restarts to the camera back).
- DOWN's exposure track keeping up with the wheel; notes and the card on solid plates with no ghost
  behind them; the first visit's keys, once ever.
- Photos through a long roll with no out-of-memory.
- Green's opposite dither threshold in skies (the user may judge it against
  `tools/frame-test.sh --render`).

## Left on purpose (v0.45.0)

- **D4**, the look writing straight into packed output blocks (no per-row gather copy: ~0.3 s of
  core 3 a frame, ~0.1 s of wall time). Worth a camera-measured step only if TIMING.TXT still shows
  the copy's cost after the prefetch.
- **D5**, developing the decoded source in place and saving it directly (no output image: -0.44 s a
  frame). Needs a camera check that Sony's encoder takes the padded 6080 x 4048 canvas and keeps the
  EXIF. The Develop test is gone, so a one-off check is the user's call.
- **D6**, saving frame N while frame N+1's look runs (an estimated ~35% off a frame, two frames in
  flight). High risk; needs a guarded camera check first. See `docs/DEVELOP-SPEED.md`.
- **LV4**, streaming each live frame a scanline at a time (an estimated 5-7 ms a frame and less bus
  traffic beside the camera's video path). A larger restructure of `fl_frame`; worth it once the
  camera's `live:` numbers are in.
- **Sharpening** (`FL_SHARPEN`, built, off): 18-25 instructions a source pixel (~5-7 ms a frame),
  over the ~3 ms allowed, and edges only a little crisper under the 4-bit dither.
- **640 px frames:** 1.5x the detail, an estimated 25-40% fewer frames a second, and another value of
  the frames' camera option (640 is asked for today only when 320 gives no frames).
- **Frame compression:** the preview sequence's compression is a camera option; no new value in this
  version.
- **-mtune:** measured with `asm-budget.sh`: every candidate made some hot loop worse (cortex-a5 cost
  the darkroom's pair loop 4-5 instructions a pair).
- **A smaller live film** waits for the probe's cache line.

## Off by choice

- The Lab, the settings and the on-camera tests (removed in v0.45.0 at the user's wish; v0.44.1 in
  git has them all).
- The level (removed with its code in v0.45.0; the user didn't want the line).
- Moving grain (`MOVING_GRAIN`, "noise"), the shutter blink, the exposure numbers brightening on a
  half-press, the LIVE pill (only LOOK OFF shows), the exposure meter at 0.
- Direct shutter (`DIRECT_SHUTTER`) and the exposure listeners (`EXPOSURE_LISTENERS`): no picture
  was ever stored with them on.
- `DIAG`: `LIVE.JPG`, the 16/32-bit copy probe and each core's clock, once a visit, are in the
  history already; off, so they cost live view nothing.

## Card housekeeping

`LATENT/` holds what Latent needs: `LUTS/` (with the retired `CLASSNEG.CUB` and `PARTY800.CUB` while a
roll in them may still develop), the `ROLLnnn/` folders, `NEUTRAL.TXT` (the user's own
settings while a roll is loaded: never delete it then), `SHOTS.TXT`, `IGNORE.TXT` (test photos kept
off rolls; still read), and the logs `VIEWFIND.TXT`, `TIMING.TXT` and `DEVELOP.TXT`.

The rest are leftovers the user can delete: `FW/`, `LOGCAT.TXT`, `DARKPROC.TXT`, `LIVEVIEW.TXT`,
`LIVELOOK.TXT`, `LIVEFRM.JPG`, `LIVE.JPG` (no longer kept each visit), and the removed tests' logs:
`SPEED.TXT`, `SETTINGS.TXT`, `HWTEST.TXT`, `DEVTEST.TXT`, `SCREEN.TXT`, `SHOOTING.TXT`, `RESTART.TXT`,
`MEMMAP.TXT`. `VFLOG.TXT` is the camera's own log, saved only when a picture hasn't stored 4 s after
live view restarts; one there is worth reading. If playback ever says "unable to display" on older
photos, restarting the camera has fixed it (the files were intact).
