package com.example.gymapp2

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gymapp2.data.Product
import com.example.gymapp2.data.Recipe
import com.example.gymapp2.data.RecipeEntity
import com.example.gymapp2.data.RecipeIngredient
import com.example.gymapp2.data.RecipeRepository
import com.example.gymapp2.notifications.NotificationHelper
import com.example.gymapp2.ui.ProductViewModel
import com.example.gymapp2.ui.theme.GymApp2Theme
import com.example.gymapp2.utils.BarcodeScannerHelper
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Tworzenie kanału powiadomień oraz planowanie zadań
        NotificationHelper.createNotificationChannel(this)
        NotificationHelper.scheduleExpirationCheck(this)

        setContent {
            GymApp2Theme {
                RequestNotificationPermission()
                MainNavigationScreen()
            }
        }
    }
}

@Composable
fun RequestNotificationPermission() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val launcher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
            onResult = {}
        )
        LaunchedEffect(Unit) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

@Composable
fun MainNavigationScreen(viewModel: ProductViewModel = viewModel()) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val products by viewModel.products.collectAsState()
    val customRecipes by viewModel.customRecipes.collectAsState()

    val urgentProductsCount = remember(products) {
        val today = LocalDate.now()
        products.count { ChronoUnit.DAYS.between(today, it.expirationDate) <= 3 }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Surface(
                tonalElevation = 2.dp,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo),
                        contentDescription = "Food Control Logo",
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Food Control",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Kontrola żywności i przepisów",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Produkty") },
                    label = { Text("Moje Produkty") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.RestaurantMenu, contentDescription = "Przepisy") },
                    label = {
                        Text(
                            if (urgentProductsCount > 0) "Przepisy ($urgentProductsCount)" else "Przepisy"
                        )
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> ProductScreen(viewModel = viewModel)
                1 -> RecipeScreen(products = products, customRecipes = customRecipes, viewModel = viewModel)
            }
        }
    }
}

