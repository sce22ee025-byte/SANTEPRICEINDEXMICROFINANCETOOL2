package com.example.santepriceindexmicrofinancetool2

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.santepriceindexmicrofinancetool2.ui.theme.SANTEPRICEINDEXMICROFINANCETOOL2Theme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// --- Data Models & Enums ---

enum class Trend { UP, DOWN, STABLE }
enum class Language { ENGLISH, KANNADA }

data class MarketItem(
    val id: Int,
    val name: String,
    val nameKn: String,
    val mandiPrice: Double,
    val retailPrice: Double,
    val trend: Trend,
    val lastUpdated: String = "Today, 8:00 AM"
)

sealed class Screen {
    object Splash : Screen()
    object Login : Screen()
    object Dashboard : Screen()
    object PriceWatch : Screen()
    object ProfitCalc : Screen()
    object PriceBoard : Screen()
    object Trends : Screen()
    object Settings : Screen()
}

// --- ViewModel ---

class MarketViewModel : ViewModel() {
    private val _items = MutableStateFlow<List<MarketItem>>(emptyList())
    val items: StateFlow<List<MarketItem>> = _items.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        fetchPrices()
    }

    private fun fetchPrices() {
        _isLoading.value = true
        val mockData = listOf(
            MarketItem(1, "Onion", "ಈರುಳ್ಳಿ (Irulli)", 32.0, 45.0, Trend.UP),
            MarketItem(2, "Tomato", "ಟೊಮೆಟೊ (Tomato)", 18.5, 25.0, Trend.DOWN),
            MarketItem(3, "Potato", "ಆಲೂಗಡ್ಡೆ (Alugadde)", 24.0, 35.0, Trend.STABLE),
            MarketItem(4, "Green Chilli", "ಹಸಿ ಮೆಣಸಿನಕಾಯಿ", 55.0, 75.0, Trend.UP),
            MarketItem(5, "Garlic", "ಬೆಳ್ಳುಳ್ಳಿ (Bellulli)", 140.0, 180.0, Trend.STABLE),
            MarketItem(6, "Ginger", "ಶುಂಠಿ (Shunthi)", 90.0, 120.0, Trend.DOWN)
        )
        _items.value = mockData
        _isLoading.value = false
    }

    fun updateRetailPrice(id: Int, newPrice: Double) {
        _items.value = _items.value.map {
            if (it.id == id) it.copy(retailPrice = newPrice) else it
        }
    }
}

// --- MainActivity ---

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var isDarkMode by remember { mutableStateOf(false) }
            var currentLanguage by remember { mutableStateOf(Language.ENGLISH) }
            
            SANTEPRICEINDEXMICROFINANCETOOL2Theme(darkTheme = isDarkMode) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    SanteApp(
                        isDarkMode = isDarkMode,
                        onThemeChange = { isDarkMode = it },
                        language = currentLanguage,
                        onLanguageChange = { currentLanguage = it }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SanteApp(
    isDarkMode: Boolean,
    onThemeChange: (Boolean) -> Unit,
    language: Language,
    onLanguageChange: (Language) -> Unit
) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Splash) }
    val viewModel: MarketViewModel = viewModel()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (currentScreen != Screen.Splash && currentScreen != Screen.Login && currentScreen != Screen.Dashboard && currentScreen != Screen.PriceBoard) {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            when (currentScreen) {
                                Screen.PriceWatch -> if (language == Language.ENGLISH) "Price Watch" else "ಬೆಲೆ ವೀಕ್ಷಣೆ"
                                Screen.ProfitCalc -> if (language == Language.ENGLISH) "Profit Calc" else "ಲಾಭ ಕ್ಯಾಲ್ಕುಲೇಟರ್"
                                Screen.Trends -> if (language == Language.ENGLISH) "Trends" else "ಪ್ರವೃತ್ತಿಗಳು"
                                Screen.Settings -> if (language == Language.ENGLISH) "Settings" else "ಸೆಟ್ಟಿಂಗ್ಸ್"
                                else -> "Sante Price Index"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { currentScreen = Screen.Dashboard }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }
    ) { innerPadding ->
        val padding = if (currentScreen == Screen.PriceBoard || currentScreen == Screen.Splash || currentScreen == Screen.Login) PaddingValues(0.dp) else innerPadding
        Box(modifier = Modifier.padding(padding)) {
            when (val screen = currentScreen) {
                Screen.Splash -> SplashScreen { currentScreen = Screen.Login }
                Screen.Login -> LoginScreen { currentScreen = Screen.Dashboard }
                Screen.Dashboard -> DashboardScreen(
                    language = language,
                    onNavigate = { currentScreen = it }
                )
                Screen.PriceWatch -> PriceWatchScreen(viewModel, language)
                Screen.ProfitCalc -> ProfitCalcScreen(viewModel, language)
                Screen.PriceBoard -> PriceBoardScreen(viewModel, language) { currentScreen = Screen.Dashboard }
                Screen.Trends -> TrendsScreen(viewModel, language)
                Screen.Settings -> SettingsScreen(
                    isDarkMode = isDarkMode,
                    onThemeChange = onThemeChange,
                    language = language,
                    onLanguageChange = onLanguageChange,
                    onLogout = { currentScreen = Screen.Login }
                )
            }
        }
    }
}

