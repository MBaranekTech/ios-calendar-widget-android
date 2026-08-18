<p align="center">
  <img src="docs/icon.svg" width="120" alt="Calendar Widget icon">
</p>

# Calendar Widget

An iOS-style calendar widget for your Android home screen. Uppercase red
weekday, a large day number, and today's events from every calendar synced
on your phone — wrapped in a rounded card that can also be translucent
"liquid glass" so your wallpaper shines through.

Built with Kotlin and Jetpack Glance. No accounts, no network, no tracking:
the widget only reads the calendars already on your device.

## Why

I switched from iOS to Android and couldn't find a calendar widget like the
one I was used to — something truly minimal, without ads, subscriptions, or
permissions it doesn't need. So I built it. If you miss the iOS Calendar
widget on your Android home screen, this is for you.

## Features

- **iOS look** — faithful to the Apple Calendar widget: red weekday, big day
  number, event list with per-calendar color bars, "No Events Today" empty
  state.
- **Four themes per widget** — Dark, Light, **Dark glass**, and **Light
  glass**. The glass themes are translucent cards over your wallpaper.
  Every widget instance remembers its own theme.
- **Scrollable** — days with many events scroll inside the widget.
- **Resizable** — from a compact 2×2 up to whatever fits your grid.
- **All calendars** — everything the phone syncs (Google, Exchange,
  local, …), including recurring and all-day events, with correct
  all-day timezone handling.
- **Tap-through** — tap an event to open it in your calendar app; tap
  anywhere else to open the calendar app itself.

## Screenshots

| Dark | Light | Dark glass | Light glass |
|---|---|---|---|
| <img src="docs/screenshots/dark.png" width="200" alt="Dark theme"> | <img src="docs/screenshots/light.png" width="200" alt="Light theme"> | <img src="docs/screenshots/glass-dark.png" width="200" alt="Dark glass theme"> | <img src="docs/screenshots/glass-light.png" width="200" alt="Light glass theme"> |

## Requirements

- Android 12 (API 31) or newer.

## Build

Open the project in Android Studio and press Run, or on the command line
(any machine with an Android SDK and JDK 17+):

    ./gradlew :app:assembleDebug

APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Install

1. `adb install -r app/build/outputs/apk/debug/app-debug.apk`
   (or copy the APK to the phone and open it).
2. Open the **Calendar Widget** app once and grant calendar access.
3. Long-press the home screen → Widgets → **Calendar Widget** → place it.
   The settings screen opens: pick a theme, Save.
4. Long-press the widget → **Reconfigure** to change its theme later.

## Tests

    ./gradlew :app:testDebugUnitTest

The display logic (event windowing, all-day UTC handling, time formatting,
theme resolution/migration) is pure Kotlin covered by JVM unit tests.

## How it works

```
data/     EventItem, EventLogic (pure, unit-tested), CalendarRepository
          → reads CalendarContract.Instances for today's events
widget/   CalendarWidget (Jetpack Glance), ThemeMode + WidgetTheme
          → renders the card; per-widget theme via Glance state
config/   WidgetConfigActivity
          → permission flow + theme picker (also the launcher activity)
refresh/  RefreshWorker + RefreshScheduler + SystemEventsReceiver
          → 15-minute WorkManager refresh, a one-shot right after
            midnight, and broadcast-based refresh where Android allows
```

## Notes

- Calendar changes appear on the widget within about 15 minutes (the
  periodic refresh). Time, timezone, and theme changes apply immediately.
  The date flips right after midnight.
- Android offers widgets no real wallpaper-blur API, so the glass themes
  use translucency rather than true blur.

## License

[MIT](LICENSE) — free to use, modify, and redistribute.
