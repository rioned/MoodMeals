# MoodMeals – Mood-Based Recipe & Meal Planner (Android)

Kotlin / Jetpack Compose app. Pick a mood -> get recipes that suit it -> plan the week -> auto-build a grocery list.

Features: 8 moods, 24 bundled recipes, diet filter, favorites, weekly planner, grocery list
(generated from plan), mood history.

No accounts and no network needed: the recipe catalog ships in `app/src/main/assets/catalog.json`,
and your favorites, plans, groceries and history are stored on the device (`userdata.json` in
app-private storage). Uninstalling the app or clearing its data erases them.

## Build
`gradle :app:assembleDebug` -> `app/build/outputs/apk/debug/app-debug.apk`
Install with `adb install -r app/build/outputs/apk/debug/app-debug.apk`.
