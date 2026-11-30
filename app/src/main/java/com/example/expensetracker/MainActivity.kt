package com.example.expensetracker

import android.os.Bundle
import android.util.Log
import android.Manifest
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.koin.androidx.compose.koinViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.expensetracker.presentation.ApiExpensesScreen
import com.example.expensetracker.ui.theme.ExpenseTrackerTheme
import com.example.expensetracker.viewmodel.HomeUiState
import com.example.expensetracker.viewmodel.HomeViewModel
import com.example.expensetracker.presentation.SignUpScreen

import com.example.expensetracker.presentation.LoginScreen
import com.example.expensetracker.domain.repository.AuthRepository
import com.example.expensetracker.viewmodel.LoginViewModel
import org.koin.compose.koinInject

import com.example.expensetracker.presentation.FirestoreExpensesScreen

data class Expense(
    val id: Int,
    val title: String,
    val amount: Double,
    val category: String,
    val date: String,
    val note: String,
    val favorite: Boolean = false
)

private val categories = listOf(
    "All", "Food", "Transport", "Shopping", "Study", "Other"
)

private val sampleExpenses = listOf(
    Expense(1, "Lunch", 2500.0, "Food", "Today", "Lunch at a cafe"),
    Expense(2, "Bus", 200.0, "Transport", "Today", "Bus ticket"),
    Expense(3, "Groceries", 4200.0, "Food", "Yesterday", "Food for home"),
    Expense(4, "Notebook", 1200.0, "Study", "Yesterday", "Study supplies"),
    Expense(5, "T-shirt", 6500.0, "Shopping", "Oct 26", "Clothes"),
    Expense(6, "Taxi", 1800.0, "Transport", "Oct 25", "Ride home"),
    Expense(7, "Coffee", 950.0, "Food", "Oct 25", "Coffee"),
    Expense(8, "Book", 3800.0, "Study", "Oct 24", "A new book"),
    Expense(9, "Medicine", 2100.0, "Other", "Oct 23", "Pharmacy"),
    Expense(10, "Dinner", 3200.0, "Food", "Oct 22", "Dinner")
)

private enum class Screen {
    HOME, DETAILS, ADD
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d("Lifecycle", "MainActivity: onCreate")

        setContent {
            ExpenseTrackerApp()
        }
    }

        override fun onStart() {
        super.onStart()
        Log.d("Lifecycle", "MainActivity: onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d("Lifecycle", "MainActivity: onResume")
    }

    override fun onStop() {
        Log.d("Lifecycle", "MainActivity: onStop")
        super.onStop()
    }

}

