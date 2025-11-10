package com.example.labscreensapp

import android.os.Bundle // Для класу Bundle
import androidx.activity.ComponentActivity // Для базового класу вашої Activity
import androidx.activity.compose.setContent // Для функції setContent
import androidx.activity.enableEdgeToEdge // Для функції enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import com.example.labscreensapp.ui.theme.LabScreensAppTheme // Для вашої теми Compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*

// Явные импорты для Material 3, чтобы избежать конфликтов
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TextField // 5. Додано для поля пошуку


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Стан теми піднято сюди
            var isDarkTheme by remember { mutableStateOf(false) } // Почнемо зі світлої теми за замовчуванням

            LabScreensAppTheme(darkTheme = isDarkTheme) {
                AppNavigation(
                    isDarkTheme = isDarkTheme,
                    onThemeToggle = { isDarkTheme = !isDarkTheme }
                )
            }
        }
    }
}

// AppBar - Додано кнопку переключення теми
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainTopAppBar(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit
) {
    Column {
        CenterAlignedTopAppBar(
            title = { Text("LabScreensApp") },
            navigationIcon = {
                IconButton(onClick = { /* Handle menu click */ }) {
                    Icon(Icons.Filled.Menu, contentDescription = "Menu")
                }
            },
            actions = {
                IconButton(onClick = onThemeToggle) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = "Toggle Theme"
                    )
                }
            }
        )
        TextField(
            value = searchText,
            onValueChange = onSearchTextChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Пошук...") }
        )
    }
}

// Data класс и список
data class Item(val id: Int, val title: String, val description: String)
val sampleItems = List(20) { i -> Item(i, "Елемент $i", "Опис для елемента $i") }

// Список с LazyColumn
@Composable
fun ItemList(modifier: Modifier = Modifier, items: List<Item>, onItemClick: (Item) -> Unit) {
    LazyColumn(modifier = modifier) {
        items(items) { item ->
            ListItem(
                headlineContent = { Text(item.title) },
                supportingContent = { Text(item.description) },
                leadingContent = {
                    Icon(
                        Icons.Filled.Image,
                        contentDescription = "Item Icon"
                    )
                },
                modifier = Modifier.clickable { onItemClick(item) }
            )
            Divider()
        }
    }
}

// Экран деталей
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailsScreen(item: Item, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(item.title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Handle share click */ }) {
                        Icon(Icons.Filled.Share, contentDescription = "Share")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier
            .padding(padding)
            .padding(16.dp)
        ) {
            Text(item.title, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            Text(item.description, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

// Навигация - Прокидуємо стан теми
@Composable
fun AppNavigation(isDarkTheme: Boolean, onThemeToggle: () -> Unit) {
    val navController = rememberNavController()
    var searchText by remember { mutableStateOf("") }

    val filteredItems = sampleItems.filter {
        it.title.contains(searchText, ignoreCase = true) ||
        it.description.contains(searchText, ignoreCase = true)
    }

    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            Scaffold(topBar = { 
                MainTopAppBar(
                    searchText = searchText, 
                    onSearchTextChange = { searchText = it },
                    isDarkTheme = isDarkTheme, // Передаємо стан
                    onThemeToggle = onThemeToggle
                )
            }) { padding ->
                ItemList(
                    modifier = Modifier.padding(padding),
                    items = filteredItems,
                    onItemClick = { item -> navController.navigate("details/${item.id}") }
                )
            }
        }
        composable("details/{itemId}") { backStackEntry ->
            val itemId = backStackEntry.arguments?.getString("itemId")?.toIntOrNull()
            val item = sampleItems.find { it.id == itemId }
            if (item != null) {
                ItemDetailsScreen(item, onBack = { navController.popBackStack() })
            }
        }
    }
}