// --- Screens ---

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2000)
        onTimeout()
    }
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            SanteLogo(modifier = Modifier.size(180.dp))
            Spacer(modifier = Modifier.height(24.dp))
            SanteBrandText()
        }
    }
}

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(25.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SanteLogo(modifier = Modifier.size(100.dp))
        Spacer(Modifier.height(20.dp))

        Text(
            text = "Login",
            fontSize = 30.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(30.dp))

        TextField(
            value = email,
            onValueChange = { email = it },
            placeholder = { Text("Email", color = Color(0xFFAAAAAA)) },
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.White,
                unfocusedIndicatorColor = Color.White,
                cursorColor = Color.White
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(Modifier.height(15.dp))

        TextField(
            value = password,
            onValueChange = { password = it },
            placeholder = { Text("Password", color = Color(0xFFAAAAAA)) },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
            colors = TextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.White,
                unfocusedIndicatorColor = Color.White,
                cursorColor = Color.White
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        Spacer(Modifier.height(30.dp))

        Button(
            onClick = {
                if (email.isNotEmpty() && password.isNotEmpty()) {
                    onLoginSuccess()
                } else {
                    Toast.makeText(context, "Please enter email and password", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Login", fontSize = 18.sp)
        }
    }
}

@Composable
fun DashboardScreen(language: Language, onNavigate: (Screen) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SanteLogo(modifier = Modifier.size(50.dp))
            IconButton(onClick = { onNavigate(Screen.Settings) }) {
                Icon(Icons.Default.Settings, contentDescription = "Settings")
            }
        }
        
        Spacer(Modifier.height(20.dp))
        SanteBrandText()
        Spacer(Modifier.height(40.dp))

        val menu = if (language == Language.ENGLISH) listOf(
            Triple("Price Watch", Icons.Default.List, Screen.PriceWatch),
            Triple("Profit Calculator", Icons.Default.Calculate, Screen.ProfitCalc),
            Triple("Price Board", Icons.Default.Dashboard, Screen.PriceBoard),
            Triple("Market Trends", Icons.Default.TrendingUp, Screen.Trends)
        ) else listOf(
            Triple("ಬೆಲೆ ವೀಕ್ಷಣೆ", Icons.Default.List, Screen.PriceWatch),
            Triple("ಲಾಭ ಕ್ಯಾಲ್ಕುಲೇಟರ್", Icons.Default.Calculate, Screen.ProfitCalc),
            Triple("ಬೆಲೆ ಪಟ್ಟಿ", Icons.Default.Dashboard, Screen.PriceBoard),
            Triple("ಮಾರುಕಟ್ಟೆ ಪ್ರವೃತ್ತಿಗಳು", Icons.Default.TrendingUp, Screen.Trends)
        )

        LazyColumn {
            items(menu) { (title, icon, screen) ->
                DashboardButton(title, icon) { onNavigate(screen) }
            }
        }
    }
}

@Composable
fun DashboardButton(text: String, icon: ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).height(80.dp).clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(20.dp))
            Text(text, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}

@Composable
fun SettingsScreen(
    isDarkMode: Boolean,
    onThemeChange: (Boolean) -> Unit,
    language: Language,
    onLanguageChange: (Language) -> Unit,
    onLogout: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("App Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))

        // Dark Mode Toggle
        ListItem(
            headlineContent = { Text("Dark Mode") },
            trailingContent = {
                Switch(checked = isDarkMode, onCheckedChange = onThemeChange)
            },
            leadingContent = { Icon(Icons.Default.DarkMode, null) }
        )
        HorizontalDivider()

        // Language Selection
        ListItem(
            headlineContent = { Text("Language / ಭಾಷೆ") },
            supportingContent = { Text(if (language == Language.ENGLISH) "English" else "ಕನ್ನಡ") },
            leadingContent = { Icon(Icons.Default.Language, null) },
            trailingContent = {
                Row {
                    TextButton(onClick = { onLanguageChange(Language.ENGLISH) }) { Text("EN") }
                    TextButton(onClick = { onLanguageChange(Language.KANNADA) }) { Text("ಕನ") }
                }
            }
        )
        HorizontalDivider()

        Spacer(Modifier.weight(1f))

        // Logout
        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Icon(Icons.Default.Logout, null)
            Spacer(Modifier.width(8.dp))
            Text("Logout")
        }
    }
}

