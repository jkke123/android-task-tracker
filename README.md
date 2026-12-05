# android-task-tracker
App scope:
Provide an Android application interface for users to create, view, and manage reminders and tasks down to the exact time to make remembering and planning for the future easy and convenient.

Screens:
- Homepage with reminder list & Floating Action Button for adding reminders
- Add Reminder screen for creating new reminders with exact dates and times
- Favorites (Coming soon)

Task / Reminder attributes:
- Title
- Due Date (e.g., Oct 24, 2026)
- Exact Time (e.g., 05:00 PM)

Navigation Bar:
Can be used to jump between Home, Add Reminder, and Favorites.

What each part does:
- `MainActivity`: Starts the app and hosts `MainApp()`.
- `Task`: Data container for a reminder (id, title, dueDate, dueTime).
- `MainApp`: Wraps navigation, floating action button, bottom bar, and the dynamic state list of reminders.
- `AddReminderScreen`: Form screen allowing users to enter a title, due date, and exact time, and save the reminder to the live task list.
- `HomeScreen`: Displays the list of tasks and reminders with exact due dates and times.
- `@Preview` functions allow viewing screens in Android Studio without running the app.
