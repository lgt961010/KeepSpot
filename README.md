# KeepSpot

KeepSpot is a native Android home-inventory app that answers one small but
frustrating question: **where did I put that?** Record an item, its room, and its
exact storage spot so it can be found again in seconds.

## Features

- Search by item name, room, exact spot, note, or category
- Filter the inventory by room
- Save frequently used items as favorites
- Add, edit, inspect, and delete item records
- Mark an item as found and track recent finds
- View inventory totals and room-by-room distribution
- Persist everything locally with Room, including migration from the original
  SharedPreferences format
- Use a clean Material 3 interface with light and dark theme support
- Work completely offline with no account or network permission

The app opens with a small starter inventory so its flow and design can be
explored immediately. All starter records can be edited or removed.

## Run in Android Studio

1. Open Android Studio.
2. Select **Open** and choose the `KeepSpot` folder.
3. Wait for Gradle Sync to finish.
4. Select an Android emulator or a connected Android phone.
5. Press **Run app** or `Shift + F10`.

Minimum supported Android version: Android 8.0 (API 26).

## Test and build

From the Android Studio terminal:

```powershell
.\gradlew.bat test
.\gradlew.bat assembleDebug
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Architecture

```text
app/src/main/java/com/osswt/keepspot/
|-- data/       Room database, repository, and legacy-data migration
|-- model/      Inventory data and pure filtering/statistics logic
|-- ui/         Jetpack Compose screens and lifecycle-aware ViewModel
|-- ui/theme/   Material 3 color and typography system
|-- KeepSpotApplication.kt
`-- MainActivity.kt
```

## Tech stack

- Kotlin
- Jetpack Compose
- Material 3
- Room + Kotlin Flow
- Android ViewModel
- JUnit and Compose UI testing

## Privacy

KeepSpot requests no internet permission. Item names, locations, notes, and
activity remain on the device.

## License

Released under the [MIT License](LICENSE).