@Composable
fun PriceWatchScreen(viewModel: MarketViewModel, language: Language) {
    val items by viewModel.items.collectAsState()
    LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
        items(items) { item ->
            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Row(Modifier.padding(16.dp).fillMaxWidth(), Arrangement.SpaceBetween) {
                    Column {
                        Text(if (language == Language.ENGLISH) item.name else item.nameKn, fontWeight = FontWeight.Bold)
                    }
                    Text("₹${item.mandiPrice}/kg", color = Color(0xFF1B5E20), fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
fun ProfitCalcScreen(viewModel: MarketViewModel, language: Language) {
    val items by viewModel.items.collectAsState()
    var selectedItem by remember { mutableStateOf<MarketItem?>(null) }
    var mandiPrice by remember { mutableStateOf("") }
    var transport by remember { mutableStateOf("5") }
    var waste by remember { mutableStateOf("10") }
    var profit by remember { mutableStateOf("20") }
    var showMenu by remember { mutableStateOf(false) }

    val rrp = remember(mandiPrice, transport, waste, profit) {
        val mp = mandiPrice.toDoubleOrNull() ?: 0.0
        val tc = transport.toDoubleOrNull() ?: 0.0
        val wp = waste.toDoubleOrNull() ?: 0.0
        val pm = profit.toDoubleOrNull() ?: 0.0
        if (mp == 0.0) 0.0 else ((mp + tc) / (1 - wp/100)) * (1 + pm/100)
    }

    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = { showMenu = true }, Modifier.fillMaxWidth()) {
                Text(selectedItem?.let { if (language == Language.ENGLISH) it.name else it.nameKn } ?: "Select Crop")
            }
            DropdownMenu(showMenu, { showMenu = false }) {
                items.forEach { item ->
                    DropdownMenuItem(text = { Text(item.name) }, onClick = {
                        selectedItem = item
                        mandiPrice = item.mandiPrice.toString()
                        showMenu = false
                    })
                }
            }
        }
        
        Spacer(Modifier.height(16.dp))
        CalcField("Mandi Price", mandiPrice) { mandiPrice = it }
        CalcField("Transport", transport) { transport = it }
        CalcField("Waste %", waste) { waste = it }
        CalcField("Profit %", profit) { profit = it }

        Spacer(Modifier.height(24.dp))
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(
                modifier = Modifier.padding(24.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("RRP: ₹${String.format("%.2f", rrp)}", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black)
                Button(onClick = { selectedItem?.let { viewModel.updateRetailPrice(it.id, rrp) } }) {
                    Text("Update Board")
                }
            }
        }
    }
}

@Composable
fun CalcField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(value, onValueChange, label = { Text(label) }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
}

@Composable
fun PriceBoardScreen(viewModel: MarketViewModel, language: Language, onBack: () -> Unit) {
    val items by viewModel.items.collectAsState()
    Column(Modifier.fillMaxSize().background(Color.Black).padding(24.dp).clickable { onBack() }) {
        Text("PRICE BOARD", color = Color.Yellow, fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Spacer(Modifier.height(20.dp))
        LazyColumn(Modifier.weight(1f)) {
            items(items) { item ->
                Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Column {
                        Text(item.name.uppercase(), color = Color.Yellow, fontSize = 32.sp, fontWeight = FontWeight.Black)
                        Text(item.nameKn, color = Color.Yellow, fontSize = 20.sp)
                    }
                    Text("₹${item.retailPrice.toInt()}", color = Color.Yellow, fontSize = 56.sp, fontWeight = FontWeight.ExtraBold)
                }
                HorizontalDivider(color = Color.Yellow.copy(0.3f))
            }
        }
    }
}

@Composable
fun TrendsScreen(viewModel: MarketViewModel, language: Language) {
    val items by viewModel.items.collectAsState()
    LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
        items(items) { item ->
            ListItem(
                headlineContent = { Text(if (language == Language.ENGLISH) item.name else item.nameKn, fontWeight = FontWeight.Bold) },
                trailingContent = {
                    val color = when(item.trend) {
                        Trend.UP -> Color.Red
                        Trend.DOWN -> Color(0xFF2E7D32)
                        Trend.STABLE -> Color.Gray
                    }
                    Text(item.trend.name, color = color, fontWeight = FontWeight.Bold)
                }
            )
            HorizontalDivider()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    SANTEPRICEINDEXMICROFINANCETOOL2Theme {
        SanteApp(false, {}, Language.ENGLISH, {})
    }
}