@Composable
fun ProductScreen(viewModel: ProductViewModel) {
    val products by viewModel.products.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var productToEdit by remember { mutableStateOf<Product?>(null) }
    var productToDelete by remember { mutableStateOf<Product?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Dodaj produkt")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                text = "Produkty i daty ważności",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (products.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Brak produktów w bazie.\nKliknij +, aby dodać nowy.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(products, key = { it.id }) { product ->
                        ProductItemCard(
                            product = product,
                            onEdit = { productToEdit = product },
                            onDelete = { productToDelete = product }
                        )
                    }
                }
            }
        }

        // Dialog dodawania nowego produktu
        if (showAddDialog) {
            ProductFormDialog(
                title = "Dodaj produkt",
                initialName = "",
                initialExpirationDate = null,
                onDismiss = { showAddDialog = false },
                onConfirm = { name, expirationDate ->
                    viewModel.addProduct(name, expirationDate)
                    showAddDialog = false
                }
            )
        }

        // Dialog edycji istniejącego produktu
        productToEdit?.let { product ->
            ProductFormDialog(
                title = "Edytuj produkt",
                initialName = product.name,
                initialExpirationDate = product.expirationDate,
                onDismiss = { productToEdit = null },
                onConfirm = { updatedName, updatedDate ->
                    viewModel.updateProduct(
                        product.copy(name = updatedName, expirationDate = updatedDate)
                    )
                    productToEdit = null
                }
            )
        }

        // Potwierdzenie usunięcia produktu
        productToDelete?.let { product ->
            AlertDialog(
                onDismissRequest = { productToDelete = null },
                title = { Text("Usuń produkt") },
                text = { Text("Czy na pewno chcesz usunąć \"${product.name}\"?") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteProduct(product)
                            productToDelete = null
                        }
                    ) {
                        Text("Usuń")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { productToDelete = null }) {
                        Text("Anuluj")
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecipeScreen(
    products: List<Product>,
    customRecipes: List<RecipeEntity>,
    viewModel: ProductViewModel
) {
    val context = LocalContext.current
    val today = remember { LocalDate.now() }

    var showAddRecipeDialog by remember { mutableStateOf(false) }
    var recipeEntityToEdit by remember { mutableStateOf<RecipeEntity?>(null) }
    var recipeEntityToDelete by remember { mutableStateOf<RecipeEntity?>(null) }

    // Sortujemy produkty, aby produkty z najkrótszą datą były na początku
    val sortedProducts = remember(products) {
        products.sortedBy { ChronoUnit.DAYS.between(today, it.expirationDate) }
    }

    val urgentProducts = remember(sortedProducts) {
        sortedProducts.filter { ChronoUnit.DAYS.between(today, it.expirationDate) <= 3 }
    }

    val suggestedRecipes = remember(products, customRecipes) {
        RecipeRepository.getSuggestedRecipes(products, customRecipes)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // ingerencja AI: Poziomy układ przycisku dodawania własnego przepisu pod nagłówkiem
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Sugerowane Przepisy",
                    style = MaterialTheme.typography.headlineMedium
                )
                Button(
                    onClick = { showAddRecipeDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Dodaj własny przepis")
                }
            }
        }

        // Sekcja: Produkty wymagające szybkiego zużycia
        if (urgentProducts.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Produkty do szybkiego zużycia:",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Kliknij produkt, aby wyszukać dedykowane przepisy w internecie:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            urgentProducts.forEach { product ->
                                val days = ChronoUnit.DAYS.between(today, product.expirationDate)
                                val labelText = when {
                                    days < 0 -> "${product.name} (Przeterminowany!)"
                                    days == 0L -> "${product.name} (Dziś!)"
                                    else -> "${product.name} ($days dni)"
                                }
                                AssistChip(
                                    onClick = {
                                        RecipeRepository.openWebRecipe(context, "przepisy z wykorzystaniem ${product.name}")
                                    },
                                    label = { Text(labelText) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = "Szukaj w internecie"
                                        )
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Rekomendowane Dania",
                style = MaterialTheme.typography.titleLarge
            )
        }

        items(suggestedRecipes, key = { it.id }) { recipe ->
            val matchingCustomEntity = if (recipe.id < 0) {
                customRecipes.find { it.id == -recipe.id }
            } else null

            RecipeCard(
                recipe = recipe,
                customEntity = matchingCustomEntity,
                onWebSearch = { query ->
                    RecipeRepository.openWebRecipe(context, query)
                },
                onEditCustom = { entity ->
                    recipeEntityToEdit = entity
                },
                onDeleteCustom = { entity ->
                    recipeEntityToDelete = entity
                }
            )
        }
    }

    // Dialog dodawania nowego własnego przepisu
    if (showAddRecipeDialog) {
        CustomRecipeFormDialog(
            initialEntity = null,
            onDismiss = { showAddRecipeDialog = false },
            onConfirm = { newEntity ->
                viewModel.addCustomRecipe(newEntity)
                showAddRecipeDialog = false
            }
        )
    }

    // Dialog edycji własnego przepisu
    recipeEntityToEdit?.let { entity ->
        CustomRecipeFormDialog(
            initialEntity = entity,
            onDismiss = { recipeEntityToEdit = null },
            onConfirm = { updatedEntity ->
                viewModel.updateCustomRecipe(updatedEntity)
                recipeEntityToEdit = null
            }
        )
    }

    // Potwierdzenie usunięcia własnego przepisu
    recipeEntityToDelete?.let { entity ->
        AlertDialog(
            onDismissRequest = { recipeEntityToDelete = null },
            title = { Text("Usuń przepis") },
            text = { Text("Czy na pewno chcesz usunąć własny przepis \"${entity.title}\"?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCustomRecipe(entity)
                        recipeEntityToDelete = null
                    }
                ) {
                    Text("Usuń")
                }
            },
            dismissButton = {
                TextButton(onClick = { recipeEntityToDelete = null }) {
                    Text("Anuluj")
                }
            }
        )
    }
}

