# android-task-tracker
App scope:
provide an android application interface for users to create, edit, and mark tasks as important to make remembering and planning for the future easy and convenient

4 screens:
-hompage with task list
-task creation and editing
-task details
-important tasks

Task attributes:
-Title
-Description
-isReoccuring
-isImportant
-dueDate

Navigation Bar:
can be used to jump to the homepage, task creation screen, or 

What each part does:

MainActivity starts the app and shows MainApp().
Task is a simple container for one task: an id, a title, and an expiration date.
dummyTasks is a fake list of six tasks so the screen has something to show.
Screen lists the three pages the app can go to.
MainApp() is the main wrapper. It holds the task list and sets up the bottom tab bar and the area where each page appears.
AppBottomBar draws the three tabs. When you tap one, it switches pages without stacking up a pile of old screens behind it.
HomeScreen shows a title and then your list of tasks (or “No tasks yet.” if the list is empty).
TaskItem is one card in that list, showing the task name and its expiration date.
PlaceholderScreen is a “Coming soon” page for Add Note and Favorites, since they aren’t built yet.
@Preview functions let you see the screens in Android Studio without running the app.
