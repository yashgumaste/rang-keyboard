# Rang Keyboard

An Android keyboard that takes on the colours of the app you are typing in. The background matches the colour around the text box, and the keys pick up the app's accent colour.

- Touch zones sized by how often each letter is used
- A choice of key shapes
- Resizable
- Built-in clipboard
- Written in plain Java with no libraries

Version 1 is English only and has no autocorrect or swipe typing.

## Download

Get the APKs from [Releases](https://github.com/yashgumaste/rang-keyboard/releases).

## The two apps

- **Rang Keyboard** (`android/keyboard`) is the keyboard. It needs Android 8.0 or later.
- **Rang Colour Reader** (`android/reader`) is optional and needs Android 11 or later. It is an accessibility service. When the keyboard opens, it takes one picture of the screen, works out the colours from it and discards the picture.

Neither app asks for internet permission.

## Build

You need a JDK, `zip`, and the Android SDK with `platforms;android-35` and `build-tools;35.0.0`.

```sh
export ANDROID_HOME=/path/to/sdk
export RANG_KEYSTORE_PASS='a password you choose'
./android/build.sh
```

The APKs are written to `android/out`. If `android/rang.jks` does not exist, the script creates a new signing key there with your password. Set `RANG_KEYSTORE` to use a key stored elsewhere.

The official signing key is not in this repository. Android won't install a build signed with a different key over an official one, so uninstall the official one first. Sign both apps with the same key, or they can't talk to each other.

## Prototype

`index.html` is the browser prototype. To run the mistyping simulation, use `cd prototype-src && node sim.js`.

## Credits

The letter and word frequencies come from [wordfreq](https://github.com/rspeer/wordfreq) by Robyn Speer. See [NOTICE.md](NOTICE.md).
