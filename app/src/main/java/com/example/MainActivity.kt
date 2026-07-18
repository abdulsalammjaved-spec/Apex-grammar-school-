package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SchoolDatabase
import com.example.data.SchoolRepository
import com.example.ui.components.SchoolPortalsView
import com.example.ui.components.SchoolWebsiteView
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.SchoolViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Core dependency construction
        val database = SchoolDatabase.getDatabase(this)
        val repository = SchoolRepository(database.schoolDao())
        val viewModel = SchoolViewModel(repository)

        setContent {
            val isDarkMode by viewModel.isDarkMode.collectAsState()
            val language by viewModel.currentLanguage.collectAsState()

            MyApplicationTheme(darkTheme = isDarkMode) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        SchoolAppHeader(
                            viewModel = viewModel,
                            isDarkMode = isDarkMode,
                            language = language
                        )
                    },
                    bottomBar = {
                        SchoolBottomNav(
                            viewModel = viewModel,
                            language = language
                        )
                    }
                ) { innerPadding ->
                    // Main layout controller
                    val currentSection = remember { mutableStateOf("Website") }
                    
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        Column {
                            // Quick Section Switcher Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = { currentSection.value = "Website" },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("nav_public_website"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (currentSection.value == "Website") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                        contentColor = if (currentSection.value == "Website") Color.White else MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (language == "English") "Public Site" else "Sitio Público", fontSize = 12.sp)
                                    }
                                }

                                Button(
                                    onClick = { currentSection.value = "Portals" },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("nav_secure_portals"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (currentSection.value == "Portals") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                        contentColor = if (currentSection.value == "Portals") Color.White else MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (language == "English") "Role Portals" else "Portales de Rol", fontSize = 12.sp)
                                    }
                                }
                            }

                            when (currentSection.value) {
                                "Website" -> SchoolWebsiteView(language = language)
                                "Portals" -> SchoolPortalsView(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SchoolAppHeader(
    viewModel: SchoolViewModel,
    isDarkMode: Boolean,
    language: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primary,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // School Shield Icon
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.tertiary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.School,
                        contentDescription = "School Shield",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Apex Grammar",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp
                    )
                    Text(
                        text = if (language == "English") "Elite Academic Board" else "Junta Académica de Élite",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Quick Control Toggles
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Language Selector Trigger
                IconButton(
                    onClick = {
                        val nextLang = if (language == "English") "Spanish" else "English"
                        viewModel.setLanguage(nextLang)
                    },
                    modifier = Modifier.testTag("lang_toggle_button")
                ) {
                    Icon(
                        Icons.Default.Translate,
                        contentDescription = "Switch Language",
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Dark Mode Toggle Trigger
                IconButton(
                    onClick = { viewModel.toggleDarkMode() },
                    modifier = Modifier.testTag("dark_mode_toggle")
                ) {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Toggle Theme",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun SchoolBottomNav(
    viewModel: SchoolViewModel,
    language: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .navigationBarsPadding()
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (language == "English") "© 2026 Apex Grammar School. All Rights Reserved." else "© 2026 Apex Grammar School. Todos los Derechos Reservados.",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                textAlign = TextAlign.Center
            )
        }
    }
}
