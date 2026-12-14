🇬🇧 English | [🇲🇽 Español](README.es.md)

# ⚡ MiCTSDood: bring Circle to Search back in one tap

**MiCTSDood** re-applies Google as your digital assistant when [MiCTS](https://github.com/parallelcc/MiCTS) stops working after a restart or an update. No root.

Built for the **vivo X200 Ultra**. It may help on other Android 10+ phones, but that is untested.

## ✨ Features

- 🔘 **One tap** with an animated button
- 🧩 **Quick Settings tile**
- 🔁 **Automatic fix after restart**
- 📅 Optional **daily fix**
- 📖 **Built-in guide** to grant the permission (phone or PC)
- 🌎 English and Spanish, following your device language
- 🪶 No background service, no internet permission

## 📦 Setup

1. Install the APK (see [Build](#-build)).
2. Grant the permission **once**:

```
adb shell pm grant com.kyaaadood.mictsdood android.permission.WRITE_SECURE_SETTINGS
```

Without a PC, run the same command without `adb shell` in LADB, or in aShell You with Shizuku.

3. On vivo, enable **Autostart** for MiCTSDood so the fix runs after a restart.

## 🔧 How it works

It sets `assistant` and `voice_interaction_service` to `none`, waits 2 seconds and sets them back to the Google app. It is the same as choosing *None* and then *Google* in **Default digital assistant app**.

> ⚠️ It always restores **Google**. A future Google or vivo update could change this behaviour.

## 🛠 Build

On Windows with Android Studio installed, run `compilar.bat`. It builds `MiCTSDood.apk` and, if a phone is connected with USB debugging, installs it and grants the permission.

## 💜 Support

Made by **KyaaaDood** with Claude AI.
[GitHub](https://github.com/kyaaadood) | [Patreon](https://www.patreon.com/cw/KyaaaDood)

MiCTSDood is not affiliated with MiCTS, Google or vivo.

## 📄 License

[MIT](LICENSE)