@Composable
fun RecipeCard(
    recipe: Recipe,
    customEntity: RecipeEntity? = null,
    onWebSearch: (String) -> Unit,
    onEditCustom: (RecipeEntity) -> Unit = {},
    onDeleteCustom: (RecipeEntity) -> Unit = {}
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // ingerencja AI: Górne wyrównanie nagłówka (Alignment.Top) zapobiegające rozciąganiu karty przy długich tytułach
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recipe.title,
                        style = MaterialTheme.typography.titleLarge
                    )
                    if (customEntity != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        SuggestionChip(
                            onClick = {},
                            label = { Text("Własny przepis", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = "Czas przygotowania",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = recipe.prepTime,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = recipe.description,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Składniki: ${recipe.ingredients.joinToString(", ")}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { expanded = !expanded }) {
                    Text(if (expanded) "Ukryj przepis" else "Pokaż przepis")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null
                    )
                }

                Row {
                    if (customEntity != null) {
                        IconButton(onClick = { onEditCustom(customEntity) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edytuj przepis")
                        }
                        IconButton(onClick = { onDeleteCustom(customEntity) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Usuń przepis")
                        }
                    } else {
                        OutlinedButton(onClick = { onWebSearch(recipe.searchQuery) }) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Szukaj w internecie")
                        }
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Text(
                        text = "Sposób przygotowania:",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    recipe.instructions.forEachIndexed { index, step ->
                        Text(
                            text = if (recipe.instructions.size == 1) step else "${index + 1}. $step",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

// Model pomocniczy dla dynamicznego formularza wierszy składników
data class RecipeIngredientInput(
    val name: String,
    val amountText: String,
    val unit: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomRecipeFormDialog(
    initialEntity: RecipeEntity?,
    onDismiss: () -> Unit,
    onConfirm: (RecipeEntity) -> Unit
) {
    var title by rememberSaveable { mutableStateOf(initialEntity?.title ?: "") }
    var prepTime by rememberSaveable { mutableStateOf(initialEntity?.prepTime ?: "15 min") }

    val initialIngredientInputs = remember(initialEntity) {
        initialEntity?.ingredients?.map {
            val amountStr = if (it.amount % 1.0 == 0.0) it.amount.toInt().toString() else it.amount.toString()
            RecipeIngredientInput(it.name, amountStr, it.unit)
        } ?: listOf(RecipeIngredientInput("", "1", "szt"))
    }

    var ingredients by remember { mutableStateOf(initialIngredientInputs) }
    var instructions by rememberSaveable { mutableStateOf(initialEntity?.instructions ?: "") }

    val maxInstructionsLength = 2000

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initialEntity == null) "Dodaj własny przepis" else "Edytuj własny przepis")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tytuł przepisu") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // ingerencja AI: Zaktualizowany opis pola czasu przygotowania dania
                OutlinedTextField(
                    value = prepTime,
                    onValueChange = { prepTime = it },
                    label = { Text("Czas przygotowania całego dania (np. 15 min)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Składniki:",
                    style = MaterialTheme.typography.titleSmall
                )

                ingredients.forEachIndexed { index, item ->
                    var unitDropdownExpanded by remember { mutableStateOf(false) }

                    // ingerencja AI: Dwuwierszowy układ karty składnika zapobiegający zawijaniu napisów "Ilość" i jednostki
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = item.name,
                                    onValueChange = { newName ->
                                        ingredients = ingredients.toMutableList().apply {
                                            this[index] = item.copy(name = newName)
                                        }
                                    },
                                    label = { Text("Nazwa składnika") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )

                                if (ingredients.size > 1) {
                                    IconButton(
                                        onClick = {
                                            ingredients = ingredients.toMutableList().apply {
                                                removeAt(index)
                                            }
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Usuń składnik",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = item.amountText,
                                    onValueChange = { newAmount ->
                                        ingredients = ingredients.toMutableList().apply {
                                            this[index] = item.copy(amountText = newAmount)
                                        }
                                    },
                                    label = { Text("Ilość") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f)
                                )

                                Box(modifier = Modifier.weight(1f)) {
                                    Column {
                                        Text(
                                            text = "Jednostka:",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        OutlinedButton(
                                            onClick = { unitDropdownExpanded = true },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(text = item.unit, maxLines = 1)
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = unitDropdownExpanded,
                                        onDismissRequest = { unitDropdownExpanded = false }
                                    ) {
                                        RecipeRepository.availableUnits.forEach { unit ->
                                            DropdownMenuItem(
                                                text = { Text(unit) },
                                                onClick = {
                                                    ingredients = ingredients.toMutableList().apply {
                                                        this[index] = item.copy(unit = unit)
                                                    }
                                                    unitDropdownExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        ingredients = ingredients + RecipeIngredientInput("", "1", "szt")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Dodaj kolejny składnik")
                }

                Column {
                    OutlinedTextField(
                        value = instructions,
                        onValueChange = {
                            if (it.length <= maxInstructionsLength) {
                                instructions = it
                            }
                        },
                        label = { Text("Sposób wykonania") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "${instructions.length}/$maxInstructionsLength znaków",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val parsedIngredients = ingredients
                            .filter { it.name.isNotBlank() }
                            .map {
                                val amount = it.amountText.replace(',', '.').toDoubleOrNull() ?: 1.0
                                RecipeIngredient(name = it.name.trim(), amount = amount, unit = it.unit)
                            }

                        val newEntity = RecipeEntity(
                            id = initialEntity?.id ?: 0,
                            title = title.trim(),
                            prepTime = prepTime.trim(),
                            instructions = instructions.trim(),
                            ingredients = parsedIngredients
                        )
                        onConfirm(newEntity)
                    }
                }
            ) {
                Text("Zapisz")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Anuluj")
            }
        }
    )
}

@Composable
fun ProductItemCard(
    product: Product,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val today = remember { LocalDate.now() }
    val daysUntil = remember(product.expirationDate) {
        ChronoUnit.DAYS.between(today, product.expirationDate)
    }

    // ingerencja AI: Dynamiczna zmiana kolorystyki karty na podstawie daty ważności (czerwony/pomarańczowy)
    val statusColor = when {
        daysUntil <= 0 -> MaterialTheme.colorScheme.errorContainer
        daysUntil <= 3 -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val statusText = when {
        daysUntil < 0 -> "Przeterminowany!"
        daysUntil == 0L -> "Straci ważność dzisiaj!"
        daysUntil <= 3 -> "Traci ważność za $daysUntil dni!"
        else -> null
    }

    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = statusColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Data ważności: ${product.expirationDate.format(dateFormatter)}",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (statusText != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (daysUntil <= 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary
                    )
                }
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edytuj")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Usuń")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormDialog(
    title: String,
    initialName: String,
    initialExpirationDate: LocalDate?,
    onDismiss: () -> Unit,
    onConfirm: (String, LocalDate) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var name by rememberSaveable { mutableStateOf(initialName) }
    var selectedDate by remember { mutableStateOf(initialExpirationDate ?: LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }

    var isScanning by remember { mutableStateOf(false) }
    var scanStatusMessage by remember { mutableStateOf<String?>(null) }

    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nazwa produktu") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    // ingerencja AI: Przycisk skanera kodów kreskowych w formularzu dodawania produktu
                    IconButton(
                        onClick = {
                            isScanning = true
                            scanStatusMessage = "Uruchamianie skanera..."
                            // ingerencja AI: Wywołanie skanowania i pobierania nazwy z Open Food Facts API
                            BarcodeScannerHelper.scanBarcode(
                                context = context,
                                onSuccess = { barcode ->
                                    scanStatusMessage = "Pobieranie nazwy produktu..."
                                    coroutineScope.launch {
                                        val fetchedName = BarcodeScannerHelper.fetchProductNameFromOpenFoodFacts(barcode)
                                        if (!fetchedName.isNullOrBlank()) {
                                            name = fetchedName
                                            scanStatusMessage = null
                                        } else {
                                            scanStatusMessage = "Nie znaleziono w bazie (kod: $barcode)"
                                        }
                                        isScanning = false
                                    }
                                },
                                onCanceled = {
                                    isScanning = false
                                    scanStatusMessage = null
                                },
                                onFailure = {
                                    isScanning = false
                                    scanStatusMessage = "Błąd skanowania"
                                }
                            )
                        }
                    ) {
                        Icon(
                            Icons.Default.QrCodeScanner,
                            contentDescription = "Skanuj kod kreskowy",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (isScanning) {
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                if (scanStatusMessage != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = scanStatusMessage!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Data ważności:",
                    style = MaterialTheme.typography.labelMedium
                )
                Spacer(modifier = Modifier.height(4.dp))

                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = selectedDate.format(dateFormatter))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(name.trim(), selectedDate)
                    }
                }
            ) {
                Text("Zapisz")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Anuluj")
            }
        }
    )

    if (showDatePicker) {
        val initialMillis = selectedDate
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneId.of("UTC"))
                                .toLocalDate()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Anuluj")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
