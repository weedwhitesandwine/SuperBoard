<p align="center"><img src="docs/hero.png" alt="SuperBoard on a Supernote Manta, with a Nomad showing a photo in front of it"></p>

# SuperBoard

A **dashboard and picture frame for the Supernote** Manta and Nomad. Open it and the tablet becomes a calm, e-ink wall board: the time, the weather, the week ahead, the headlines, the markets and your team's next match. Or a slideshow of your own photos.

It is an ordinary app you open and close. It doesn't run in the background, doesn't start by itself and doesn't change anything else on the tablet: close it and your Supernote is exactly as before. Uninstall it and it's gone.

Everything comes straight over the tablet's own Wi-Fi from free public sources. There's no account, no server of ours and no tracking.

*Not made by or affiliated with Ratta / Supernote.*

<p align="center"><img src="docs/thumb-today.png" width="32%" alt="Today page"> <img src="docs/thumb-briefing.png" width="32%" alt="Briefing page"> <img src="docs/thumb-pictures.png" width="32%" alt="Pictures page"></p>

**[Download the latest SuperBoard.apk](../../releases/latest)**, then follow [Install](#install) below.

## The pages

Swipe left or right to move between them. Tap anywhere for the menu: **Settings**, **Refresh** and **Close**.

- **Today**: a big clock and the date, the weather now with humidity, wind, UV, pressure, sunrise and sunset, a month calendar with public holidays marked, the next 24 hours of temperature and rain, the next seven days, how much of the year has gone, the next public holiday, and either your team's next match or a quote of the day.
- **Briefing**: a newspaper-style front page. One lead story with its summary, four more below it, then a column of one-line headlines, each marked with its source. Beside them, your markets, each with a month's price line and the day's move.
- **Pictures**: a slideshow of your own photos, each shown whole with white around it, with a small clock and the temperature in the corner if you like. Tap the right or left third of the screen for the next or previous photo.

## Settings

- **Screen**: landscape or portrait. Every page is laid out for both.
- **Language**: English, Español, Français, Deutsch, Italiano, 日本語, 简体中文, 繁體中文.
- **Weather city**: search by name. **Time zone**: the tablet's own, the weather city's, or any from the list.
- **Units and clock**: °C or °F, 24-hour or 12-hour.
- **Team or quote**: the black card on the Today page shows either **your team**'s next match and last result (football leagues in Europe, the Americas, Japan and China, plus the NFL, NBA, MLB and NHL), or a **quote of the day**: one new quote each day, in English.
- **Markets**: about 60 to choose from: stock indices across the world, government bonds, currencies, commodities and crypto.
- **Headlines**: about 50 sources, grouped by region and language. Tick any mix; their stories take turns.
- **What's on screen**: Today only, Briefing only, Today and Briefing taking turns (every 1, 5 or 15 minutes, or every hour), or Pictures only. Swiping by hand always works.
- **Update every** 1, 5, 15 or 30 minutes, 1 hour or 6 hours.
- **Each photo shows for** 30 seconds, 1, 5 or 15 minutes, or 1 hour. Or show **one photo only**, chosen from a grid.

## Install

SuperBoard is an Android app, not a Supernote plugin, so it isn't on InkHub. You put it on the tablet yourself ("sideloading") with a free tool called **adb**, over the USB cable. It takes about five minutes the first time. (Tapping the file in the Supernote's file manager won't install it.)

**1. Get adb on your computer**

- **Windows**: download [SDK Platform-Tools for Windows](https://developer.android.com/tools/releases/platform-tools) from Google and unzip it, for example to `C:\platform-tools`. Open that folder, click the address bar, type `cmd` and press Enter: a command window opens there.
- **macOS**: with [Homebrew](https://brew.sh), `brew install android-platform-tools`. Or use Google's download above for Mac, unzip it, and run the commands below from inside that folder with `./adb` instead of `adb`.
- **Linux**: `sudo apt install adb` (Debian/Ubuntu), `sudo dnf install android-tools` (Fedora) or `sudo pacman -S android-tools` (Arch).

**2. Download the app**

Get `SuperBoard.apk` from the [latest release](../../releases/latest). Put it in the same folder as adb (Windows, or Google's Mac download), or anywhere you like if adb was installed with a package manager.

**3. Let the tablet accept it**

On the Supernote: **Settings → Security & Privacy → Sideloading**, switch it on. Plug the tablet into the computer with its USB cable. If the tablet asks whether to allow USB debugging from this computer, tap **Allow**.

**4. Install**

In the command window (Terminal on macOS and Linux), in the folder with the APK, type:

```
adb devices
```

You should see one line with your tablet's serial number and the word `device`. (If it says `unauthorized`, look at the tablet and tap Allow.) Then:

```
adb install SuperBoard.apk
```

It answers **Success**. You can unplug the tablet.

**5. First start**

SuperBoard is now with your other apps on the Supernote. Open it, allow it to read your files (that's only for the photos), then tap the screen, choose **Settings** and search for your city.

**Updating** to a newer version: download the new `SuperBoard.apk` and run `adb install -r SuperBoard.apk`. Your settings are kept.

**Removing it**: uninstall it from the tablet's app list, or run `adb uninstall io.github.weedwhitesandwine.superboard`.

## Your photos

Put them in **MyStyle › Plugins › SuperBoard › Pictures** on the tablet, beside the folders of any Supernote plugins you have (the app makes the folder the first time it opens; photos from the old Document › SuperBoard folder of version 1.0.1 and earlier are moved there for you). Subfolders are fine. JPEG, PNG, WebP, GIF and BMP all work; they're shown in shades of grey, in a shuffled order.

If you sync with Supernote Cloud or a Private Cloud, the folder syncs like any other, so you can drop photos into it from your computer.

## When you leave it

To close SuperBoard, tap the board and choose **Close** in the bar along the bottom.

Leaving it any other way (Home, a gesture, another app) closes it too, so it never waits behind the Supernote's own screens and comes back by itself. It turns the screen the way you chose only while it's open; once it closes, the tablet goes back to its own rotation. Letting the screen sleep doesn't close it.

## Battery

While SuperBoard is open it keeps the screen awake, like a wall clock would. On battery that drains the tablet in time, so for a board that's always up, keep it on its charger. Updating less often (every 30 minutes or every hour) uses less power than every minute.

## Where the information comes from

| What | Source |
|---|---|
| Weather and city search | [Open-Meteo](https://open-meteo.com) |
| Public holidays | [Nager.Date](https://date.nager.at) |
| Markets | Yahoo Finance's public chart data |
| Your team | ESPN's public scores data |
| Quote of the day | [ZenQuotes](https://zenquotes.io) ("Inspirational quotes provided by ZenQuotes API"), with [FavQs](https://favqs.com) as a backup |
| Headlines | Each newspaper's or broadcaster's own RSS feed (CNN's text-only site, as CNN no longer offers feeds) |

None of these need a key or an account. The market and sports data are unofficial: if Yahoo or ESPN change them, those parts stop updating until SuperBoard is updated. Everything else keeps working, and each part keeps showing its last good copy if a fetch fails.

## Build it yourself

You need a JDK (17 or newer) and the Android SDK with build-tools 35.0.0 and platform android-35. No Gradle.

```
cd android
./build.sh
```

That makes `android/build/SuperBoard.apk`, signed with a throwaway key it creates. Set `SUPERBOARD_KEYSTORE` and `SUPERBOARD_KS_PASS` to sign with your own.

The weather icons are drawn by `android/icon-src/make_icons.py` (needs `rsvg-convert`).

## More screens

<p align="center"><img src="docs/today-nomad.png" width="49%" alt="Today page on a Nomad"> <img src="docs/settings.png" width="49%" alt="Settings"></p>
<p align="center"><img src="docs/briefing-portrait.png" width="37%" alt="Briefing page upright"></p>

## Tested on

A Supernote Manta (A5 X2) and Nomad (A6 X2), Chauvet 3.31.45. The layouts are made for their screens (2560 × 1920 and 1872 × 1404), either way up. Other Android 10+ tablets will run it, laid out for whichever of the two sizes is closer.

## Licence

MIT, see [LICENSE](LICENSE). The fonts are [Figtree](https://github.com/erikdkennedy/figtree) and [Newsreader](https://github.com/productiontype/Newsreader), both under the SIL Open Font License (copies in `android/assets/fonts`).
