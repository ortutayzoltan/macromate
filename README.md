# MacroMate

An Android app for tracking daily food macros (kcal, protein, carbs, fat). All foods defined per 100g, logged by weight in grams. Local-only, no network. UI inspired by FitNotes.

## Features

- **Today Screen**: Log food intake with weight, view daily macro summary, copy entries from previous days
- **Food Dictionary**: Browse, search, add, edit, and delete food items with custom macro values
- **History Screen**: Calendar view showing days with entries and whether targets were met
- **Settings Screen**: Configure daily targets, view categories, export/import data as CSV

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Database**: Room (SQLite)
- **Architecture**: MVVM (ViewModel + Repository + Room)
- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 35
- **Build**: Gradle (Kotlin DSL)
- **Navigation**: Compose Navigation with bottom nav bar

## Project Structure

```
com.macromate.app/
├── data/
│   ├── db/
│   │   ├── MacroMateDatabase.kt
│   │   ├── dao/
│   │   │   ├── FoodItemDao.kt
│   │   │   ├── FoodLogEntryDao.kt
│   │   │   └── DailyTargetDao.kt
│   │   └── entity/
│   │       ├── FoodItemEntity.kt
│   │       ├── FoodLogEntryEntity.kt
│   │       ├── DailyTargetEntity.kt
│   │       └── FoodLogEntryWithFood.kt
│   ├── repository/
│   │   ├── FoodItemRepository.kt
│   │   ├── FoodLogRepository.kt
│   │   └── SettingsRepository.kt
│   └── seed/
│       └── DefaultFoods.kt
├── domain/
│   └── model/
│       ├── FoodItem.kt
│       ├── FoodLogEntry.kt
│       ├── DailyTarget.kt
│       └── DailySummary.kt
├── ui/
│   ├── theme/
│   │   ├── Color.kt
│   │   ├── Theme.kt
│   │   └── Type.kt
│   ├── navigation/
│   │   ├── BottomNavBar.kt
│   │   ├── NavGraph.kt
│   │   └── Screen.kt
│   ├── today/
│   │   ├── TodayScreen.kt
│   │   ├── TodayViewModel.kt
│   │   ├── FoodEntryCard.kt
│   │   ├── DailySummaryBar.kt
│   │   ├── EmptyDayView.kt
│   │   ├── AddEntrySheet.kt
│   │   └── EditEntrySheet.kt
│   ├── dictionary/
│   │   ├── DictionaryScreen.kt
│   │   ├── DictionaryViewModel.kt
│   │   ├── FoodItemCard.kt
│   │   └── FoodItemEditorSheet.kt
│   ├── history/
│   │   ├── HistoryScreen.kt
│   │   ├── HistoryViewModel.kt
│   │   └── CalendarDayCell.kt
│   └── settings/
│       ├── SettingsScreen.kt
│       └── SettingsViewModel.kt
├── export/
│   └── CsvExporter.kt
├── MacroMateApp.kt
├── MacroMateApplication.kt
└── MainActivity.kt
```

## Building

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK 35

### Build Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run unit tests
./gradlew test

# Run instrumented tests
./gradlew connectedAndroidTest
```

## Default Foods

The app comes pre-populated with 12 common foods across 4 categories:

| Category | Foods |
|----------|-------|
| Protein | Chicken Breast, Eggs, Salmon |
| Dairy | Greek Yogurt, Cottage Cheese, Milk (whole) |
| Grains | White Rice (cooked), Oats (dry), Bread (white) |
| Snacks | Protein Bar, Banana, Peanut Butter |

## Default Daily Targets

- **Calories**: 2000 kcal
- **Protein**: 150g
- **Carbs**: 250g
- **Fat**: 65g

## Key Features

### Food Logging
- Add entries by selecting food and entering weight in grams
- Macros calculated automatically based on per-100g values
- Override individual macro values if needed
- Swipe to delete entries
- Copy entries or entire days

### Food Dictionary
- All foods stored per 100g
- Custom categories
- Search by name
- Add/edit/delete foods

### History
- Calendar view with month navigation
- Color-coded indicators (green = targets met, red = targets missed)
- Tap a day to navigate to it

### Export/Import
- Export food log to CSV
- Export food dictionary to CSV
- Import food dictionary from CSV

## Theme

FitNotes-inspired design:
- Dark toolbar (#333333)
- Blue accent (#4FC3F7)
- White background
- Card-based layout

## Testing

Unit tests cover:
- Domain models (FoodItem, FoodLogEntry, DailySummary)
- Macro calculations
- Override logic

Instrumented tests cover:
- Room DAOs (FoodItemDao, FoodLogEntryDao)
- Database operations

## License

MIT License
