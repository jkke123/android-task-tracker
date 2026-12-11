package com.example.android_task_tracker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import java.util.Locale
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.runtime.DisposableEffect

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        createNotificationChannel(this)
        setContent {
            MaterialTheme {
                MainApp()
            }
        }
    }
}

/* -------------------------------------------------------------------------
 * Sign-up/Sign-in Firebase Auth
 * ---------------------------------------------------------------------- */

@Composable
fun AuthScreen(
    onAuthenticated: () -> Unit
) {
    val auth = remember {
        FirebaseAuth.getInstance()
    }

    var isSignUp by remember {
        mutableStateOf(false)
    }

    var email by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var confirmPassword by remember {
        mutableStateOf("")
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (isSignUp) "Create Account" else "Sign In",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = if (isSignUp) {
                "Create an account to continue"
            } else {
                "Sign in to continue"
            },
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        )

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                errorMessage = null
            },
            label = {
                Text("Email")
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                errorMessage = null
            },
            label = {
                Text("Password")
            },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        )

        if (isSignUp) {
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    errorMessage = null
                },
                label = {
                    Text("Confirm Password")
                },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            )
        }

        errorMessage?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 12.dp)
            )
        }

        Button(
            onClick = {
                val cleanEmail = email.trim()

                when {
                    cleanEmail.isEmpty() -> {
                        errorMessage = "Please enter your email."
                    }

                    !cleanEmail.contains("@") -> {
                        errorMessage = "Please enter a valid email."
                    }

                    password.length < 6 -> {
                        errorMessage = "Password must be at least 6 characters."
                    }

                    isSignUp && password != confirmPassword -> {
                        errorMessage = "Passwords do not match."
                    }

                    else -> {
                        isLoading = true
                        errorMessage = null

                        val authenticationTask =
                            if (isSignUp) {
                                auth.createUserWithEmailAndPassword(
                                    cleanEmail,
                                    password
                                )
                            } else {
                                auth.signInWithEmailAndPassword(
                                    cleanEmail,
                                    password
                                )
                            }

                        authenticationTask.addOnCompleteListener { task ->
                            isLoading = false

                            if (task.isSuccessful) {
                                onAuthenticated()
                            } else {
                                errorMessage =
                                    task.exception?.localizedMessage
                                        ?: "Authentication failed."
                            }
                        }
                    }
                }
            },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .padding(2.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(
                    text = if (isSignUp) "Sign Up" else "Sign In"
                )
            }
        }

        TextButton(
            onClick = {
                isSignUp = !isSignUp
                errorMessage = null
                password = ""
                confirmPassword = ""
            }
        ) {
            Text(
                text = if (isSignUp) {
                    "Already have an account? Sign in"
                } else {
                    "Need an account? Sign up"
                }
            )
        }
    }
}

/* -------------------------------------------------------------------------
 * Notification Setup & Helpers
 * ---------------------------------------------------------------------- */

private const val CHANNEL_ID = "reminder_channel"

fun createNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val name = "Reminders Channel"
        val descriptionText = "Notifications for scheduled task reminders"
        val importance = NotificationManager.IMPORTANCE_HIGH
        val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
            description = descriptionText
        }
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }
}

fun showReminderNotification(context: Context, title: String, content: String) {
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    }
    val pendingIntent = PendingIntent.getActivity(
        context, 0, intent,
        PendingIntent.FLAG_IMMUTABLE
    )

    val builder = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_popup_reminder)
        .setContentTitle(title)
        .setContentText(content)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)

    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    ) {
        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
    }
}

/* -------------------------------------------------------------------------
 * Data Model
 * ---------------------------------------------------------------------- */

data class Task(
    val id: String = "",
    val title: String = "",
    val date: String = "",
    val time: String = "",
    val isCompleted: Boolean = false,
    val isFavorite: Boolean = false
)

private val initialTasks = listOf(
    Task("preview-1", "Submit project proposal", "Oct 24, 2026", "05:00 PM", false, true),
    Task("preview-2", "Renew car registration", "Oct 28, 2026", "10:30 AM", false, false),
    Task("preview-3", "Buy groceries", "Oct 22, 2026", "04:00 PM", true, true),
    Task("preview-4", "Schedule dentist appointment", "Nov 02, 2026", "09:00 AM", false, false),
    Task("preview-5", "Pay electricity bill", "Nov 05, 2026", "06:00 PM", false, true),
    Task("preview-6", "Finish reading chapter 7", "Nov 10, 2026", "08:00 PM", false, false)
)

