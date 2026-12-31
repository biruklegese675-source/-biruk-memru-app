package com.birukmemru.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Blue = Color(0xFF1264C8)
private val PaleBlue = Color(0xFFF1F7FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BirukMemruApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BirukMemruApp() {
    var page by remember { mutableStateOf("home") }
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var notice by remember { mutableStateOf("") }
    var registrations by remember { mutableStateOf(listOf<Pair<String, String>>()) }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Blue,
            secondary = Blue,
            background = PaleBlue,
            surface = Color.White
        )
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("BIRUK & MEMRU", fontWeight = FontWeight.Bold)
                            Text("ONLINE • BUTAJIRA", fontSize = 11.sp)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Blue,
                        titleContentColor = Color.White
                    )
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(
                        selected = page == "home",
                        onClick = { page = "home"; notice = "" },
                        icon = { Icon(Icons.Default.Home, null) },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = page == "register",
                        onClick = { page = "register"; notice = "" },
                        icon = { Icon(Icons.Default.PersonAdd, null) },
                        label = { Text("Register") }
                    )
                    NavigationBarItem(
                        selected = page == "admin",
                        onClick = { page = "admin"; notice = "" },
                        icon = { Icon(Icons.Default.AdminPanelSettings, null) },
                        label = { Text("Admin") }
                    )
                }
            },
            containerColor = PaleBlue
        ) { padding ->
            when (page) {
                "home" -> HomeScreen(Modifier.padding(padding),
                    onRegister = { page = "register" }, onAdmin = { page = "admin" })
                "register" -> RegisterScreen(
                    Modifier.padding(padding), fullName, { fullName = it },
                    phone, { phone = it }, notice,
                    onSubmit = {
                        if (fullName.isBlank() || !phone.matches(Regex("^0[0-9]{9}$"))) {
                            notice = "እባክዎ ሙሉ ስምና ትክክለኛ 10 አሃዝ ስልክ ያስገቡ።"
                        } else {
                            registrations = registrations + (fullName.trim() to phone)
                            notice = "ምዝገባው በዚህ ስልክ ላይ ተቀምጧል።"
                            fullName = ""; phone = ""
                        }
                    }
                )
                else -> AdminScreen(Modifier.padding(padding), registrations)
            }
        }
    }
}

@Composable
fun HomeScreen(modifier: Modifier, onRegister: () -> Unit, onAdmin: () -> Unit) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = Blue), shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.ConfirmationNumber, null, tint = Color.White, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(10.dp))
                Text("BIRUK & MEMRU", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("BUTAJIRA", color = Color.White)
                Text("Welcome", color = Color.White.copy(alpha = .85f))
            }
        }
        Text("ዋና አገልግሎቶች", fontWeight = FontWeight.Bold, fontSize = 19.sp)
        Button(onClick = onRegister, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Icon(Icons.Default.PersonAdd, null); Spacer(Modifier.width(8.dp)); Text("የተጠቃሚ ምዝገባ")
        }
        OutlinedButton(onClick = onAdmin, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Icon(Icons.Default.AdminPanelSettings, null); Spacer(Modifier.width(8.dp)); Text("Admin Dashboard")
        }
        Text("ማስታወሻ፦ ይህ የሙከራ ስሪት ነው። የሎተሪ ክፍያ፣ ትኬት ሽያጭ ወይም ውጤት አያስተናግድም።",
            color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
fun RegisterScreen(
    modifier: Modifier, fullName: String, onName: (String) -> Unit,
    phone: String, onPhone: (String) -> Unit, notice: String, onSubmit: () -> Unit
) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("የተጠቃሚ ምዝገባ", fontWeight = FontWeight.Bold, fontSize = 22.sp)
        OutlinedTextField(fullName, onName, label = { Text("ሙሉ ስም") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(phone, onPhone, label = { Text("ስልክ ቁጥር") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Button(onClick = onSubmit, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("ምዝገባ") }
        if (notice.isNotBlank()) Text(notice, color = Blue)
        Text("የሙከራ መረጃ በዚህ ስልክ ላይ ብቻ ይቀመጣል፤ ወደ አስተዳዳሪ አይላክም።",
            color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
fun AdminScreen(modifier: Modifier, registrations: List<Pair<String, String>>) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Admin Dashboard", fontWeight = FontWeight.Bold, fontSize = 22.sp)
        Text("የሙከራ ምዝገባዎች: ${registrations.size}")
        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Admin 1 • Biruk", fontWeight = FontWeight.SemiBold)
                Text("Admin 2 • Memru", fontWeight = FontWeight.SemiBold)
                Text("የAdmin መግቢያና የመረጃ ማመሳሰል ገና አልተገናኙም።", color = Color.Gray, fontSize = 12.sp)
            }
        }
        Text("የምዝገባ ዝርዝር", fontWeight = FontWeight.Bold)
        if (registrations.isEmpty()) Text("ገና ምዝገባ የለም።", color = Color.Gray)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(registrations) { item ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                        Text(item.first, fontWeight = FontWeight.SemiBold)
                        Text(item.second, color = Color.Gray)
                    }
                }
            }
        }
    }
}
