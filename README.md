# Android HTML viewer

Preview HTML on Android device.

Has JavaScript support.



## Install on Windows



**Download and install Android Studio**

https://deveoper.android.com/studio/

---

**Android SDK install**

Install "SDK Tools" and "SDK Platform-tools" in Android Studio SDK Manager

Add Platform tools to Windows PATH:

`%USERPROFILE%\AppData\Local\Android\Sdk\platform-tools`

---


**Gradle install**

Download and install:

https://gradle.org/install/

Add Gradle to Windows PATH:

`C:\Gradle\gradle-7.6\bin`

---

**Debug build**

`cd C:\Users\<user>\android-html-viewer`

`gradle assembleDebug`

Install to Android device:

`adb install app/build/outputs/apk/debug/app-debug.apk`

---

**Production build**

`cd C:\Users\<user>\android-html-viewer`

`gradle assemble`

Install to Android device:

`adb install app/build/outputs/apk/debug/app-release-unsigned.apk`