/* -------------------------------------------------------------------------
 * Navigation setup
 * ---------------------------------------------------------------------- */

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object AddReminder : Screen("add_reminder?taskId={taskId}") {
        fun createRoute(taskId: String? = null) =
            if (taskId != null) {
                "add_reminder?taskId=$taskId"
            } else {
                "add_reminder"
            }
    }
    object Favorites : Screen("favorites")
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(Screen.Home, "Home", Icons.Default.Home),
    BottomNavItem(Screen.AddReminder, "Add", Icons.Default.Add),
    BottomNavItem(Screen.Favorites, "Favorites", Icons.Default.Favorite)
)

@Composable
fun MainApp() {
    val auth = remember {
        FirebaseAuth.getInstance()
    }

    var isSignedIn by remember {
        mutableStateOf(auth.currentUser != null)
    }

    if (!isSignedIn) {
        AuthScreen(
            onAuthenticated = {
                isSignedIn = true
            }
        )
    } else {
        val currentUser = auth.currentUser

        if (currentUser != null) {
            TaskApp(
                userId = currentUser.uid,
                onSignedOut = {
                    auth.signOut()
                    isSignedIn = false
                }
            )
        }
    }
}
@Composable
fun TaskApp(
    userId: String,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val navController = rememberNavController()

    // Request notification permission on Android 13+ (API 33+)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val launcher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { _ -> }
        LaunchedEffect(Unit) {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val firestore = remember {
        FirebaseFirestore.getInstance()
    }

    val tasks = remember {
        mutableStateListOf<Task>()
    }

    DisposableEffect(userId) {
        val taskCollection = firestore
            .collection("users")
            .document(userId)
            .collection("tasks")

        val listenerRegistration = taskCollection
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    return@addSnapshotListener
                }

                val loadedTasks = snapshot?.documents?.mapNotNull { document ->
                    document.toObject(Task::class.java)?.copy(
                        id = document.id
                    )
                } ?: emptyList()

                tasks.clear()
                tasks.addAll(loadedTasks)
            }

        onDispose {
            listenerRegistration.remove()
        }
    }

    Scaffold(
        floatingActionButton = {
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route
            if (currentRoute == Screen.Home.route) {
                FloatingActionButton(
                    onClick = { navController.navigate(Screen.AddReminder.createRoute()) }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Reminder")
                }
            }
        },
        bottomBar = { AppBottomBar(navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    tasks = tasks,
                    onSignedOut = onSignedOut,
                    onToggleComplete = { task ->
                        firestore
                            .collection("users")
                            .document(userId)
                            .collection("tasks")
                            .document(task.id)
                            .update("isCompleted", !task.isCompleted)
                    },

                    onToggleFavorite = { task ->
                        firestore
                            .collection("users")
                            .document(userId)
                            .collection("tasks")
                            .document(task.id)
                            .update("isFavorite", !task.isFavorite)
                    },

                    onDeleteTask = { task ->
                        firestore
                            .collection("users")
                            .document(userId)
                            .collection("tasks")
                            .document(task.id)
                            .delete()
                    },
                    onEditTask = { task ->
                        navController.navigate(Screen.AddReminder.createRoute(task.id))
                    },
                    onAddClick = { navController.navigate(Screen.AddReminder.createRoute()) }
                )
            }

            composable(Screen.Favorites.route) {
                FavoritesScreen(
                    tasks = tasks,
                    onToggleComplete = { task ->
                        val index = tasks.indexOf(task)
                        if (index != -1) {
                            tasks[index] = task.copy(isCompleted = !task.isCompleted)
                        }
                    },
                    onToggleFavorite = { task ->
                        val index = tasks.indexOf(task)
                        if (index != -1) {
                            tasks[index] = task.copy(isFavorite = !task.isFavorite)
                        }
                    },
                    onDeleteTask = { task -> tasks.remove(task) },
                    onEditTask = { task ->
                        navController.navigate(Screen.AddReminder.createRoute(task.id))
                    }
                )
            }

            composable(Screen.AddReminder.route) { backStackEntry ->
                val taskIdParam = backStackEntry.arguments?.getString("taskId")
                val existingTask = tasks.find { it.id == taskIdParam }

                AddReminderScreen(
                    existingTask = existingTask,
                    onSaveTask = { title, date, time ->

                        val taskCollection = firestore
                            .collection("users")
                            .document(userId)
                            .collection("tasks")

                        if (existingTask != null) {
                            taskCollection
                                .document(existingTask.id)
                                .update(
                                    mapOf(
                                        "title" to title,
                                        "date" to date,
                                        "time" to time
                                    )
                                )

                            showReminderNotification(
                                context,
                                "Reminder Updated: $title",
                                "Scheduled for $date at $time"
                            )
                        } else {
                            val newTask = hashMapOf(
                                "title" to title,
                                "date" to date,
                                "time" to time,
                                "isCompleted" to false,
                                "isFavorite" to false
                            )

                            taskCollection
                                .add(newTask)

                            showReminderNotification(
                                context,
                                "Reminder Set: $title",
                                "Due on $date at $time"
                            )
                        }
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun AppBottomBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    NavigationBar {
        bottomNavItems.forEach { item ->
            NavigationBarItem(
                selected = currentDestination?.hierarchy
                    ?.any { it.route?.startsWith(item.screen.route.substringBefore("?")) == true } == true,
                onClick = {
                    navController.navigate(item.screen.route.substringBefore("?")) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) }
            )
        }
    }
}

/* -------------------------------------------------------------------------
 * Home Screen with Search & Filter
 * ---------------------------------------------------------------------- */

@Composable
fun HomeScreen(
    tasks: List<Task>,
    onSignedOut: () -> Unit = {},
    onToggleComplete: (Task) -> Unit,
    onToggleFavorite: (Task) -> Unit,
    onDeleteTask: (Task) -> Unit,
    onEditTask: (Task) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") } // All, Pending, Completed

    val filteredTasks = tasks.filter { task ->
        val matchesSearch = task.title.contains(searchQuery, ignoreCase = true)
        val matchesFilter = when (selectedFilter) {
            "Pending" -> !task.isCompleted
            "Completed" -> task.isCompleted
            else -> true
        }
        matchesSearch && matchesFilter
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 24.dp)
    ) {
        Text(
            text = "TASK TRACKER",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Homepage - Reminders",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )
        TextButton(
            onClick = onSignedOut
        ) {
            Text("Sign out")
        }

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search reminders") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All", "Pending", "Completed").forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter) }
                )
            }
        }

        if (filteredTasks.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No reminders found.",
                    style = MaterialTheme.typography.bodyLarge
                )
                Button(
                    onClick = onAddClick,
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text("Add Reminder")
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp, top = 8.dp)
            ) {
                items(items = filteredTasks, key = { it.id }) { task ->
                    TaskItem(
                        task = task,
                        onToggleComplete = onToggleComplete,
                        onToggleFavorite = onToggleFavorite,
                        onDelete = onDeleteTask,
                        onEdit = onEditTask
                    )
                }
            }
        }
    }
}

