<div align="center">

<img src="metadata/en-US/images/icon.png" alt="Centsation app icon" width="160" height="160">

# Centsation

**Watch your savings grow.**

Centsation is a free, open-source savings tracker for Android. It works offline: there is no account, no ads and no analytics, and the app has no internet permission. Android's cloud backup includes only your settings, never your savings. The only permissions it asks for are notifications, for deadline reminders, and running at startup, to restore those reminders after a restart.

![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)

</div>

## Features

* **Goals, or just a balance:** give a saving a target and follow its progress, or leave the goal empty and simply keep track.
* **Deposits and withdrawals:** record each one with a date and a note. Balances may go below zero, for example to track a credit account.
* **A history you can correct:** tap an entry to edit or delete it, and the balance follows. Sort it by date or amount.
* **Deadlines:** set an optional deadline and get a reminder at 9:00 AM on the day, even after you restart your phone.
* **Currencies:** pick one for the app, or give each saving its own. Amounts are not converted.
* **Stay organized:** search names and notes, sort by name, balance, goal or deadline, and archive the savings you have finished or paused.
* **Share notes:** send the notes of a saving to any app.
* **Backup:** export everything to a JSON file and import it again. Importing adds only what is missing, so it never creates duplicates.
* **Themes and privacy:** light, dark and battery-saver themes, three contrast levels and optional dynamic color. Block screenshots and screen recordings. Crash reports are never sent automatically.

## Screenshots

<p align="center">
  <a href="metadata/en-US/images/phoneScreenshots/screenshot-1.jpg"><img width="250" alt="Savings list" src="metadata/en-US/images/phoneScreenshots/screenshot-1.jpg"></a>
  <a href="metadata/en-US/images/phoneScreenshots/screenshot-2.jpg"><img width="250" alt="Dark theme" src="metadata/en-US/images/phoneScreenshots/screenshot-2.jpg"></a>
  <a href="metadata/en-US/images/phoneScreenshots/screenshot-3.jpg"><img width="250" alt="Adding a deposit or withdrawal" src="metadata/en-US/images/phoneScreenshots/screenshot-3.jpg"></a>
</p>

<p align="center">
  <a href="metadata/en-US/images/phoneScreenshots/screenshot-4.jpg"><img width="250" alt="Creating a new saving" src="metadata/en-US/images/phoneScreenshots/screenshot-4.jpg"></a>
  <a href="metadata/en-US/images/phoneScreenshots/screenshot-5.jpg"><img width="250" alt="Transaction history" src="metadata/en-US/images/phoneScreenshots/screenshot-5.jpg"></a>
  <a href="metadata/en-US/images/phoneScreenshots/screenshot-6.jpg"><img width="250" alt="Archived savings" src="metadata/en-US/images/phoneScreenshots/screenshot-6.jpg"></a>
</p>

## Getting started

You need Android 7.0 or later.

1. Tap the add button on the savings list.
2. Enter a name and what you have saved so far. A goal, a deadline, a currency and notes are up to you.
3. Use the plus button on a saving to deposit or withdraw, and the history button to review or correct entries.

To build the app yourself, see [docs/BUILDING.md](docs/BUILDING.md).

## Download

Download the latest `.apk` from GitHub Releases, or get it on IzzyOnDroid.

[<img height="80" alt="Get it on GitHub" src="https://raw.githubusercontent.com/Kunzisoft/Github-badge/main/get-it-on-github.png">](https://github.com/mowtiie/Centsation/releases/latest)
[<img height="80" alt="Get it on IzzyOnDroid" src="https://gitlab.com/IzzyOnDroid/repo/-/raw/master/assets/IzzyOnDroid.png">](https://apt.izzysoft.de/fdroid/index/apk/com.eipna.centsation)

## Verification

Official APKs are signed with the certificate below. Check one with [apksigner](https://developer.android.com/studio/command-line/apksigner.html#options-verify):

```sh
apksigner verify --print-certs --verbose Centsation-<version>.apk
```

```
CN=Vrixzandro Eliponga
O=OSSentials
OU=Hobbyist Developer
L=Lian
ST=Batangas
C=PH
Certificate fingerprints:
   MD5:  a8a82d68a60fe6ecf45eff4550b94d6f
   SHA1: af8be376426c6725fc3bdb287abeb268bf94b768
   SHA256: 561f3fec72e1f9878c2749d079f8b2175d02131c842955714e63365da5301baa
```

These fingerprints apply only to the official releases. Versions 1.7, 1.7.1 and 1.7.3 were signed with a different key by mistake, and versions 1.3 and below were released without signatures.

## License

This project is licensed under the GNU General Public License v3.0. See the [LICENSE](LICENSE) file for details.
