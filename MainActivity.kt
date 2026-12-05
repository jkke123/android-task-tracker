package com.example.myapplication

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                MainApp()
            }
        }
    }
}

/* -------------------------------------------------------------------------
 * Data
 * ---------------------------------------------------------------------- */

data class Task(
    val id: Int,
    val title: String,
    val expirationDate: String // swap for LocalDate once real task creation exists
)

// Dummy data until task creation is implemented
private val dummyTasks = listOf(
    Task(1, "Submit project proposal", "Oct 24, 2026"),
    Task(2, "Renew car registration", "Oct 28, 2026"),
    Task(3, "Buy groceries", "Oct 22, 2026"),
    Task(4, "Schedule dentist appointment", "Nov 02, 2026"),
    Task(5, "Pay electricity bill", "Nov 05, 2026"),
    Task(6, "Finish reading chapter 7", "Nov 10, 2026")
)

/* -------------------------------------------------------------------------
 * Navigation setup
 * ---------------------------------------------------------------------- */

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object AddNote : Screen("add_note")
    object Favorites : Screen("favorites")
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(Screen.Home, "Home", Icons.Default.Home),
    BottomNavItem(Screen.AddNote, "Add Note", Icons.Default.Add),
    BottomNavItem(Screen.Favorites, "Favorites", Icons.Default.Favorite)
)

/**
 * Root composable: owns the NavController, bottom bar, and NavHost.
 * Call this from your Activity's setContent { }.
 */
@Composable
fun MainApp() {
    val navController = rememberNavController()

    // Backing list for the dynamic task list. Replace with a ViewModel/Flow later.
    val tasks = remember { mutableStateListOf<Task>().apply { addAll(dummyTasks) } }

    Scaffold(
        bottomBar = { AppBottomBar(navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    tasks = tasks
                )
            }

            // TODO: replace each PlaceholderScreen with the real screen once it exists
            composable(Screen.AddNote.route) { PlaceholderScreen("Add Note") }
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
                        // Avoid building up a large back stack of tab destinations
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

/** Stand-in for screens that haven't been built yet. */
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
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 24.dp)
    ) {
        // Screen title
        Text(
            text = "TEMPORARY TITLE",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        // Header indicating this is the homepage
        Text(
            text = "Homepage",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
        )

        if (tasks.isEmpty()) {
            Text(
                text = "No tasks yet.",
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(items = tasks, key = { it.id }) { task ->
                    TaskItem(
                        task = task
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskItem(
    task: Task,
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
                    text = "Expires: ${task.expirationDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
            tasks = dummyTasks
        )
    }
}