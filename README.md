# Latent for the Sony A5100

*Shoot the roll. Develop it later.*

**You need:** a Sony A5100, a USB cable, and a Mac or a Windows PC for 10 minutes to install it.

Latent is an app that runs inside a Sony A5100 and turns it into a film camera. You load a film,
shoot a roll, then develop it. Each photo comes out with that film's color and grain, and lands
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
- **Computer:** a Mac or a Windows PC, just to install it. Installing from a Mac is tested.
  Installing from Windows needs no extra drivers but hasn't been tried yet: if you're first,
  [say how it went](https://github.com/cameronspears/latent/issues).
- **Status:** early, made by one person for their own A5100, and in use on it.

## Is it safe?

- **Your photos:** an original photo leaves the camera roll only after its developed copy is saved
  and the original has been copied to the card's `LATENT` folder and checked byte for byte. If any
  step fails, the original stays where it was.
- **Your settings:** while you shoot, Latent sets a few picture settings (white balance, Creative
  Style, DRO) to plain values so every film starts from the same picture. It saves yours first, and
  **MENU → Exit Latent** puts them back.
- **Your camera:** Latent installs like any PlayMemories app and removes the same way. It's
  installed with Sony-PMCA-RE, a free community tool, not Sony's store, so use it at your own risk.

## Install (about 10 minutes)

The steps are the same on both, except step 3. Windows installs by clicking; a Mac uses two typed
commands.

**1. Download two files.** Both are free, and both land in your Downloads folder.
- **Latent:** on [Latent's downloads](https://github.com/cameronspears/latent/releases), the
  newest version is at the top. Under its **Assets** (press it if it's folded), download
  `Latent.apk`.
- **The installer:** from [Sony-PMCA-RE v0.18](https://github.com/ma1co/Sony-PMCA-RE/releases/tag/v0.18),
  under **Assets**, download the file named exactly:
  - Windows: `pmca-gui-v0.18-win.exe`
  - Mac: `pmca-console-v0.18-osx`

**2. Connect the camera.** Charge the battery. On the camera, set **MENU → Setup → USB Connection
→ Mass Storage**. Connect it to your computer with its USB cable and turn it on.

**3. Install Latent.**

<details open>
<summary><b>On Windows</b></summary>

1. Open `pmca-gui-v0.18-win.exe` from Downloads. If Windows says "Windows protected your PC",
   choose **More info**, then **Run anyway**.
2. Go to the **Install app** tab and choose **Select an apk**.
3. Press **Open apk...** and pick `Latent.apk` in Downloads.
4. Press **Install selected app**. Wait for `Task completed successfully` in the window, and don't
   unplug before then.

If it says it can't use the camera, close it, right-click it and choose **Run as administrator**.
These Windows steps haven't been tried yet, so please
[say how it went](https://github.com/cameronspears/latent/issues).

</details>

<details open>
<summary><b>On a Mac</b></summary>

Open **Terminal**, the Mac app for typed commands (press ⌘ Space, type "Terminal", press Return).
Copy each command below, paste it into Terminal and press Return.

```bash
cd ~/Downloads && chmod +x pmca-console-v0.18-osx
```

```bash
sudo ./pmca-console-v0.18-osx install -f Latent.apk
```

`sudo` lets the installer reach the camera over USB, so it asks for your Mac's password. Nothing
shows as you type it; that's normal. Wait for `Task completed successfully` and don't unplug
before then. If macOS says the installer "can't be opened", open **System Settings → Privacy &
Security**, choose **Open Anyway** for it, and run the second command again.

</details>

**4. Open it.** Unplug the camera, turn it off and on, then
**MENU → Application → Application List → Latent**.

To update later, download the new `Latent.apk` and do steps 2 to 4 again.

### If something goes wrong

- **The installer can't find the camera:** check **USB Connection** is **Mass Storage**, the camera
  is on, and the cable carries data (some charging cables don't). Close anything that opens photos
  from a camera by itself (Photos, OneDrive, Google Drive, Dropbox), then try again.
- **Mac, "No such file":** check both files are in Downloads with exactly the names above. A
  browser sometimes adds a number, like `Latent (1).apk`.
- **Still stuck:** [open an issue](https://github.com/cameronspears/latent/issues) with the last 20
  lines the installer printed.

## Your first roll

1. **Choose a film.** Latent opens showing your last photo in a film's look. Turn the wheel to
   try each film. Press UP or DOWN to pick the roll's length: 12, 24, 36 or ∞ (never ends).
2. **Load it.** Press the center button. The first time, the camera needs about 6 seconds to take
   Latent's settings; the screen counts down "Shooting in 6 s" and then opens the viewfinder.
3. **Shoot.** Half-press the shutter to focus (where it focused turns green), then press
   all the way. Shoot as normal.
4. **Develop.** A roll of 12, 24 or 36 develops when it's finished, or sooner with
   **MENU → Develop now**. An ∞ roll develops whatever you've shot each time you come back to
   Latent. The darkroom glows red and takes about 7 seconds a frame. Leave the camera on.
5. **See them.** Photos opens on the finished roll. The developed photos are also in the camera's
   own Playback, Wi-Fi transfer and Imaging Edge, like any other photo.

The five films are **Natural 100** (true color, for anything), **Portra 400** (soft and warm, for
people), **Cuban Neg 400** (hard and warm, for sunny days), **Painterly** (matte and luminous, for
travel) and **Tri-X 400** (black and white, for people and night). You can add your own looks too.

**When you're done:** **MENU → Exit Latent** puts your camera settings back and returns to the
camera's normal shooting. Photos you take after that stay yours and never join a roll.

**To remove Latent:** **MENU → Application → Application Management → Manage and Remove**.
Your photos, and the `LATENT` folder with your originals, stay on the memory card.

## Where your photos go

- **The list of frames** lives in `ROLL.TXT`. If a save stops between files, Latent can
  reopen the previous list from `ROLL.BAK`. Keep both files with the roll.
  If the list looks empty, Latent checks the roll folder for photos before you change film.
  It keeps other files in the folder too.
- **Developed photos** go into the camera roll as new photos, with the original's date and
  exposure. Latent's Photos shows them by roll.
- **Originals** move to `LATENT/ROLL001/NEG/` (one folder per roll) on the memory card. Copy them
  off like any file when the camera is connected as Mass Storage.
- **Logs** in `LATENT/` (`DEVELOP.TXT`, `TIMING.TXT`, `VIEWFIND.TXT`) record what Latent did, if
  something ever looks wrong.

## Learn more

- **[Using Latent](docs/GUIDE.md):** every screen and button, how the looks are made, adding your
  own looks, and known limits.
- **[How Latent works](docs/HOW-IT-WORKS.md):** for developers. Building it yourself, the Mac tests (no camera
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
  of Alex Kittoe (alexkittoe.com), studied for their tone and color; none of his images are used or
  shipped. Color moves are made in Björn Ottosson's Oklab color space. The grain follows the idea of
  film grain as overlapping random grains (Newson, Delon and Galerne's Boolean model); no code was
  copied.
- The camera-app approach (Android 2.3 / API 10, armeabi, v1 signing, scan codes, 8.3 card names)
  follows what the OpenMemories, Recipe Lab and Grain Lab projects documented. No code was copied
  from them.
