# Passcraft 🔐

A lightweight, offline Android password generator built with **Kotlin** and native Android UI — developed and compiled directly on **Termux**.

## Features

- **Cryptographically Secure:** Uses `java.security.SecureRandom` to generate strong random passwords.
- **Full Character Mix:** Combines uppercase (`A–Z`), lowercase (`a–z`), numbers (`0–9`), and symbols (`!@#$%^&*()-_=+[]{}?`).
- **Flexible Limits:**
  - Generate **1 to 100** passwords at once (values above `100` automatically cap to `100`).
  - Set password length from **4 to 128** characters (values above `128` automatically cap to `128`).
- **Screen Display & Instant Copy:** View numbered passwords directly on screen with a one-tap **Copy** button on each entry.
- **Safe Timestamped Export:** Saves directly into `/sdcard/Documents/` with an automatic date & time suffix (`<prefix>_yyyy-MM-dd_HH-mm-ss.txt`) so older exports are never overwritten.
- **Zero Bloat & Dark Terminal UI:** Pure Android Framework UI with zero external dependencies, built-in **Help** and **MIT License** dialogs, and custom PNG launcher icons.

## Tech Stack

- **Language:** Kotlin
- **Build System:** Gradle (`9.9.4`) + Android Gradle Plugin (`9.1.1`)
- **SDK:** `minSdk 24` (Android 7.0+) | `compileSdk / targetSdk 34`
- **Build Environment:** Termux (`aarch64`), OpenJDK 21, native `aapt2`

## Project Structure

```text
passcraft-android/
├── .gitignore
├── LICENSE
├── README.md
├── app/
│   ├── build.gradle.kts
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── kotlin/
│           │   └── com/
│           │       └── passgen/
│           │           └── app/
│           │               ├── MainActivity.kt
│           │               └── passgen.kt
│           └── res/
│               ├── mipmap-hdpi/
│               │   ├── ic_launcher.png
│               │   └── ic_launcher_round.png
│               ├── mipmap-mdpi/
│               │   ├── ic_launcher.png
│               │   └── ic_launcher_round.png
│               ├── mipmap-xhdpi/
│               │   ├── ic_launcher.png
│               │   └── ic_launcher_round.png
│               ├── mipmap-xxhdpi/
│               │   ├── ic_launcher.png
│               │   └── ic_launcher_round.png
│               ├── mipmap-xxxhdpi/
│               │   ├── ic_launcher.png
│               │   └── ic_launcher_round.png
│               └── values/
│                   └── strings.xml
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```

## Build from Source

### Prerequisites
- JDK 17 or 21
- Gradle 9+
- Android SDK (`platforms;android-34`, `build-tools;34.0.0`)

### Steps

1. Clone the repository:
   ```bash
   git clone https://github.com/fluxorite/passcraft-android.git
   cd passcraft-android
   ```

2. Create `local.properties` with your Android SDK path:
   ```properties
   sdk.dir=/path/to/android-sdk
   ```
   *(Termux users: `gradle.properties` already includes `android.aapt2FromMavenOverride=/data/data/com.termux/files/usr/bin/aapt2`.)*

3. Build the debug APK:
   ```bash
   gradle assembleDebug
   ```

4. Locate the generated APK at:
   ```text
   app/build/outputs/apk/debug/app-debug.apk
   ```

## Author

- **HANSRAJ**

## License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.
