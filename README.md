# Rang Keyboard

An Android keyboard that takes on the colours of the app you are typing in. The background matches the colour around the text box, and the keys pick up the app's accent colour.

- **Incognito**: tap the mask and Rang learns and keeps nothing until you tap it again
- **Touch zones** sized by how often each letter is used, which then move to where you really press
- **Next word suggestions** that follow how you write, and **emojis** for the word you just typed
- **Emoji search** in English, Hinglish, Hindi and Marathi words, which forgives small typing mistakes
- **Autocorrect** that weighs each word by the words around it, fixes mix-ups such as "then" and "than", knows common Hinglish and Marathi words, and that one backspace undoes
- **Writing checks** for grammar, spelling and clearer sentences, with a check button and a count above the keys, a list of fixes to tap, and underlines in the text if you choose Rang as the spell checker. A fix for the last words also shows above the keys while you type. It all runs on the phone.
- **Rewrite buttons** that make your message concise, funny, professional or friendly. You see the new message before it replaces yours. They are online and optional. They work right away on a free limit that everyone who uses Rang shares, or on your own with a free key from [Groq](https://console.groq.com/keys).
- **Swipe typing** across the letters, with other guesses one tap away
- **Devanagari** for Marathi and Hindi, in the InScript order, with the same frequency-sized keys
- **Voice typing** through the phone's own speech service, with a live waveform
- **Text shortcuts**, answers to sums as you type them, and a heatmap of the letters you use
- **Clipboard** for text, pictures and screenshots, with search, that picks out codes, phone numbers, links, emails and UPI IDs
- **Off until you switch them on:** swipe left on backspace for a word or up for everything, with undo; select text or go one-handed from the space bar; a row of edit buttons; dimmer colours at night; blocked words; a split keyboard for wide screens; typing stats; other fonts on the keys
- Your own long press time, a number row, a number pad, four key shapes, one shape per app if you like, and a resizable keyboard
- A switch for every optional feature
- **Updates inside the app**, with a card for every change, and setup in three numbered steps
- **Animations** on the keys, the panels and Rang's own screens, which never hold up typing, with one switch to turn them off
- Its own screens in Material 3 Expressive, light or dark, with a choice of accent colours
- Plain Java, with an offline grammar checker in Rust and one small library, the [Shizuku](https://github.com/RikkaApps/Shizuku-API) client, for developer mode

Autocorrect, swiping and the writing checks work in English letters only. The Devanagari layout types letters, and suggests words, and next words, it has learned from you.

## Download

Get the APK from [Releases](https://github.com/yashgumaste/rang-keyboard/releases). It needs Android 8.0 or later.

## Updates

From 3.0 on, Rang updates itself: open Settings, Updates. The first time, Android asks you to let Rang install apps. An update has to be signed with the same key as the version you have, and Rang checks that before it offers to install it.

## Colour reading

Rang can guess an app's colours from its theme and icon. To match them exactly, turn on **Rang colour reading** in Android's Accessibility settings (Android 11 or later). When the keyboard opens, it takes a picture of the screen, works out a few colours from it and discards the picture. It can't read what is in text boxes.

On Android 13 or later you may see **Restricted setting** when you turn it on, because Rang doesn't come from a store. Close the message, open App info for Rang, tap ⋮ at the top right and choose **Allow restricted settings**. Then turn it on in Accessibility. Rang's setup shows these steps too.

Rang keeps the colours it has read, so you can turn colour reading off again and only turn it on now and then.

### Bank and payment apps

Some bank and payment apps warn you, or refuse to work, while any app has accessibility access. Rang's home screen has **Turn colour reading off** for that. Android doesn't let an app turn its own accessibility access back on, so you do that in Settings.

**Developer mode** gets around the switching by hand. Tap the version number under Settings, Updates five times, then follow the steps on the Developer page. [Shizuku](https://shizuku.rikka.app/) gives Rang the `WRITE_SECURE_SETTINGS` permission once, or you give it from a computer:

```sh
adb shell pm grant com.rang.keyboard android.permission.WRITE_SECURE_SETTINGS
```

Rang then turns colour reading on when the keyboard opens and off as soon as the colours are read, and skips bank and payment apps, the home screen and phone search. It uses the permission for nothing else, see [`Dev.java`](android/keyboard/java/com/rang/keyboard/Dev.java) and [`Reader.java`](android/keyboard/java/com/rang/keyboard/Reader.java). The permission stays after a restart, so Shizuku and Developer options can be turned off afterwards.

Version 1 did this in a second app, Rang Colour Reader. Version 2 doesn't need it, so you can uninstall it.

## Privacy

Rang uses the internet for two things: getting its own updates from this repository, and the rewrite buttons, if you set them up.

**Updates.** Once a day it asks GitHub for the latest release, and it downloads the new version when you tap Download. Android asks you before anything is installed. This sends nothing you type and nothing about you, although GitHub sees your IP address, as any website does. All of it is in [`Updater.java`](android/keyboard/java/com/rang/keyboard/Updater.java), and the daily check has a switch under Settings, Updates. Versions before 3.0 had no internet permission.

**Rewrite buttons.** When you tap Concise, Funny, Professional or Friendly, Rang sends the message in the text box to [Groq](https://groq.com), an online service that runs AI models, and shows what comes back. That tap is the only time Rang itself sends anything you type. Before the first time, it tells you so and waits for your go-ahead. There is no account or server of Rang's own: the message goes straight to Groq with a key that comes with Rang, or with your own if you add one. Your own key is kept locked with the phone's key store, never goes into a backup, and is not saved in Rang's clipboard when you copy it. Rang adds nothing about you or the app you are in, although Groq sees your IP address. Groq says it [doesn't train on what you send and doesn't keep it by default](https://console.groq.com/docs/your-data). All of it is in [`Writer.java`](android/keyboard/java/com/rang/keyboard/Writer.java). Everything else, including autocorrect, suggestions and the writing checks, works on the phone.

Voice typing works through your phone: Rang asks for the microphone the first time you tap it, and your phone's speech service, usually Google's, turns the speech into text and may use the internet to do it. A setting asks it to work offline. What it learns, including which words you write after each other, is stored on the phone, never in password boxes, in private tabs that ask keyboards not to learn or while Rang is incognito, and you can delete it in settings. Incognito also keeps what you copy out of Rang's clipboard, and doesn't note which apps you type in or their colours. It has no effect on the app you type in or on your phone's own clipboard. Access to photos is only asked for if you switch on new screenshots in the clipboard.

## Build

You need a JDK, `zip`, `unzip`, `curl`, and the Android SDK with `platforms;android-35`, `build-tools;35.0.0` and `ndk;30.0.16248370`. The grammar checker in `android/checker` also needs [Rust](https://rustup.rs) with `rustup target add aarch64-linux-android`. It is only built for 64-bit ARM phones. On others Rang still checks spelling and mix-ups. Run `android/tools/licences.py` after changing its libraries.

```sh
export ANDROID_HOME=/path/to/sdk
export RANG_KEYSTORE_PASS='a password you choose'
./android/build.sh
```

The APK is written to `android/out/keyboard.apk`. If `android/rang.jks` does not exist, the script creates a new signing key there with your password. Set `RANG_KEYSTORE` to use a key stored elsewhere.

The rewrite buttons can have a built-in key from Groq: set `RANG_GROQ_KEY` before you build. Without it, each person adds their own. The key can be read by anyone who takes the APK apart, so only use one on Groq's free plan.

The official signing key is not in this repository. Android won't install a build signed with a different key over an official one, so uninstall the official one first.

`android/test/run.sh` checks autocorrect, next words, swiping, sums, the split keyboard, writing checks, rewrites and colour reading on a desktop, without a phone.

## Release

Add the version to the top of `android/keyboard/assets/changelog.json`, one entry for each change, and raise `versionCode` and `versionName` in the manifest. The app shows these as What's new cards, and the release page is made from them too. If you use an icon that isn't in the app yet, run `android/tools/fonts.py`. Then run the Release workflow from the Actions tab. It needs three repository secrets: `KEYSTORE_BASE64` and `KEYSTORE_PASSWORD` for signing, and `GROQ_FREE_KEY` for the rewrite buttons.

## Prototype

`index.html` is the browser prototype. To run the mistyping simulation, use `cd prototype-src && node sim.js`.

## Credits

The letter and word frequencies come from [wordfreq](https://github.com/rspeer/wordfreq) by Robyn Speer, and the next words from [Tatoeba](https://tatoeba.org) sentences. See [NOTICE.md](NOTICE.md). Some icons are [Material Symbols](https://fonts.google.com/icons) by Google.
