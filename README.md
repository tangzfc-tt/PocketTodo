# PocketTodo Android

PocketTodo is a small native Android todo app. It runs directly on Android as an APK and does not require Expo Go or a web preview.

## Features

- Add, edit, complete, and delete tasks
- Filter by all, active, and completed tasks
- Local storage with Android SharedPreferences
- Light and dark themes
- Native Android UI

## Build

```powershell
.\build-apk.ps1
```

The APK will be generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
PocketTodo-debug.apk
```

## Install To Connected Android Device

Enable USB debugging on the phone, connect it by USB, then run:

```powershell
.\install-apk.ps1
```

## License

MIT
