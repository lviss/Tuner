<div align="center">

<img src="fastlane/metadata/android/en-US/images/icon.png" alt="Icon" height="100"/>

# Tuner

### A simple and precise tuner for Android

The app listens through your microphone and shows in real time how close each note is,
with a clean interface and no distractions.

[<img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png"
alt="Get it on F-Droid"
height="80">](https://f-droid.org/packages/com.bobek.tuner/)
[<img src="https://play.google.com/intl/en_us/badges/images/generic/en-play-badge.png"
alt="Get it on Google Play"
height="80">](https://play.google.com/store/apps/details?id=com.bobek.tuner)
[<img src="https://i.ibb.co/q0mdc4Z/get-it-on-github.png"
alt="Get it on GitHub"
height="80">](https://github.com/Kr0oked/Tuner/releases/latest)

</div>

> This repository is a fork of the original [Tuner](https://github.com/Kr0oked/Tuner). This fork adds a standalone
> Wear OS build. Changes cannot be submitted as pull requests upstream because that repository restricts pull
> requests, returning: "An owner of this repository has limited the ability to open a pull request to users that
>
>> are collaborators on this repository."

## Features

* Chromatic tuner with automatic note detection
* Precise pitch detection down to the cent
* Adjustable reference pitch (410–480 Hz)
* Optional solfège notation (Do, Ré, Mi…)
* Light and dark theme
* No advertisements
* No trackers
* No unnecessary permissions
* Standalone Wear OS app, no paired phone required

## Screenshots

<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" alt="Screenshot Night" height="500"/>
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" alt="Screenshot Day" height="500"/>

## Wear OS

The `:wear` module is a standalone Wear OS app: it runs the tuner entirely on the watch, with no
paired phone or companion app required.

### Reproducible build environment

A `flake.nix` is provided for a reproducible build environment (JDK 11 and 21, the Android SDK
platform and build tools this project compiles against, and Gradle), via [Nix](https://nixos.org/):

```bash
nix develop
./gradlew assembleDebug
```

This builds debug APKs for both the phone app (`app/build/outputs/apk/debug/app-debug.apk`) and
the Wear OS app (`wear/build/outputs/apk/debug/wear-debug.apk`).

### Installing on a physical Pixel Watch

Debugging over Bluetooth isn't supported on Wear OS 3 and later, so install over Wi-Fi:

1. On the watch, go to **Settings > System > About > Versions** and tap **Build number** seven
   times to enable Developer options.
2. Go to **Settings > Developer options** and turn on **ADB debugging**, then turn on
   **Wireless debugging**. When prompted, allow it for your network.
3. Make sure your computer and the watch are on the same Wi-Fi network.
4. Still under **Wireless debugging**, tap **Pair new device**. The watch shows a pairing code, an
   IP address, and a port. On your computer, run:

   ```bash
   adb pair <ip-address>:<pairing-port>
   ```

   and enter the pairing code when prompted. You only need to pair once.

5. Back on the **Wireless debugging** screen (not the pairing dialog), note the IP address and
   port shown there for the *connection* — it's a different port from pairing. Connect to it:

   ```bash
   adb connect <ip-address>:<connection-port>
   ```
6. Install the Wear OS APK:

   ```bash
   adb -s <ip-address>:<connection-port> install -r wear/build/outputs/apk/debug/wear-debug.apk
   ```

Turn off **Wireless debugging** on the watch afterwards to save battery.

## Contributing

This is a hobby project maintained solo in my free time.
I don't accept pull requests or merge requests.
I'd rather spend the limited time I have working on the app itself than reviewing and integrating outside code changes.

If you find a bug or have an idea, feel free to [open an issue](https://github.com/Kr0oked/Tuner/issues).
I read all of them and appreciate the feedback, but I can't promise that any given issue will be worked on.

Translations are handled by me with AI assistance and maintained directly in the repository.

## License

This project is licensed under the GNU GPL v3.
See the [LICENSE](LICENSE) file for the full license text.
