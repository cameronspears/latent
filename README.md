# Latent for the Sony A5100

*Shoot the roll. Develop it later.*

**You need:** a Sony A5100 and a Mac. Windows can't build it yet, and there's no ready-made download.

Latent is an app that runs inside a Sony A5100 and turns it into a film camera. You load a film,
shoot a roll, then develop it. Each photo comes out with that film's colour and grain, and lands
in the camera's own playback beside your other photos. Your original is kept too, so nothing is lost.

| | |
|---|---|
| ![Choose film: your last photo in Cuban Neg, the roll length beside it](docs/images/choose-film.jpg) | ![The viewfinder: live view in the film look, focus locked in green](docs/images/viewfinder.jpg) |
| **Choose film**, shown on your own last photo | **The viewfinder**, with the film's look live |
| ![The darkroom: frame 5 of 12 developing under a red safelight](docs/images/darkroom.jpg) | ![Photos: every developed frame, grouped by roll](docs/images/photos.jpg) |
| **The darkroom**, developing the roll | **Photos**, every developed frame by roll |

*These are Latent's real screens, drawn on a Mac from the same code the camera runs.*

## Is it for you?

- **Camera:** a Sony A5100. It's the only camera Latent has been tested on. Other Sony cameras
  that take PlayMemories apps, Sony's add-on apps for its cameras (A6000, A5000 and others),
  might work, but nobody has tried.
- **Computer:** a Mac, Apple Silicon or Intel. There's no ready-made Latent download yet, so you
  build the app yourself, and that only works on a Mac.
- **Patience:** about an hour the first time, mostly waiting for a 2.5 GB download. Installing
  a new version after that takes 2 minutes.