@Composable
fun ExpenseTrackerApp() {
        var darkMode by remember { mutableStateOf(false) }

        val navController = rememberNavController()
        val homeViewModel: HomeViewModel = koinViewModel()

        val loginViewModel: LoginViewModel = koinViewModel()
        val authRepository: AuthRepository = koinInject()

        val startDestination = if (authRepository.currentUserId != null) {
            "home"
             } else {
             "auth"
             }

        var locationText by remember {
            mutableStateOf("")
        }

        val locationPermissionLauncher =
            rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
            ) { isGranted ->

            locationText = if (isGranted) {
                "Location permission granted!"
            } else {
                "Location permission denied."
            }
        }

        val colors = if (darkMode) {
            darkColorScheme(
                primary = androidx.compose.ui.graphics.Color(0xFF81C784),
                secondary = androidx.compose.ui.graphics.Color(0xFFA5D6A7)
            )
        } else {
            lightColorScheme(
                primary = androidx.compose.ui.graphics.Color(0xFF2E7D32),
                secondary = androidx.compose.ui.graphics.Color(0xFF66BB6A),
                background = androidx.compose.ui.graphics.Color(0xFFF7F9F7),
                surface = androidx.compose.ui.graphics.Color.White
            )
        }

        MaterialTheme(colorScheme = colors) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                NavHost(
                    navController = navController,
                    startDestination = startDestination
                ) {

                    composable("home") {
                        HomeRoute(
                            viewModel = homeViewModel,

                            onExpenseClick = { id ->
                                navController.navigate("details/$id")
                            },

                            onAddClick = {
                                navController.navigate("add")
                            },

                            darkMode = darkMode,

                            onThemeChange = { isDark ->
                                darkMode = isDark
                            },

                            onApiClick = {
                                navController.navigate("api")
                            },

                            onFirestoreClick = {
                                navController.navigate("firestore")
                            },

                            onNearMeClick = {
                                locationPermissionLauncher.launch(
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            },

                            locationText = locationText,

                            onSignOut = {
                                loginViewModel.signOut()
                                navController.navigate("auth") {
                                    popUpTo("home") {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            }

                        )

                    }

                    composable("auth") {
                        LoginScreen(
                            viewModel = loginViewModel,
                            onAuthenticated = {
                                navController.navigate("home") {
                                    popUpTo("auth") {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }



                    composable(
                        route = "details/{expenseId}",
                        arguments = listOf(
                            navArgument("expenseId") {
                                type = NavType.IntType
                            }
                        )
                    ) { backStackEntry ->

                        val expenseId =
                            backStackEntry.arguments?.getInt("expenseId") ?: 0

                        val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()

                        val selectedExpense =
                            uiState.expenses.find { it.id == expenseId }

                        if (selectedExpense != null) {
                            ExpenseDetailsScreen(
                                expense = selectedExpense,
                                onBack = {
                                    navController.popBackStack()
                                },
                                onFavorite = {
                                    homeViewModel.toggleFavorite(expenseId)
                                }
                            )
                        }
                    }

                    composable("add") {
                        AddExpenseScreen(
                            onBack = {
                                navController.popBackStack()
                            },
                            onSave = { title, amount, category, date, note ->
                                homeViewModel.addExpense(
                                    title,
                                    amount,
                                    category,
                                    date,
                                    note
                                )

                                navController.popBackStack()
                            }
                        )
                    }
                    composable("api") {
                        ApiExpensesScreen(
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable("firestore") {
                        FirestoreExpensesScreen()
                    }
                }
            }
        }
}

@Composable
fun HomeRoute(
    onExpenseClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onApiClick: () -> Unit,
    darkMode: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onNearMeClick: () -> Unit,
    locationText: String,
    viewModel: HomeViewModel,
    onSignOut: () -> Unit,
    onFirestoreClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onExpenseClick = onExpenseClick,
        onAddClick = onAddClick,
        onApiClick = onApiClick,
        darkMode = darkMode,
        onThemeChange = onThemeChange,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onCategorySelected = viewModel::onCategorySelected,
        onRetry = viewModel::retry,
        onNearMeClick = onNearMeClick,
        onSignOut = onSignOut,
        locationText = locationText,
        onFirestoreClick = onFirestoreClick
    )
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onExpenseClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    darkMode: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onRetry: () -> Unit,
    onApiClick: () -> Unit,
    onNearMeClick: () -> Unit = {},
    onSignOut: () -> Unit,
    locationText: String = "",
    onFirestoreClick: () -> Unit
) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Text("+", fontSize = 28.sp)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Expense Tracker",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Manage your money",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                TextButton(
                    onClick = { onThemeChange(!darkMode) }
                ) {
                    Text(if (darkMode) "☀ Light" else "☾ Dark")
                }

                TextButton(
                    onClick = onSignOut
                ) {
                    Text("Sign Out")
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
            {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text(
                        "Total expenses",
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "₸ ${"%,.0f".format(uiState.expenses.sumOf { it.amount })}",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${uiState.expenses.size} transactions",
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onApiClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Load Expenses from API")
            }

            Button(
                onClick = onFirestoreClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Firestore Expenses")
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = onNearMeClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Location"
                )
                Spacer(Modifier.width(8.dp))
                Text("Near me")
            }

            if (locationText.isNotEmpty()) {
                Text(
                    text = locationText,
                    modifier = Modifier.padding(top = 8.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(22.dp))

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                label = { Text("Search expenses") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(16.dp))

            Text(
                "Categories",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(10.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    FilterChip(
                        selected = uiState.selectedCategory == category,
                        onClick = { onCategorySelected(category) },
                        label = { Text(category) }
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "Recent expenses",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.error != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.error,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.error
                        )

                        Spacer(Modifier.height(12.dp))

                        Button(onClick = onRetry) {
                            Text("Retry")
                        }
                    }
                }

                uiState.filteredExpenses.isEmpty() -> {
                    Text(
                        text = "No expenses found",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 30.dp),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 90.dp)
                    ) {
                        items(uiState.filteredExpenses, key = { it.id }) { expense ->
                            ExpenseCard(
                                expense = expense,
                                onClick = { onExpenseClick(expense.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExpenseCard(
    expense: Expense,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Category,
                contentDescription = "${expense.category} category",
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${expense.category} • ${expense.date}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "₸ ${"%,.0f".format(expense.amount)}",
                    fontWeight = FontWeight.Bold
                )
                if (expense.favorite) {
                    Text("♥", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseDetailsScreen(
    expense: Expense,
    onBack: () -> Unit,
    onFavorite: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Expense Details")
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("← Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = expense.title,
                        style = MaterialTheme.typography.titleLarge,
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = "₸ ${"%,.0f".format(expense.amount)}",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            DetailRow("Category", expense.category)
            DetailRow("Date", expense.date)
            DetailRow("Description", expense.note)
            DetailRow("Expense ID", expense.id.toString())

            Spacer(Modifier.height(24.dp))

            OutlinedButton(
                onClick = onFavorite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (expense.favorite) {
                        "♥ Remove from favorites"
                    } else {
                        "♡ Add to favorites"
                    }
                )
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
    HorizontalDivider()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    onBack: () -> Unit,
    onSave: (String, Double, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Food") }
    var date by remember { mutableStateOf("Today") }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Add Expense")
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("← Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    error = false
                },
                label = { Text("Expense name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    error = false
                },
                label = { Text("Amount (₸)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                singleLine = true
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Category",
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(8.dp))

            Column {
                categories
                    .filter { it != "All" }
                    .chunked(3)
                    .forEach { rowCategories ->

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowCategories.forEach { item ->
                                FilterChip(
                                    selected = category == item,
                                    onClick = { category = item },
                                    label = { Text(item) }
                                )
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                    }
            }

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                label = { Text("Date") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            if (error) {
                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Enter a name and a valid amount greater than zero.",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {
                    val amount = amountText
                        .replace(',', '.')
                        .toDoubleOrNull()

                    if (title.isNotBlank() && amount != null && amount > 0) {
                        onSave(
                            title.trim(),
                            amount,
                            category,
                            date.ifBlank { "Today" },
                            note.trim()
                        )
                    } else {
                        error = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Save Expense")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ExpenseCardPreview() {
    MaterialTheme {
        ExpenseCard(
            expense = sampleExpenses.first(),
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    ExpenseTrackerTheme {
        HomeScreen(
        uiState = HomeUiState(
            expenses = sampleExpenses,
            filteredExpenses = sampleExpenses,
            isLoading = false
        ),
        onExpenseClick = {},
        onAddClick = {},
            onApiClick = {},
        darkMode = false,
        onThemeChange = {},
        onSearchQueryChange = {},
        onCategorySelected = {}, onSignOut = {},
        onRetry = {}, onFirestoreClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeLoadingPreview() {
    ExpenseTrackerTheme {
        HomeScreen(
            uiState = HomeUiState(
                isLoading = true
            ),
            onExpenseClick = {},
            onAddClick = {},
            onApiClick = {},
            darkMode = false,
            onThemeChange = {},
            onSearchQueryChange = {},
            onCategorySelected = {},
            onRetry = {},
            onSignOut = {},
            onFirestoreClick = {}
        )
    }
}


@Preview(showBackground = true)
@Composable
fun HomeEmptyPreview() {
    ExpenseTrackerTheme {
        HomeScreen(
            uiState = HomeUiState(
                expenses = emptyList(),
                filteredExpenses = emptyList(),
                isLoading = false
            ),
            onExpenseClick = {},
            onAddClick = {},
            onApiClick = {},
            darkMode = false,
            onThemeChange = {},
            onSearchQueryChange = {},
            onCategorySelected = {},
            onRetry = {},
            onSignOut = {},
            onFirestoreClick = {}
        )
    }
}


@Preview(showBackground = true)
@Composable
fun HomeErrorPreview() {
    ExpenseTrackerTheme {
        HomeScreen(
            uiState = HomeUiState(
                isLoading = false,
                error = "Failed to load expenses"
            ),
            onExpenseClick = {},
            onAddClick = {},
            darkMode = false,
            onThemeChange = {},
            onSearchQueryChange = {},
            onCategorySelected = {},
            onApiClick = {},
            onRetry = {},
            onSignOut = {},
            onFirestoreClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ExpenseDetailsScreenPreview() {
    ExpenseTrackerTheme {
        ExpenseDetailsScreen(
            expense = sampleExpenses.first(),
            onBack = {},
            onFavorite = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AddExpenseScreenPreview() {
    ExpenseTrackerTheme {
        AddExpenseScreen(
            onBack = {},
            onSave = { _, _, _, _, _ -> }
        )
    }
}