/* -------------------------------------------------------------------------
 * Favorites Screen
 * ---------------------------------------------------------------------- */

@Composable
fun FavoritesScreen(
    tasks: List<Task>,
    onToggleComplete: (Task) -> Unit,
    onToggleFavorite: (Task) -> Unit,
    onDeleteTask: (Task) -> Unit,
    onEditTask: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    val favoriteTasks = tasks.filter { it.isFavorite }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 24.dp)
    ) {
        Text(
            text = "FAVORITES",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Starred Reminders",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        if (favoriteTasks.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No favorite reminders yet.",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "Tap the heart icon on any reminder to add it here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(items = favoriteTasks, key = { it.id }) { task ->
                    TaskItem(
                        task = task,
                        onToggleComplete = onToggleComplete,
                        onToggleFavorite = onToggleFavorite,
                        onDelete = onDeleteTask,
                        onEdit = onEditTask
                    )
                }
            }
        }
    }
}

/* -------------------------------------------------------------------------
 * Task Item Component with Checkbox, Favorite, Edit, Delete
 * ---------------------------------------------------------------------- */

@Composable
private fun TaskItem(
    task: Task,
    onToggleComplete: (Task) -> Unit,
    onToggleFavorite: (Task) -> Unit,
    onDelete: (Task) -> Unit,
    onEdit: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onToggleComplete(task) }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
                    .clickable { onEdit(task) }
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Due: ${task.date} at ${task.time}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Favorite (Star/Heart) Button
            IconButton(onClick = { onToggleFavorite(task) }) {
                Icon(
                    imageVector = if (task.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (task.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Edit Button
            IconButton(onClick = { onEdit(task) }) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit reminder",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Delete Button
            IconButton(onClick = { onDelete(task) }) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete reminder",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

/* -------------------------------------------------------------------------
 * Add / Edit Reminder Screen with Dropdown Selectors & Typed Time
 * ---------------------------------------------------------------------- */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownSelector(
    label: String,
    selectedValue: String,
    options: List<String>,
    onValueSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedValue,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onValueSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun AddReminderScreen(
    existingTask: Task?,
    onSaveTask: (title: String, date: String, time: String) -> Unit,
    onNavigateBack: () -> Unit
) {
    var title by remember { mutableStateOf(existingTask?.title ?: "") }

    // Date options
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val days = (1..31).map { String.format(Locale.getDefault(), "%02d", it) }
    val years = listOf("2026", "2027", "2028")

    // Parse existing date if editing ("Oct 24, 2026")
    val initialDateParts = existingTask?.date?.split(" ") ?: emptyList()
    var selectedMonth by remember { mutableStateOf(initialDateParts.getOrNull(0) ?: "Oct") }
    var selectedDay by remember { mutableStateOf(initialDateParts.getOrNull(1)?.replace(",", "") ?: "25") }
    var selectedYear by remember { mutableStateOf(initialDateParts.getOrNull(2) ?: "2026") }

    // Parse existing time if editing ("05:00 PM")
    val initialTimeParts = existingTask?.time?.split(" ") ?: emptyList()
    val hmParts = initialTimeParts.getOrNull(0)?.split(":") ?: emptyList()
    var hourInput by remember { mutableStateOf(hmParts.getOrNull(0) ?: "12") }
    var minuteInput by remember { mutableStateOf(hmParts.getOrNull(1) ?: "00") }
    val amPms = listOf("AM", "PM")
    var selectedAmPm by remember { mutableStateOf(initialTimeParts.getOrNull(1) ?: "PM") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top header row with Back Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Home"
                )
            }
            Text(
                text = if (existingTask != null) "Edit Reminder" else "Add Reminder",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Reminder Title") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Text(
            text = "Due Date",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(Alignment.Start)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DropdownSelector(
                label = "Month",
                selectedValue = selectedMonth,
                options = months,
                onValueSelected = { selectedMonth = it },
                modifier = Modifier.weight(1.2f)
            )
            DropdownSelector(
                label = "Day",
                selectedValue = selectedDay,
                options = days,
                onValueSelected = { selectedDay = it },
                modifier = Modifier.weight(1f)
            )
            DropdownSelector(
                label = "Year",
                selectedValue = selectedYear,
                options = years,
                onValueSelected = { selectedYear = it },
                modifier = Modifier.weight(1.2f)
            )
        }

        Text(
            text = "Due Time (Type Hour & Minute)",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(Alignment.Start)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = hourInput,
                onValueChange = { input ->
                    hourInput = input.filter { it.isDigit() }.take(2)
                },
                label = { Text("Hour (1-12)") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            Text(
                text = ":",
                style = MaterialTheme.typography.headlineMedium
            )

            OutlinedTextField(
                value = minuteInput,
                onValueChange = { input ->
                    minuteInput = input.filter { it.isDigit() }.take(2)
                },
                label = { Text("Minute (0-59)") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            DropdownSelector(
                label = "AM/PM",
                selectedValue = selectedAmPm,
                options = amPms,
                onValueSelected = { selectedAmPm = it },
                modifier = Modifier.weight(1.1f)
            )
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Action Buttons: Cancel and Save Reminder
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(
                onClick = onNavigateBack,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancel")
            }

            Button(
                onClick = {
                    if (title.isBlank()) {
                        errorMessage = "Please enter a reminder title"
                        return@Button
                    }

                    // Sanitize and fix time if values go over the clock
                    val parsedHour = hourInput.toIntOrNull() ?: 12
                    val fixedHour = when {
                        parsedHour < 1 -> 1
                        parsedHour > 12 -> 12
                        else -> parsedHour
                    }

                    val parsedMinute = minuteInput.toIntOrNull() ?: 0
                    val fixedMinute = when {
                        parsedMinute < 0 -> 0
                        parsedMinute > 59 -> 59
                        else -> parsedMinute
                    }

                    val formattedDate = "$selectedMonth $selectedDay, $selectedYear"
                    val formattedTime = String.format(Locale.getDefault(), "%02d:%02d %s", fixedHour, fixedMinute, selectedAmPm)

                    onSaveTask(title.trim(), formattedDate, formattedTime)
                    onNavigateBack()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (existingTask != null) "Update Reminder" else "Save Reminder")
            }
        }
    }
}

/* -------------------------------------------------------------------------
 * Previews
 * ---------------------------------------------------------------------- */

@Preview(showBackground = true, name = "Full app (home + bottom nav)")
@Composable
private fun MainAppPreview() {
    MaterialTheme {
        MainApp()
    }
}

@Preview(showBackground = true, name = "Home screen content only")
@Composable
private fun HomeScreenPreview() {
    MaterialTheme {
        HomeScreen(
            tasks = initialTasks,
            onToggleComplete = {},
            onToggleFavorite = {},
            onDeleteTask = {},
            onEditTask = {},
            onAddClick = {}
        )
    }
}
