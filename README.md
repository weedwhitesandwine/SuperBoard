<p align="center"><img src="docs/hero.png" alt="SuperBoard on a Supernote Manta, with a Nomad showing a photo in front of it"></p>

# SuperBoard

## Which version do I need?

| Your Supernote | Get this one |
|---|---|
| **Manta** (A5 X2) or **Nomad** (A6 X2) | **SuperBoard**: [download](https://github.com/weedwhitesandwine/SuperBoard/releases/latest) · [about](https://github.com/weedwhitesandwine/SuperBoard) |
| **A5 X** or **A6 X** | **SuperBoardX**: [download](https://github.com/weedwhitesandwine/SuperBoardX/releases/latest) · [about](https://github.com/weedwhitesandwine/SuperBoardX) |

They're the same app. SuperBoardX is built for the older tablets, which run Android 8.1; SuperBoard needs Android 10, so on an A5 X or A6 X it won't install ("Requires newer sdk version #29").

A **dashboard and picture frame for the Supernote** Manta and Nomad. Open it and the tablet becomes a calm, e-ink wall board: the time, the weather, the week ahead, your calendars, the headlines, the markets and your team's next match. Or a slideshow of your own photos.

It is an ordinary app you open and close. While it's open it keeps the tablet awake ([see below](#sleep-power-off-and-battery)). It doesn't run in the background, doesn't start by itself and doesn't change anything else on the tablet: close it and your Supernote is exactly as before. Uninstall it and it's gone.

Everything comes straight over the tablet's own Wi-Fi, from free public sources and from any calendars you add. There's no account, no server of ours and no tracking.

*Not made by or affiliated with Ratta / Supernote.*

<p align="center"><img src="docs/thumb-today.png" width="32%" alt="Today page"> <img src="docs/thumb-briefing.png" width="32%" alt="Briefing page"> <img src="docs/thumb-pictures.png" width="32%" alt="Pictures page"></p>

**[Download the latest SuperBoard.apk](../../releases/latest)**, then follow [Install](#install) below.

## The pages

Swipe left or right to move between them. Tap anywhere for the menu: **Settings**, **Refresh** and **Close**.

- **Today**: a big clock and the date, the weather now with humidity, wind, UV, pressure, sunrise and sunset, a month calendar with public holidays marked (and your events, if you've added a calendar), the next 24 hours of temperature and rain, the next seven days, how much of the year has gone, the next public holiday, and a black card with your team's next match, a quote of the day or your next events.
- **Agenda** (once you've [added a calendar](#calendars)): what's next in a black card (when several things have a claim on it, such as an event under way, the next one and today's all-day events, they take turns a minute each; in the last 15 minutes before an event it stays on that event), today hour by hour with the events still to come outlined, the next five days with events, and the next four weeks with a dot for each event, a bar for trips of several days and a ring for public holidays. Each calendar has its own mark (solid, outline or stripes), so you can tell them apart in black and white.
- **Briefing**: a newspaper-style front page. One lead story with its summary, four more below it, then a column of one-line headlines, each marked with its source. Beside them, your markets, each with a month's price line and the day's move. If you like, tapping a headline can open the article in the tablet's browser (off unless you [switch it on](#settings)).
- **Pictures**: a slideshow of your own photos, each shown whole with white around it, with a small clock and the temperature in the corner if you like. Tap the right or left third of the screen for the next or previous photo.

## Settings

- **Screen**: landscape or portrait. Every page is laid out for both.
- **Language**: English, Español, Français, Deutsch, Italiano, 日本語, 简体中文, 繁體中文.
- **Weather city**: search by name. **Time zone**: the tablet's own, the weather city's, or any from the list.
- **Units and clock**: °C or °F, 24-hour or 12-hour.
- **Black card**: the black card on the Today page shows **your team**'s next match and last result (football leagues in Europe, the Americas, Japan and China, plus the NFL, NBA, MLB and NHL), a **quote of the day** (one new quote each day, in English), or **up next**: your next three events, once you've added a calendar.
- **Calendars**: add your Google, iCloud, Outlook.com or Proton calendar, or any iCal address ([how](#calendars)). Tap a calendar's mark to change it, or remove it.
- **Markets**: about 60 to choose from: stock indices across the world, government bonds, currencies, commodities and crypto.
- **Headlines**: 50 sources, grouped by region and language ([full list](#where-the-information-comes-from)). Tick any mix; their stories take turns. **Show articles as links** (off to begin with) makes every headline on the Briefing page open its article in the browser when you tap it. That closes SuperBoard, like leaving it any other way. It uses the tablet's default browser, whether that's the built-in one or one you've installed, such as EinkBro; with more than one, the tablet may ask which to use. Most articles open fine, but some news sites may refuse to open in the tablet's browser. Tap anywhere that isn't a headline for the menu.
- **What's on screen**: Today only, Briefing only, Agenda only (once you've added a calendar), the pages taking turns (every 1, 5 or 15 minutes, or every hour), or Pictures only. Swiping by hand always works.
- **Update every** 1, 5, 15 or 30 minutes, 1 hour or 6 hours. An update fetches only what the pages you've chosen show (Today only never fetches headlines or markets); swipe to another page and whatever it shows is fetched then, if it's older than that. Each market is fetched only while it's open, and once more for its closing price.
- **Each photo shows for** 30 seconds, 1, 5 or 15 minutes, or 1 hour. Or show **one photo only**, chosen from a grid.
- **Photos come from**: SuperBoard's own folder, or any folder you choose on the tablet or an SD card.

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

Put them in **MyStyle › Plugins › SuperBoard › Pictures** on the tablet, beside the folders of any Supernote plugins you have (the app makes the folder the first time it opens; photos from the old Document › SuperBoard folder of version 1.0.1 and earlier are moved there for you). If you sync with Supernote Cloud or a Private Cloud, the folder syncs like any other, so you can drop photos into it from your computer.

**Or use a folder you already have**, such as a memory card full of pictures: in Settings, under **Photos come from**, tap the folder, choose **Tablet** or **SD card**, step into the folder you want (it tells you how many pictures it holds) and tap **Use this folder**. SuperBoard only reads from it; it never adds, moves or deletes anything there. If the card is taken out, the Pictures page says so until it's back.

Subfolders are included (up to four levels down). JPEG, PNG, WebP, GIF and BMP all work; they're shown in shades of grey, in a shuffled order.

## Calendars

SuperBoard shows your calendars without signing in to anything. Each calendar service can give you a **private address** for a calendar: a long, unguessable web link that lets an app read it (and only read it). You give SuperBoard that address once, and it reads the calendar again at every update.

<p align="center"><img src="docs/agenda-nomad.png" width="49%" alt="Agenda page with two calendars"> <img src="docs/add-calendar.png" width="49%" alt="Adding a calendar with the QR code"></p>

**Where to find the address**

- **Google Calendar**: open [calendar.google.com](https://calendar.google.com) on a computer (the phone app doesn't show it). Settings (the gear) › under *Settings for my calendars*, click your calendar › *Integrate calendar* › copy the **Secret address in iCal format**. Don't use the *Public address* above it: that one only works if you've made the calendar public. On a work or school account, the administrator may have switched the secret address off.
- **iCloud (Apple Calendar)**: on an iPhone, open Calendar › *Calendars* › tap ⓘ beside the calendar › switch on **Public Calendar** › *Share Link* › copy it. On a Mac: Calendar › right-click the calendar › *Share Calendar…* › tick *Public Calendar* › copy the address. "Public" here means *anyone who has the link*: the calendar isn't listed or searchable anywhere.
- **Outlook.com**: [outlook.live.com](https://outlook.live.com) › Settings › *Calendar* › *Shared calendars* › under *Publish a calendar*, choose the calendar and **Can view all details** › *Publish* › copy the **ICS** link.
- **Proton Calendar** (paid plans): [calendar.proton.me](https://calendar.proton.me) › Settings › *Calendars* › your calendar › *Share with anyone* › *Create link* › **Full view** › copy the link.
- **Anything else** that gives an iCal (`.ics`) or `webcal://` link works the same way, such as a sports fixtures calendar or a school's term dates.

**Adding it**

1. In SuperBoard's Settings, under **Calendars**, tap **Add a calendar**.
2. Scan the QR code with your phone's camera (the phone must be on the same Wi-Fi as the tablet). A small page opens on the phone.
3. Paste the address, give the calendar a name if you like, pick its mark, and tap **Add**. The tablet shows how many events it found in the next six weeks.

You can also type the address on the tablet, in the box under the QR code, but they're long. The page on your phone is served by the tablet itself, on your home Wi-Fi only, at a random address that changes each time; it stops when you leave the Add screen, or after 10 minutes.

**Keep the address private.** Anyone who has it can read that calendar. SuperBoard keeps it in its own private storage on the tablet and only ever reads the calendar; it can't change it. If an address gets out, make a new one: Google has a *Reset* button beside the secret address, iCloud lets you switch Public Calendar off and on again, and Outlook.com and Proton let you remove the link and create a new one. Then remove the calendar in SuperBoard and add the new address.

SuperBoard reads up to six weeks ahead. Repeating events, moved or cancelled occurrences, all-day events, trips of several days and events in other time zones are all shown at the right time in yours. A calendar that can't be read for a while keeps showing its last good copy, and Settings says when it was last read.

## What it keeps on the tablet

Apart from the photo folder, SuperBoard creates no folders. Its settings (including your calendar addresses) and the latest weather, headlines, markets, quote, holidays and calendar events live in the app's own private storage, which you don't see in the file manager. Each is a single file that's replaced at every update, and after each update SuperBoard clears out anything no longer needed (an old team's badge, holidays of a city you've moved away from, past years), so nothing builds up over time. Uninstalling the app removes all of it.

## When you leave it

To close SuperBoard, tap the board and choose **Close** in the bar along the bottom.

Leaving it any other way (Home, a gesture, another app) closes it too, so it never waits behind the Supernote's own screens and comes back by itself. It turns the screen the way you chose only while it's open; once it closes, the tablet goes back to its own rotation. Letting the screen sleep doesn't close it.

## Sleep, power-off and battery

**While SuperBoard is open, the tablet stays awake.** Like a wall clock, it holds the screen on, so the Supernote's own auto-sleep and auto power-off timers don't run: the tablet won't go to sleep or switch itself off for as long as the board is showing, until the battery runs low.

- **Leave SuperBoard** (Close, Home, a gesture or another app) and it closes; the tablet's own sleep and power-off settings apply again straight away.
- **Press the power button** and the tablet sleeps as usual. SuperBoard stays open underneath and is there again when you wake it. This is the one way of leaving it that doesn't close it.
- **On battery, an open board drains the tablet in time.** For a board that's always up, keep the tablet on its charger. If you open it on battery, close it when you're done.
- **At 20% on battery it lets go.** The status line says "battery low, the tablet will sleep as usual", and the Supernote's own sleep and power-off timers run again, so a forgotten board never runs the battery flat. Plug the tablet in and the board holds the screen on again.
- **Updating less often** (every 30 minutes or every hour) uses less power than every minute.

## Where the information comes from

Everything is fetched by the tablet itself, straight from these public sources. None of them needs a key or an account, and nothing is sent to them beyond the request itself (your weather city's position for the weather, the markets and team you chose).

| What | Source |
|---|---|
| Weather now, the next 24 hours and the week | [Open-Meteo](https://open-meteo.com) forecast API |
| City search (for the weather and time zone) | [Open-Meteo](https://open-meteo.com) geocoding API |
| Public holidays (of the weather city's country) | [Nager.Date](https://date.nager.at) |
| Markets: indices, bonds, currencies, commodities, crypto | Yahoo Finance's public chart data (`query1/query2.finance.yahoo.com`) |
| Your team's next match, last result and badge | ESPN's public scores data (`site.api.espn.com`) |
| Quote of the day | [ZenQuotes](https://zenquotes.io) ("Inspirational quotes provided by ZenQuotes API"), with [FavQs](https://favqs.com) as a backup |
| Headlines | The newspapers' and broadcasters' own RSS feeds, listed below |
| Your calendars | The private addresses you add ([see above](#calendars)), read straight from Google, iCloud, Outlook.com, Proton or wherever they point |
| Weather icons, fonts, layout | Made or bundled in the app; nothing fetched |

**Headline sources** (50; you tick the ones you want in Settings, and their stories take turns). Each link is the exact feed SuperBoard reads. CNN no longer offers feeds, so its headlines come from its text-only site.

| Group | Sources |
|---|---|
| World | [BBC World](https://feeds.bbci.co.uk/news/world/rss.xml), [Al Jazeera](https://www.aljazeera.com/xml/rss/all.xml), [DW](https://rss.dw.com/rdf/rss-en-all), [France 24](https://www.france24.com/en/rss) |
| North America | [CNN](https://lite.cnn.com), [Fox News](https://moxie.foxnews.com/google-publisher/latest.xml), [New York Times](https://rss.nytimes.com/services/xml/rss/nyt/HomePage.xml), [Wall Street Journal](https://feeds.content.dowjones.io/public/rss/RSSWorldNews), [Washington Post](https://feeds.washingtonpost.com/rss/world), [NPR](https://feeds.npr.org/1001/rss.xml), [CBS News](https://www.cbsnews.com/latest/rss/main), [ABC News](https://abcnews.go.com/abcnews/topstories), [NBC News](https://feeds.nbcnews.com/nbcnews/public/news), [CNBC](https://search.cnbc.com/rs/search/combinedcms/view.xml?partnerId=wrss01&id=100003114), [CBC](https://www.cbc.ca/webfeed/rss/rss-topstories) |
| UK and Ireland | [BBC News](https://feeds.bbci.co.uk/news/rss.xml), [Sky News](https://feeds.skynews.com/feeds/rss/home.xml), [The Guardian](https://www.theguardian.com/world/rss), [The Independent](https://www.independent.co.uk/news/rss), [RTÉ News](https://www.rte.ie/feeds/rss/?index=/news/), [The Irish Times](https://www.irishtimes.com/arc/outboundfeeds/feed-irish-news/) |
| Europe (English) | [Euronews](https://www.euronews.com/rss), [Politico Europe](https://www.politico.eu/feed/), [Le Monde in English](https://www.lemonde.fr/en/rss/une.xml) |
| Spanish | [El País](https://feeds.elpais.com/mrss-s/pages/ep/site/elpais.com/portada), [El Mundo](https://www.elmundo.es/rss/portada.xml), [BBC Mundo](https://feeds.bbci.co.uk/mundo/rss.xml) |
| French | [Le Monde](https://www.lemonde.fr/rss/une.xml), [franceinfo](https://www.francetvinfo.fr/titres.rss), [Le Figaro](https://www.lefigaro.fr/rss/figaro_actualites.xml) |
| German | [tagesschau](https://www.tagesschau.de/xml/rss2/), [Der Spiegel](https://www.spiegel.de/schlagzeilen/index.rss), [FAZ](https://www.faz.net/rss/aktuell/) |
| Italian | [la Repubblica](https://www.repubblica.it/rss/homepage/rss2.0.xml), [ANSA](https://www.ansa.it/sito/ansait_rss.xml) |
| Chinese | [BBC 中文 (简体)](https://feeds.bbci.co.uk/zhongwen/simp/rss.xml), [BBC 中文 (繁體)](https://feeds.bbci.co.uk/zhongwen/trad/rss.xml), [纽约时报中文网](https://cn.nytimes.com/rss/), [DW 中文](https://rss.dw.com/rdf/rss-chi-all), [RFI 中文](https://www.rfi.fr/cn/rss), [香港電台 本地](https://rthk9.rthk.hk/rthk/news/rss/c_expressnews_clocal.xml), [香港電台 國際](https://rthk9.rthk.hk/rthk/news/rss/c_expressnews_cinternational.xml), [South China Morning Post](https://www.scmp.com/rss/91/feed), [Global Times](https://www.globaltimes.cn/rss/outbrain.xml) |
| Japan | [NHK ニュース](https://www.nhk.or.jp/rss/news/cat0.xml), [Yahoo!ニュース](https://news.yahoo.co.jp/rss/topics/top-picks.xml), [朝日新聞](https://www.asahi.com/rss/asahi/newsheadlines.rdf), [The Japan Times](https://www.japantimes.co.jp/feed/), [Nikkei Asia](https://asia.nikkei.com/rss/feed/nar) |
| Asia-Pacific | [ABC News (Australia)](https://www.abc.net.au/news/feed/51120/rss.xml) |

The market and sports data are unofficial: if Yahoo or ESPN change them, those parts stop updating until SuperBoard is updated. A news feed can also move or close. Everything else keeps working, and each part keeps showing its last good copy if a fetch fails.

## More screens

<p align="center"><img src="docs/today-nomad.png" width="49%" alt="Today page on a Nomad"> <img src="docs/settings.png" width="49%" alt="Settings"></p>
<p align="center"><img src="docs/briefing-portrait.png" width="37%" alt="Briefing page upright"></p>

## Tested on

A Supernote Manta (A5 X2) and Nomad (A6 X2), Chauvet 3.31.45. The layouts are made for their screens (2560 × 1920 and 1872 × 1404), either way up. Other Android 10+ tablets will run it, laid out for whichever of the two sizes is closer.

## Licence

MIT, see [LICENSE](LICENSE). The fonts are [Figtree](https://github.com/erikdkennedy/figtree) and [Newsreader](https://github.com/productiontype/Newsreader), both under the SIL Open Font License (copies in `android/assets/fonts`).
