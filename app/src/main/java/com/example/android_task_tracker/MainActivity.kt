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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
 * Data
 * ---------------------------------------------------------------------- */

data class Task(
    val id: Int,
    val title: String,
    val date: String,
    val time: String
)

private val dummyTasks = listOf(
    Task(1, "Submit project proposal", "Oct 24, 2026", "05:00 PM"),
    Task(2, "Renew car registration", "Oct 28, 2026", "10:30 AM"),
    Task(3, "Buy groceries", "Oct 22, 2026", "04:00 PM"),
    Task(4, "Schedule dentist appointment", "Nov 02, 2026", "09:00 AM"),
    Task(5, "Pay electricity bill", "Nov 05, 2026", "06:00 PM"),
    Task(6, "Finish reading chapter 7", "Nov 10, 2026", "08:00 PM")
)

/* -------------------------------------------------------------------------
 * Navigation setup
 * ---------------------------------------------------------------------- */

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object AddReminder : Screen("add_reminder")
    object Favorites : Screen("favorites")
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(Screen.Home, "Home", Icons.Default.Home),
    BottomNavItem(Screen.AddReminder, "Add Reminder", Icons.Default.Add),
    BottomNavItem(Screen.Favorites, "Favorites", Icons.Default.Favorite)
)

@Composable
fun MainApp() {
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

    val tasks = remember { mutableStateListOf<Task>().apply { addAll(dummyTasks) } }

    Scaffold(
        floatingActionButton = {
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route
            if (currentRoute == Screen.Home.route) {
                FloatingActionButton(
                    onClick = { navController.navigate(Screen.AddReminder.route) }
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
                    onDeleteTask = { task -> tasks.remove(task) },
                    onAddClick = { navController.navigate(Screen.AddReminder.route) }
                )
            }

            composable(Screen.AddReminder.route) {
                AddReminderScreen(
                    onSaveTask = { title, date, time ->
                        val newId = (tasks.maxOfOrNull { it.id } ?: 0) + 1
                        tasks.add(0, Task(newId, title, date, time))
                        showReminderNotification(
                            context,
                            "Reminder Set: $title",
                            "Due on $date at $time"
                        )
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Favorites.route) { PlaceholderScreen("Favorites") }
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
                    ?.any { it.route == item.screen.route } == true,
                onClick = {
                    navController.navigate(item.screen.route) {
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

@Composable
private fun PlaceholderScreen(name: String) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = name, style = MaterialTheme.typography.headlineSmall)
        Text(text = "Coming soon", style = MaterialTheme.typography.bodyMedium)
    }
}

/* -------------------------------------------------------------------------
 * Home screen
 * ---------------------------------------------------------------------- */

@Composable
fun HomeScreen(
    tasks: List<Task>,
    onDeleteTask: (Task) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "TASK TRACKER",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Homepage - Reminders",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )
            }
        }

        if (tasks.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No reminders yet.",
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
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(items = tasks, key = { it.id }) { task ->
                    TaskItem(
                        task = task,
                        onDelete = onDeleteTask
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskItem(
    task: Task,
    onDelete: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Due: ${task.date} at ${task.time}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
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
 * Add Reminder Screen with Back & Cancel Navigation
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
    onSaveTask: (title: String, date: String, time: String) -> Unit,
    onNavigateBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }

    // Date options
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val days = (1..31).map { String.format(Locale.getDefault(), "%02d", it) }
    val years = listOf("2026", "2027", "2028")

    var selectedMonth by remember { mutableStateOf("Oct") }
    var selectedDay by remember { mutableStateOf("25") }
    var selectedYear by remember { mutableStateOf("2026") }

    // Editable Time inputs with auto-correction / clamping
    var hourInput by remember { mutableStateOf("12") }
    var minuteInput by remember { mutableStateOf("00") }
    val amPms = listOf("AM", "PM")
    var selectedAmPm by remember { mutableStateOf("PM") }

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
                text = "Add Reminder",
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
                Text("Save Reminder")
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
            tasks = dummyTasks,
            onDeleteTask = {},
            onAddClick = {}
        )
    }
}
