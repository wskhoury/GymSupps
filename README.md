# Gym & Supps

A simple Android app to track your workouts and daily supplements.

**Private personal project** – built for tracking muscle groups, exercises with weight & reps, 1RM progress, and supplement reminders.

---

## Features

### Workouts
- Monthly calendar view with indicators on days that have workouts
- Log muscle group / activity per day (Chest, Back, Legs, Shoulders, Arms, Core, Cardio, Swimming, Full Body, Rest + custom)
- Detailed exercise logging with **Weight + Reps** for every set
- Flexible sets (you can do 3×100 or 100 / 80 / 50)
- **1RM tracking** for each exercise
- Percentage slider that shows a suggested weight (never auto-fills your actual numbers)
- Day notes

### Supplements
- Add supplements with a specific time (example: Multivitamin at 08:00, Fiber at 16:00)
- Daily notification reminders
- Mark as taken for the day

### Other
- Everything stored locally on your phone (no account needed)
- Export workouts to CSV (opens in Excel)

---

## How to get the APK (using GitHub Actions)

This project is set up so GitHub can build the APK for you automatically.  
You do **not** need to install Android Studio.

### Quick overview
1. Create a free GitHub account
2. Create a **Private** repository
3. Upload the project files
4. Run the “Build APK” workflow in the Actions tab
5. Download the APK

**Full step-by-step instructions** are in the file:  
**[GITHUB_INSTRUCTIONS.md](GITHUB_INSTRUCTIONS.md)**

---

## Tech Stack

- Kotlin
- Jetpack Compose (Material 3)
- Room Database
- Local notifications

---

## License

Personal use only.
