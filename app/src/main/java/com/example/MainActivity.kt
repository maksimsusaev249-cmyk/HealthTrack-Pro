package com.example

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.data.HealthRecord
import com.example.ui.theme.AppTheme
import com.example.ui.theme.GreenPrimary
import com.example.ui.theme.GreenSecondary
import com.example.ui.theme.Danger
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.YearMonth
import java.util.UUID

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                val windowSizeClass = calculateWindowSizeClass(this)
                val isWideScreen = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded
                
                val navController = rememberNavController()
                val records by viewModel.records.collectAsStateWithLifecycle()
                
                if (isWideScreen) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        SideNavRail(navController = navController)
                        NavHost(
                            navController = navController,
                            startDestination = "dashboard",
                            modifier = Modifier.weight(1f)
                        ) {
                            composable("dashboard") { DashboardScreen(viewModel, records) }
                            composable("history") { HistoryScreen(records, onDelete = { viewModel.deleteRecord(it) }) }
                            composable("stats") { StatsScreen(records = records, onNavigateToBluetooth = { navController.navigate("bluetooth") }) }
                            composable("bluetooth") { BluetoothScreen(onBack = { navController.popBackStack() }) }
                        }
                    }
                } else {
                    Scaffold(
                        bottomBar = {
                            BottomNavBar(navController = navController)
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = "dashboard",
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable("dashboard") {
                                DashboardScreen(viewModel, records)
                            }
                            composable("history") {
                                HistoryScreen(records, onDelete = { viewModel.deleteRecord(it) })
                            }
                            composable("stats") {
                                StatsScreen(
                                    records = records,
                                    onNavigateToBluetooth = { navController.navigate("bluetooth") }
                                )
                            }
                            composable("bluetooth") {
                                BluetoothScreen(onBack = { navController.popBackStack() })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SideNavRail(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationRail {
        Spacer(modifier = Modifier.weight(1f))
        NavigationRailItem(
            selected = currentRoute == "dashboard",
            onClick = {
                if (currentRoute != "dashboard") {
                    navController.navigate("dashboard") { popUpTo(navController.graph.startDestinationId) { saveState = true } }
                }
            },
            icon = { Icon(Icons.Default.Home, contentDescription = "Трекинг") },
            label = { Text("Главная") }
        )
        NavigationRailItem(
            selected = currentRoute == "history",
            onClick = {
                if (currentRoute != "history") navController.navigate("history")
            },
            icon = { Icon(Icons.Default.DateRange, contentDescription = "Календарь") },
            label = { Text("Календарь") }
        )
        NavigationRailItem(
            selected = currentRoute == "stats",
            onClick = {
                if (currentRoute != "stats") navController.navigate("stats")
            },
            icon = { Icon(Icons.Default.Menu, contentDescription = "Статистика") },
            label = { Text("Настройки") }
        )
        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
fun BottomNavBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        NavigationBarItem(
            selected = currentRoute == "dashboard",
            onClick = {
                if (currentRoute != "dashboard") {
                    navController.navigate("dashboard") { popUpTo(navController.graph.startDestinationId) { saveState = true } }
                }
            },
            icon = { Icon(Icons.Default.Home, contentDescription = "Трекинг") },
            label = { Text("Главная") }
        )
        NavigationBarItem(
            selected = currentRoute == "history",
            onClick = {
                if (currentRoute != "history") navController.navigate("history")
            },
            icon = { Icon(Icons.Default.DateRange, contentDescription = "Календарь") },
            label = { Text("Календарь") }
        )
        NavigationBarItem(
            selected = currentRoute == "stats",
            onClick = {
                if (currentRoute != "stats") navController.navigate("stats")
            },
            icon = { Icon(Icons.Default.Menu, contentDescription = "Статистика") },
            label = { Text("Настройки") }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: MainViewModel, records: List<HealthRecord>) {
    val today = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
    val todayRecord = records.find { it.date == today }
    
    val context = LocalContext.current
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var showFoodConfirm by remember { mutableStateOf(false) }
    var detectedFoodName by remember { mutableStateOf("") }
    var detectedFoodCals by remember { mutableStateOf(0) }
    var tempUriToSave by remember { mutableStateOf<Uri?>(null) }
    
    var showAddDialog by remember { mutableStateOf(false) }

    val isAnalyzingFood by viewModel.isAnalyzingFood.collectAsStateWithLifecycle()
    
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            tempUriToSave?.let { uri ->
                viewModel.analyzeFoodImage(uri, onResult = { name, cals ->
                    detectedFoodName = name
                    detectedFoodCals = cals
                    showFoodConfirm = true
                }, onError = {
                    // fall back
                    detectedFoodName = "Неизвестно"
                    detectedFoodCals = 0
                    showFoodConfirm = true
                })
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Мой день: $today", style = MaterialTheme.typography.headlineMedium, color = GreenPrimary)
            Spacer(modifier = Modifier.height(16.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Сводка за сегодня", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = GreenPrimary)
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    
                    if (todayRecord != null) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("👣 Шаги: ${todayRecord.steps}")
                            Text("🔥 Ккал: ${todayRecord.calories}")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("😴 Сон: ${todayRecord.sleep} ч")
                            Text("⚖️ Вес: ${todayRecord.weight} кг")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("❤️ Пульс: ${todayRecord.heartRate} уд/мин")
                        
                        if (todayRecord.mealMorning.isNotEmpty() || todayRecord.mealAfternoon.isNotEmpty() || todayRecord.mealEvening.isNotEmpty()) {
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            Text("🍽️ Питание:", fontWeight = FontWeight.Bold)
                            if (todayRecord.mealMorning.isNotEmpty()) Text("- Утро: ${todayRecord.mealMorning}")
                            if (todayRecord.mealAfternoon.isNotEmpty()) Text("- День: ${todayRecord.mealAfternoon}")
                            if (todayRecord.mealEvening.isNotEmpty()) Text("- Вечер: ${todayRecord.mealEvening}")
                        }
                        
                        if (todayRecord.notes.isNotEmpty()) {
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            Text("📝 Заметки:", fontWeight = FontWeight.Bold)
                            Text(todayRecord.notes, style = MaterialTheme.typography.bodyMedium)
                        }
                        
                        if (todayRecord.photoUri != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            AsyncImage(
                                model = Uri.parse(todayRecord.photoUri),
                                contentDescription = "Фото еды",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                    } else {
                        Text("Нет данных за сегодня. Нажмите '+' чтобы добавить.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(100.dp))
        }
        
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FloatingActionButton(
                onClick = {
                    val tempFile = File(context.cacheDir, "camera_photo_${UUID.randomUUID()}.jpg")
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", tempFile)
                    tempUriToSave = uri
                    cameraLauncher.launch(uri)
                },
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            ) {
                Icon(Icons.Default.AddAPhoto, contentDescription = "Фото еды")
            }
            
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = GreenPrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Записать данные")
            }
        }
    }

    if (showAddDialog) {
        AddDataBottomSheet(
            record = todayRecord,
            onDismiss = { showAddDialog = false },
            onSave = { st, c, sl, hr, w, m, a, e, n -> 
                viewModel.saveRecordFull(today, st, c, sl, hr, w, m, a, e, n, todayRecord?.photoUri)
                showAddDialog = false
            }
        )
    }

    if (showFoodConfirm) {
        var editName by remember { mutableStateOf(detectedFoodName) }
        var editCals by remember { mutableStateOf(detectedFoodCals.toString()) }

        AlertDialog(
            onDismissRequest = { showFoodConfirm = false },
            title = { Text("Добавить еду") },
            text = { 
                Column {
                    Text("Распознано с помощью ИИ:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Название") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editCals,
                        onValueChange = { editCals = it },
                        label = { Text("Калории (ккал)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val finalCals = editCals.toIntOrNull() ?: 0
                    viewModel.addCaloriesFromFood(today, finalCals, tempUriToSave?.toString())
                    showFoodConfirm = false
                }) {
                    Text("Да", color = GreenPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFoodConfirm = false }) { Text("Отмена") }
            }
        )
    }

    if (isAnalyzingFood) {
        AlertDialog(
            onDismissRequest = {},
            text = { 
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(color = GreenPrimary)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Идет распознавание по фото...")
                }
            },
            confirmButton = {}
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDataBottomSheet(
    record: HealthRecord?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String, String, String) -> Unit
) {
    var steps by remember { mutableStateOf(record?.steps?.toString() ?: "") }
    var calories by remember { mutableStateOf(record?.calories?.toString() ?: "") }
    var sleep by remember { mutableStateOf(record?.sleep?.toString() ?: "") }
    var heartRate by remember { mutableStateOf(record?.heartRate?.toString() ?: "") }
    var weight by remember { mutableStateOf(record?.weight?.toString() ?: "") }
    
    var mealMorning by remember { mutableStateOf(record?.mealMorning ?: "") }
    var mealAfternoon by remember { mutableStateOf(record?.mealAfternoon ?: "") }
    var mealEvening by remember { mutableStateOf(record?.mealEvening ?: "") }
    var notes by remember { mutableStateOf(record?.notes ?: "") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Записать данные", style = MaterialTheme.typography.titleLarge, color = GreenPrimary)
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = steps, onValueChange = { steps = it },
                    label = { Text("Шаги") }, modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = calories, onValueChange = { calories = it },
                    label = { Text("Ккал") }, modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = sleep, onValueChange = { sleep = it },
                    label = { Text("Сон (ч)") }, modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(
                    value = heartRate, onValueChange = { heartRate = it },
                    label = { Text("Пульс") }, modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = weight, onValueChange = { weight = it },
                label = { Text("Вес (кг)") }, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            
            Text("Питание", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
            OutlinedTextField(value = mealMorning, onValueChange = { mealMorning = it }, label = { Text("Завтрак") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(value = mealAfternoon, onValueChange = { mealAfternoon = it }, label = { Text("Обед") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(value = mealEvening, onValueChange = { mealEvening = it }, label = { Text("Ужин") }, modifier = Modifier.fillMaxWidth())
            
            Text("Заметки", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
            OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Как прошел день?") }, modifier = Modifier.fillMaxWidth(), minLines = 2)

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { onSave(steps, calories, sleep, heartRate, weight, mealMorning, mealAfternoon, mealEvening, notes) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
            ) {
                Text("Сохранить")
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun HistoryScreen(records: List<HealthRecord>, onDelete: (HealthRecord) -> Unit) {
    var showCalendar by remember { mutableStateOf(true) }
    
    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = if (showCalendar) 0 else 1) {
            Tab(selected = showCalendar, onClick = { showCalendar = true }, text = { Text("Календарь") })
            Tab(selected = !showCalendar, onClick = { showCalendar = false }, text = { Text("Список") })
        }
        
        if (showCalendar) {
            CalendarView(records)
        } else {
            if (records.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Нет записей", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(records) { record ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(record.date, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = GreenPrimary)
                                    IconButton(onClick = { onDelete(record) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = Danger)
                                    }
                                }
                                Divider(modifier = Modifier.padding(vertical = 8.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("👣 Шаги: ${record.steps}")
                                    Text("🔥 Ккал: ${record.calories}")
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("😴 Сон: ${record.sleep} ч")
                                    Text("⚖️ Вес: ${record.weight}")
                                }
                                
                                if (record.notes.isNotEmpty()) {
                                    Text("📝 ${record.notes}", modifier = Modifier.padding(top = 4.dp), style = MaterialTheme.typography.bodySmall)
                                }
                                
                                if (record.photoUri != null) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    AsyncImage(
                                        model = Uri.parse(record.photoUri),
                                        contentDescription = "Фото еды",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(150.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.LightGray)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarView(records: List<HealthRecord>) {
    var currentYearMonth by remember { mutableStateOf(YearMonth.now()) }
    val daysInMonth = currentYearMonth.lengthOfMonth()
    val firstDayOfWeek = currentYearMonth.atDay(1).dayOfWeek.value // 1 = Monday, 7 = Sunday
    
    // Create grid for days
    val emptyDays = firstDayOfWeek - 1
    val format = DateTimeFormatter.ISO_DATE
    
    var selectedRecord by remember { mutableStateOf<HealthRecord?>(null) }
    
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { currentYearMonth = currentYearMonth.minusMonths(1) }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
            }
            Text("${currentYearMonth.month.name} ${currentYearMonth.year}", style = MaterialTheme.typography.titleLarge)
            IconButton(onClick = { currentYearMonth = currentYearMonth.plusMonths(1) }) {
                Icon(Icons.Default.ArrowForward, contentDescription = "Вперед")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        val weekDays = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            weekDays.forEach {
                Text(it, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.fillMaxWidth(),
            content = {
                items(emptyDays) {
                    Box(modifier = Modifier.aspectRatio(1f))
                }
                items(daysInMonth) { dayIndex ->
                    val day = dayIndex + 1
                    val date = currentYearMonth.atDay(day).format(format)
                    val record = records.find { it.date == date }
                    
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(if (record != null) GreenPrimary.copy(alpha = 0.2f) else Color.Transparent)
                            .clickable {
                                if (record != null) selectedRecord = record
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(day.toString(), fontWeight = if (record != null) FontWeight.Bold else FontWeight.Normal)
                        if (record?.photoUri != null) {
                            Box(modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(GreenSecondary))
                        }
                    }
                }
            }
        )
        
        if (selectedRecord != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Запись: ${selectedRecord?.date}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    Text("Шаги: ${selectedRecord?.steps} | Ккал: ${selectedRecord?.calories}")
                    Text("Вес: ${selectedRecord?.weight} кг | Сон: ${selectedRecord?.sleep} ч")
                    if (selectedRecord?.notes?.isNotEmpty() == true) {
                        Text("Заметки: ${selectedRecord?.notes}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

fun exportToCsv(context: Context, records: List<HealthRecord>) {
    val csvHeader = "Date,Steps,Calories,Sleep,HeartRate,Weight,Morning,Afternoon,Evening,Notes\n"
    val csvData = records.joinToString(separator = "\n") {
        "${it.date},${it.steps},${it.calories},${it.sleep},${it.heartRate},${it.weight},${it.mealMorning.replace(",", ";")},${it.mealAfternoon.replace(",", ";")},${it.mealEvening.replace(",", ";")},${it.notes.replace(",", ";")}"
    }
    val csvContent = csvHeader + csvData

    val file = File(context.cacheDir, "health_export.csv")
    file.writeText(csvContent)

    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val sendIntent: Intent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_STREAM, uri)
        type = "text/csv"
        flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
    }
    val shareIntent = Intent.createChooser(sendIntent, "Сохранить в Google Sheets")
    context.startActivity(shareIntent)
}

@Composable
fun StatsScreen(records: List<HealthRecord>, onNavigateToBluetooth: () -> Unit) {
    val context = LocalContext.current
    val recentRecords = records.sortedBy { it.date }.takeLast(7)
    
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Настройки и статистика", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = onNavigateToBluetooth,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = GreenSecondary)
        ) {
            Icon(Icons.Default.Bluetooth, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Подключить смарт-браслет")
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Button(
            onClick = { exportToCsv(context, records) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
        ) {
            Icon(Icons.Default.Share, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Синхронизировать с Google Sheets (CSV)")
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        if (recentRecords.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                Text("Нет данных для статистики", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            return
        }

        val maxSteps = (recentRecords.maxOfOrNull { it.steps } ?: 1).coerceAtLeast(1000)
        
        Text("Шаги за последние 7 дней", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Card(
            modifier = Modifier.fillMaxWidth().height(220.dp).padding(top = 8.dp, bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    
                    val barWidth = width / (recentRecords.size * 2)
                    var currentX = barWidth / 2
                    
                    val paint = android.graphics.Paint().apply {
                        textSize = 30f
                        color = android.graphics.Color.DKGRAY
                        textAlign = android.graphics.Paint.Align.CENTER
                    }

                    recentRecords.forEach { record ->
                        val barHeight = (record.steps.toFloat() / maxSteps.toFloat()) * height * 0.8f
                        drawRoundRect(
                            color = GreenPrimary,
                            topLeft = Offset(currentX, height - barHeight - 40f),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                        
                        // Draw Day label
                        drawContext.canvas.nativeCanvas.drawText(
                            record.date.takeLast(2),
                            currentX + barWidth / 2,
                            height,
                            paint
                        )
                        
                        currentX += barWidth * 2
                    }
                }
            }
        }
        
        val maxWeight = recentRecords.maxOfOrNull { it.weight } ?: 0f
        val minWeight = (recentRecords.minOfOrNull { it.weight } ?: 0f).coerceAtMost(maxWeight - 1f)
        val weightInterval = if (maxWeight - minWeight > 0) maxWeight - minWeight else 10f
        
        Text("Вес за последние 7 дней", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Card(
            modifier = Modifier.fillMaxWidth().height(220.dp).padding(top = 8.dp, bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height - 40f
                    
                    if (recentRecords.size > 1) {
                        val stepX = width / (recentRecords.size - 1)
                        var currentX = 0f
                        
                        val path = androidx.compose.ui.graphics.Path()
                        
                        recentRecords.forEachIndexed { index, record ->
                            val normalizedY = if (weightInterval == 0f) 0.5f else (record.weight - minWeight) / weightInterval
                            val y = height - (normalizedY * height)
                            
                            if (index == 0) {
                                path.moveTo(currentX, y)
                            } else {
                                path.lineTo(currentX, y)
                            }
                            
                            drawCircle(
                                color = Danger,
                                radius = 12f,
                                center = Offset(currentX, y)
                            )
                            
                            val paint = android.graphics.Paint().apply {
                                textSize = 30f
                                color = android.graphics.Color.DKGRAY
                                textAlign = android.graphics.Paint.Align.CENTER
                            }
                            drawContext.canvas.nativeCanvas.drawText(
                                "%.1f".format(record.weight),
                                currentX,
                                y - 20f,
                                paint
                            )
                            
                            drawContext.canvas.nativeCanvas.drawText(
                                record.date.takeLast(2),
                                currentX,
                                size.height,
                                paint
                            )
                            
                            currentX += stepX
                        }
                        
                        drawPath(
                            path = path,
                            color = Danger,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = 6f,
                                join = androidx.compose.ui.graphics.StrokeJoin.Round
                            )
                        )
                    } else if (recentRecords.size == 1) {
                         drawContext.canvas.nativeCanvas.drawText(
                            "Недостаточно данных",
                            width / 2,
                            height / 2,
                            android.graphics.Paint().apply {
                                textSize = 40f
                                color = android.graphics.Color.GRAY
                                textAlign = android.graphics.Paint.Align.CENTER
                            }
                        )
                    }
                }
            }
        }
    }
}
