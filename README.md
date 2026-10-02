# 🎙️ Voice Notify

An Android app that gives personalized voice notifications:

- **Power On**: Custom welcome message 
- **Power Off**: Goodbye voice message
- **While Charging**: Battery % and estimated time to full charge
- **Charge Complete**: Voice notification when battery is 100%

---

## 📋 Project Structure

```
voice-notify/
├── android/          (Native Android app)
│   ├── app/
│   │   ├── src/
│   │   │   ├── main/
│   │   │   │   ├── AndroidManifest.xml
│   │   │   │   ├── java/
│   │   │   │   │   └── com/voicenotify/
│   │   │   │   │       ├── MainActivity.kt
│   │   │   │   │       ├── receivers/
│   │   │   │   │       │   ├── BootReceiver.kt
│   │   │   │   │       │   └── BatteryReceiver.kt
│   │   │   │   │       └── services/
│   │   │   │   │           └── VoiceService.kt
│   │   │   │   └── res/
│   │   │   │       ├── values/
│   │   │   │       └── layout/
│   │   │   └── androidTest/
│   │   └── build.gradle
│   ├── settings.gradle
│   └── build.gradle
├── README.md
└── .gitignore
```

---

## 🚀 Features (Planned)

- [ ] Boot receiver for device power on
- [ ] Shutdown receiver for device power off
- [ ] Battery change listener with percentage voice announcements
- [ ] Voice message customization (user preference)
- [ ] Settings UI for welcome/goodbye messages
- [ ] Text-to-Speech (TTS) engine integration
- [ ] Do Not Disturb mode awareness

---

## 🔧 Tech Stack

- **Language**: Kotlin
- **Platform**: Android (API 24+)
- **TTS**: Android Text-to-Speech
- **Broadcast Receivers**: BOOT_COMPLETED, ACTION_POWER_DISCONNECTED, BATTERY_CHANGED

---

## 📦 Permissions Required

```xml
<uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
<uses-permission android:name="android.permission.BATTERY_STATS" />
```

---

## 🎯 Next Steps

1. Create Android project structure
2. Implement broadcast receivers
3. Add voice notification system
4. Build settings UI
5. Test on device

