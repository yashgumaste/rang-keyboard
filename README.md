# Rang Keyboard

An Android keyboard that takes on the colours of the app you are typing in. The background matches the colour around the text box, and the keys pick up the app's accent colour.

- **Touch zones** sized by how often each letter is used, which then move to where you really press
- **Autocorrect** that one backspace undoes, and that knows common Hinglish and Marathi words
- **Swipe typing** across the letters, with other guesses one tap away
- **Devanagari** for Marathi and Hindi, in the InScript order, with the same frequency-sized keys
- **Voice typing** through the phone's own speech service, with a live waveform
- **Text shortcuts**, answers to sums as you type them, and a heatmap of the letters you use
- **Clipboard** for text, pictures and screenshots, with search, that picks out codes, phone numbers, links, emails and UPI IDs
- Number row, a number pad, four key shapes, one shape per app if you like, and a resizable keyboard
- A switch for every optional feature
- Plain Java with no libraries

Autocorrect, suggestions and swiping work in English letters only. The Devanagari layout types letters, and suggests words it has learned from you.

## Download

Get the APK from [Releases](https://github.com/yashgumaste/rang-keyboard/releases). It needs Android 8.0 or later.

## Colour reading

Rang can guess an app's colours from its theme and icon. To match them exactly, turn on **Rang colour reading** in Android's Accessibility settings (Android 11 or later). When the keyboard opens, it takes a picture of the screen, works out a few colours from it and discards the picture. It can't read what is in text boxes.

Version 1 did this in a second app, Rang Colour Reader. Version 2 doesn't need it, so you can uninstall it.

## Privacy

Rang has no internet permission, so nothing you type can leave the phone through it. Voice typing is the exception to know about: Rang asks for the microphone the first time you tap it, and your phone's speech service, usually Google's, turns the speech into text and may use the internet to do it. A setting asks it to work offline. What it learns is stored on the phone, never in password boxes or in private tabs that ask keyboards not to learn, and you can delete it in settings. Access to photos is only asked for if you switch on new screenshots in the clipboard.

## Build

You need a JDK, `zip`, and the Android SDK with `platforms;android-35` and `build-tools;35.0.0`.

```sh
export ANDROID_HOME=/path/to/sdk
export RANG_KEYSTORE_PASS='a password you choose'
./android/build.sh
```

The APK is written to `android/out/keyboard.apk`. If `android/rang.jks` does not exist, the script creates a new signing key there with your password. Set `RANG_KEYSTORE` to use a key stored elsewhere.

The official signing key is not in this repository. Android won't install a build signed with a different key over an official one, so uninstall the official one first.

`android/test/run.sh` checks autocorrect, swiping, sums and colour reading on a desktop, without a phone.

## Prototype

`index.html` is the browser prototype. To run the mistyping simulation, use `cd prototype-src && node sim.js`.

## Credits

The letter and word frequencies come from [wordfreq](https://github.com/rspeer/wordfreq) by Robyn Speer. See [NOTICE.md](NOTICE.md). Some icons are [Material Symbols](https://fonts.google.com/icons) by Google.
