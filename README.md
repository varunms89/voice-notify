# Voice Notify

Standalone Android app for customizable spoken welcome/goodbye messages and battery charging announcements. It is separate from the Don't Die game.

## Included

- Configure and test welcome and goodbye text-to-speech messages.
- Speak the welcome message after device boot and the goodbye message when Android broadcasts shutdown.
- Optionally speak the same welcome message each time the user unlocks the phone.
- Optionally speak the goodbye message when the phone is locked.
- Keeps a small ongoing notification while unlock greetings are enabled so the speech engine stays ready in the background.
- While plugged in, announce the battery percentage when it first starts charging and at each new 10% level.
- Include Android's estimated time to full when the device provides one, and announce full charge once.
- Enable or disable each behavior in the app.

The app uses the Android device's installed text-to-speech engine and selected system language. Android may not provide a charge-time estimate. A shutdown broadcast is best-effort: device vendors and the operating system can end app execution before speech finishes, so Android apps cannot guarantee a spoken shutdown message.

## Build and install

Open `android/` in Android Studio, allow Gradle sync, then run the `app` configuration on a connected Android device. Alternatively, with Java 17 and Android SDK platform/build-tools 35 installed:

```sh
cd android
./gradlew assembleDebug
```

Install `android/app/build/outputs/apk/debug/app-debug.apk` from Android Studio or with `adb install`. Launch the app once after installation and grant notification permission so Android can display its ongoing charging-monitor notification. Battery monitoring and boot messages require the app not to be force-stopped in Android settings.

For reliable background alerts on Vivo devices, enable Auto-start and allow Voice Notify to run in the background in the phone's app/battery settings. Also remove Voice Notify from battery optimization if the phone offers that setting. Menu names vary by Funtouch OS version. Android and device vendors can still delay or stop background work; shutdown speech is best-effort and cannot be guaranteed by Android apps.
