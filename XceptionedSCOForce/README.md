# Xceptioned SCO Force (prototype)

A minimal Android 12+ prototype that requests the Bluetooth communication audio route using
`AudioManager.setCommunicationDevice()`. It is intended for diagnosis and experimentation.

## Important limitation

This app does **not** provide a universal system-wide microphone override. Android's communication
device routing is not the same as forcing every app's `AudioRecord` input. Camera, WhatsApp,
Messenger, and recorder apps may select their own input device or audio source and ignore the
communication route. The app can request the route; it cannot guarantee that unrelated apps use it.

On Android 12+, the app selects an available `TYPE_BLUETOOTH_SCO` or `TYPE_BLE_HEADSET`
communication device. If Android does not expose one, it reports that no communication device is
available. It does not silently change codecs or A2DP settings.

## Build

Open this folder in Android Studio (Giraffe or newer), allow Gradle sync, then Build > Build Bundle(s) / APK(s) > Build APK(s).

Requirements:
- Android SDK Platform 35
- JDK 17
- Android Gradle Plugin 8.7.3

The app requests Nearby devices (BLUETOOTH_CONNECT) permission. The foreground service keeps
the communication-route request alive while active. Tap STOP to release the route.

## Safety

This is prototype source code, not a verified production release. Test on a spare device if
possible. It does not record or transmit microphone audio.