- **Status:** early, made by one person for their own camera. Version 0.47 runs on the A5100.
  The newest, 0.48, is what you'll build: it passes every test on the Mac and hasn't run on
  the camera yet.
  [What the camera has yet to confirm](docs/GUIDE.md#known-limits-and-what-the-camera-hasnt-confirmed-yet).

## Is it safe?

- **Your photos:** an original photo leaves the camera roll only after its developed copy is saved
  and the original has been copied to the card's `LATENT` folder and checked byte for byte. If any
  step fails, the original stays where it was.
- **Your settings:** while you shoot, Latent sets a few picture settings (white balance, Creative
  Style, DRO) to plain values so every film starts from the same picture. It saves yours first, and
  **MENU → Exit Latent** puts them back.
- **Your camera:** Latent installs like any PlayMemories app and removes the same way. It's
  installed with Sony-PMCA-RE, a free community tool, not Sony's store, so use it at your own risk.

## Install

You'll type a few commands into **Terminal**, the Mac app for typed commands. Copy each one, paste
it into Terminal and press Return. Wait for each to finish before the next.

**1. Get Latent onto your Mac.** On this project's GitHub page, press the green **Code** button,
then **Download ZIP**. Double-click the ZIP in Downloads to unzip it. Open Terminal (press ⌘ Space,
type "Terminal", press Return), type `cd ` with a space after it, drag the unzipped folder onto the
Terminal window, and press Return. Terminal is now in the project's folder, where every command
below runs. (Developers: `git clone https://github.com/cameronspears/latent.git` works too.)

**2. Install what the build needs** (once).
- Java 11 and Java 21, both free. On [adoptium.net](https://adoptium.net/temurin/releases/),
  choose macOS, your Mac's chip (aarch64 for Apple Silicon, x64 for Intel) and the version, then
  download the `.pkg` and open it. Do this once for 11 and once for 21. The setup needs 21, and
  the build itself uses 11. To see which chip you have: Apple menu → About This Mac.
- Apple's command-line tools (the build's checks use Python, which comes with them). If a box
  says they're already installed, that's fine:

  ```bash
  xcode-select --install
  ```

- On an Apple Silicon Mac only, Rosetta:

  ```bash
  softwareupdate --install-rosetta --agree-to-license
  ```

**3. Build the app.** The first command downloads Android's build tools (about 2.5 GB, once) and
ends with `toolchain ready`. The second builds Latent in a minute or two and ends with `BUILD OK`.
`Latent.apk` is now in the project's folder.

```bash
tools/setup-toolchain.sh
```

```bash
./build.sh
```

**4. Get the installer.** On the
[Sony-PMCA-RE v0.18](https://github.com/ma1co/Sony-PMCA-RE/releases/tag/v0.18) page, under
**Assets**, download the file named exactly `pmca-console-v0.18-osx`. Then move it into the
project's folder and mark it as a program your Mac may run:

```bash
mkdir -p tools/pmca && mv ~/Downloads/pmca-console-v0.18-osx tools/pmca/
```

```bash
chmod +x tools/pmca/pmca-console-v0.18-osx
```

**5. Connect the camera.** Charge the battery. On the camera, set **MENU → Setup → USB Connection
→ Mass Storage**. Connect it to the Mac with its USB cable and turn it on.

**6. Install Latent.** `sudo` lets the installer reach the camera over USB, so it asks for your
Mac's password. Nothing shows as you type it; that's normal. Wait for `Task completed successfully` and don't unplug before then.

```bash
sudo tools/pmca/pmca-console-v0.18-osx install -f Latent.apk
```

If macOS says the installer "can't be opened", open **System Settings → Privacy & Security**,
choose **Open Anyway** for it, and run the command again.

**7. Open it.** Unplug the camera, turn it off and on, then
**MENU → Application → Application List → Latent**.

### If something goes wrong

- **A command ends without `toolchain ready` or `BUILD OK`:** check everything in step 2 is
  installed, then run the same command again.
- **The installer can't find the camera:** check **USB Connection** is **Mass Storage**, the camera
  is on, and the cable carries data (some charging cables don't). Then try again.
- **Still stuck:** [open an issue](https://github.com/cameronspears/latent/issues) with the last 20
  lines Terminal printed.

## Your first roll

1. **Choose a film.** Latent opens showing your last photo in a film's look. Turn the wheel to
   try each film. Press UP or DOWN to pick the roll's length: 12, 24, 36 or ∞ (never ends).
2. **Load it.** Press the centre button. The first time, the camera needs about 6 seconds to take
   Latent's settings; the screen counts down "Shooting in 6 s" and then opens the viewfinder.
3. **Shoot.** Half-press the shutter to focus (where it focused turns green), then press
   all the way. Shoot as normal.
4. **Develop.** A roll of 12, 24 or 36 develops when it's finished, or sooner with
   **MENU → Develop now**. An ∞ roll develops whatever you've shot each time you come back to
   Latent. The darkroom glows red and takes about 7 seconds a frame. Leave the camera on.
5. **See them.** Photos opens on the finished roll. The developed photos are also in the camera's
   own Playback, Wi-Fi transfer and Imaging Edge, like any other photo.

The five films are **Natural 100** (true colour, for anything), **Portra 400** (soft and warm, for
people), **Cuban Neg 400** (hard and warm, for sunny days), **Painterly** (matte and luminous, for
travel) and **Tri-X 400** (black and white, for people and night). You can add your own looks too.

**When you're done:** **MENU → Exit Latent** puts your camera settings back and returns to the
camera's normal shooting. Photos you take after that stay yours and never join a roll.

**To remove Latent:** **MENU → Application → Application Management → Manage and Remove**.
Your photos, and the `LATENT` folder with your originals, stay on the memory card.

## Where your photos go

- **Developed photos** go into the camera roll as new photos, with the original's date and
  exposure. Latent's Photos shows them by roll.
- **Originals** move to `LATENT/ROLL001/NEG/` (one folder per roll) on the memory card. Copy them
  off like any file when the camera is connected as Mass Storage.
- **Logs** in `LATENT/` (`DEVELOP.TXT`, `TIMING.TXT`, `VIEWFIND.TXT`) record what Latent did, if
  something ever looks wrong.

## Learn more

- **[Using Latent](docs/GUIDE.md):** every screen and button, how the looks are made, adding your
  own looks, and what the camera has yet to confirm.
- **[How Latent works](docs/HOW-IT-WORKS.md):** for developers. Building, the Mac tests (no camera
  needed), where the code lives, and how the develop and live view work.
- **[Notes for the next session](docs/HANDOVER.md):** where the work stands, in detail.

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
