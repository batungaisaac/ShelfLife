# ShelfLife

ShelfLife is an Android app for keeping track of the food you have at home (fridge, freezer and cupboard) so you use it before it expires. The aim is to cut down on food waste and stop you buying things you already have.

## Milestone 1: what's built

**Tracking food**
- Add an item with its name, quantity, storage location, expiry date (date picker), and an optional price and notes
- Tap an item to edit it in the same form
- Home list of everything still in the kitchen, with expiry labels: red once an item has expired, orange when it's inside the warning window (3 days by default, set in Settings)
- Expiring Soon screen showing what expires inside the warning window

**Interaction** (added after feedback that the first version was too simple)
- Swipe right to mark an item **Used**, swipe left to mark it **Binned**. Items aren't deleted; their status and resolved date are saved.
- An Undo snackbar after every swipe
- Partial use: "Use some" lowers the amount left, and the item is marked Used when it reaches zero
- Search by name, and filter by Fridge, Freezer or Cupboard

**Shopping and stats**
- Shopping List: add items, tick them off and clear the ticked ones
- After an item is marked Used, the app offers to add it to the Shopping List
- Waste Stats: how many items were used and binned this month, a bar comparing the two and the percentage binned

**Other**
- Bottom navigation with four tabs: Home, Expiring, Shopping, Stats
- Custom app icon

## Milestone 2: what's built

- Shake the phone to jump to Expiring Soon (accelerometer, can be turned off in Settings)
- Settings screen (its own activity): shake on/off, warning window from 1 to 14 days, supermarket location
- Supermarket location: save where you shop, open it in a maps app, and see a banner on Home when you're within 300 m showing what you already have and what's on your list
- Daily expiry notification (WorkManager); tapping it opens Expiring Soon
- Photos of items with the camera app, shown as thumbnails in the list
- Share the shopping list to any app that takes text

## Milestone 3: what's built

- Waste Stats: money wasted this month, a six-month used vs binned chart, and the foods binned most often
- Export binned items as a CSV file through the share sheet
- Sort the Home list by expiry date, name, newest or price (the choice is remembered)
- Rename and delete items on the shopping list
- Auto dark theme in low light using the light sensor (switch in Settings)
- Dialogs stay open when the phone is rotated

## Tech

- Kotlin + Jetpack Compose (Material 3), MVVM with ViewModels and StateFlow
- Room (SQLite) for food and shopping list data
- DataStore for settings
- WorkManager for the daily expiry check
- Navigation Compose
- Sensors: accelerometer, ambient light, location (one fix at a time, no tracking)
- No internet permission: all data stays on the phone

## Running it

Clone the repo, open the folder in Android Studio and let Gradle sync. Needs Android 7.0 (API 24) or newer. The app adds a few sample items on first launch.

## Documentation

The design document, including the AI Use & External Code Declaration, is submitted with the project.

## Status

Milestone 3 complete.
