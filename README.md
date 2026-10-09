# MoodMeals – Mood-Based Recipe & Meal Planner (Android + Supabase)

Kotlin / Jetpack Compose app. Pick a mood -> get recipes that suit it -> plan the week -> auto-build a grocery list.

Features: email auth, 8 moods, 24 seeded recipes, diet filter, favorites, weekly planner, grocery list
(generated from plan), mood history. All user data is protected by Row Level Security.

## Setup
1. Create a Supabase project.
2. `SUPABASE_ACCESS_TOKEN=sbp_... ./setup-backend.sh <project_ref> <anon_key>`
   (or paste `supabase/migrations/*.sql` into the SQL editor and copy `secrets.properties.example` to `secrets.properties`).
3. For quick testing, disable "Confirm email" under Authentication > Providers > Email.
4. `gradle :app:assembleDebug` -> `app/build/outputs/apk/debug/app-debug.apk`
