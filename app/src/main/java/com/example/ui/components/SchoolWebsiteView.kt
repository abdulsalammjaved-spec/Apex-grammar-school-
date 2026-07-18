package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.*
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import com.example.R

@Composable
fun SchoolWebsiteView(
    modifier: Modifier = Modifier,
    language: String = "English"
) {
    var selectedTab by remember { mutableStateOf("Home") }
    val tabs = listOf("Home", "Academics", "Admissions", "Facilities", "Contact")

    Column(modifier = modifier.fillMaxSize()) {
        // Navigation Bar
        ScrollableTabRow(
            selectedTabIndex = tabs.indexOf(selectedTab),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            edgePadding = 16.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            tabs.forEach { tab ->
                Tab(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    text = {
                        Text(
                            text = translateWebTab(tab, language),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                )
            }
        }

        // Tab Content
        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                "Home" -> WebHomeScreen(language)
                "Academics" -> WebAcademicsScreen(language)
                "Admissions" -> WebAdmissionsScreen(language)
                "Facilities" -> WebFacilitiesScreen(language)
                "Contact" -> WebContactScreen(language)
            }
        }
    }
}

@Composable
fun WebHomeScreen(language: String) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Hero Banner Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_banner_1783752273123),
                contentDescription = "Apex Grammar School Building",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            // Tint Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x8C1E3A8A))
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "APEX GRAMMAR SCHOOL",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (language == "English") "\"Inspiring Excellence, Building Bright Futures\"" else "\"Inspirando la Excelencia, Construyendo Futuros Brillantes\"",
                    color = MaterialTheme.colorScheme.tertiary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Welcome / About Section
        Card(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = if (language == "English") "Welcome to Apex Grammar" else "Bienvenidos a Apex Grammar",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (language == "English") {
                        "Established in 1998, Apex Grammar School is an elite educational institution committed to fostering academic supremacy, robust values, and multidimensional leadership skills in our students."
                    } else {
                        "Establecido en 1998, Apex Grammar School es una institución educativa de élite comprometida a fomentar la supremacía académica, valores sólidos y habilidades de liderazgo multidimensionales en nuestros estudiantes."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp
                )
            }
        }

        // Statistics Grid
        Text(
            text = if (language == "English") "Apex by the Numbers" else "Apex en Cifras",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(modifier = Modifier.weight(1f), "1200+", if (language == "English") "Students" else "Estudiantes", Icons.Default.Groups)
            StatCard(modifier = Modifier.weight(1f), "85+", if (language == "English") "Expert Faculty" else "Profesores", Icons.Default.School)
            StatCard(modifier = Modifier.weight(1f), "100%", if (language == "English") "Success Rate" else "Éxito Univ.", Icons.Default.TrendingUp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Why Choose Apex Section
        Card(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = if (language == "English") "Why Choose Apex?" else "¿Por qué elegir Apex?",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                BulletPoint(if (language == "English") "M3 Advanced Technology-Enabled Classrooms" else "Aulas Tecnológicas de Última Generación")
                BulletPoint(if (language == "English") "Robotics, Arts, and Sports Clubs" else "Clubes de Robótica, Artes y Deportes")
                BulletPoint(if (language == "English") "Global University Placement Mentoring" else "Tutoría de Ubicación Universitaria Mundial")
                BulletPoint(if (language == "English") "Rich Moral & Leadership Development" else "Desarrollo Moral y de Liderazgo Fuerte")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Testimonial
        Text(
            text = if (language == "English") "What Parents Say" else "Lo que Dicen los Padres",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        Card(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = "Star", tint = MaterialTheme.colorScheme.tertiary)
                    Icon(Icons.Default.Star, contentDescription = "Star", tint = MaterialTheme.colorScheme.tertiary)
                    Icon(Icons.Default.Star, contentDescription = "Star", tint = MaterialTheme.colorScheme.tertiary)
                    Icon(Icons.Default.Star, contentDescription = "Star", tint = MaterialTheme.colorScheme.tertiary)
                    Icon(Icons.Default.Star, contentDescription = "Star", tint = MaterialTheme.colorScheme.tertiary)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (language == "English") {
                        "\"Sending our son to Apex has been our best decision. The academic rigor, combined with the personal care of the instructors, is absolutely top class.\""
                    } else {
                        "\"Enviar a nuestro hijo a Apex ha sido nuestra mejor decisión. El rigor académico, combinado con el cuidado personal de los instructores, es de primera clase.\""
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "- Mr. David Miller (Parent of Ethan, Grade 10)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun BulletPoint(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Icon(
            Icons.Default.CheckCircle,
            contentDescription = "Bullet",
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun StatCard(modifier: Modifier = Modifier, value: String, label: String, icon: ImageVector) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(text = label, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun WebAcademicsScreen(language: String) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = if (language == "English") "Academic Framework" else "Estructura Académica",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (language == "English") "We balance a rigorous core curriculum with dynamic experiential learning." else "Equilibramos un plan de estudios riguroso con un aprendizaje experiencial dinámico.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        val programs = listOf(
            Triple(
                if (language == "English") "Primary School (Grades 1-5)" else "Escuela Primaria (Grados 1-5)",
                if (language == "English") "Focus on fundamental literacies, active exploration, moral framework, and basic coding/arithmetic." else "Enfoque en alfabetizaciones fundamentales, exploración activa, marco moral y aritmética básica.",
                Icons.Default.MenuBook
            ),
            Triple(
                if (language == "English") "Middle School (Grades 6-8)" else "Escuela Media (Grados 6-8)",
                if (language == "English") "Emphasis on critical research, scientific modeling, advanced algebra, and leadership training." else "Énfasis en investigación crítica, modelado científico, álgebra avanzada y formación en liderazgo.",
                Icons.Default.Lightbulb
            ),
            Triple(
                if (language == "English") "High School & Advanced Placement" else "Escuela Secundaria y AP",
                if (language == "English") "Preparing scholars for university success. AP Calculus, AP Physics, AP English Literature, and college counselling." else "Preparación de estudiantes para el éxito universitario. Cálculo AP, Física AP, Literatura AP y consejería universitaria.",
                Icons.Default.WorkspacePremium
            )
        )

        items(programs) { (title, desc, icon) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = desc, style = MaterialTheme.typography.bodySmall, lineHeight = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun WebAdmissionsScreen(language: String) {
    val steps = listOf(
        Pair(if (language == "English") "Step 1: Application Form" else "Paso 1: Formulario", if (language == "English") "Submit the online inquiry profile and general report card copy." else "Envíe el perfil de consulta en línea y la copia del boletín de calificaciones."),
        Pair(if (language == "English") "Step 2: Admission Test" else "Paso 2: Prueba de Ingreso", if (language == "English") "Assessments in Mathematics, English Literature, and Reasoning Skills." else "Evaluaciones en Matemáticas, Literatura Inglesa y Habilidades de Razonamiento."),
        Pair(if (language == "English") "Step 3: Family Interview" else "Paso 3: Entrevista Familiar", if (language == "English") "Interact with the Principal to align family goals with Apex school standards." else "Interactuar con el Director para alinear las metas familiares con Apex."),
        Pair(if (language == "English") "Step 4: Secure Fee Voucher" else "Paso 4: Pago de Matrícula", if (language == "English") "Submit admission deposits and complete verification of records." else "Envíe los depósitos de admisión y complete la verificación de registros.")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = if (language == "English") "Admissions Process" else "Proceso de Admisión",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (language == "English") "Apex welcomes registration applications year-round. Admittance is merit-driven." else "Apex recibe solicitudes de inscripción todo el año. La admisión es por méritos.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        items(steps) { (title, desc) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = desc, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun WebFacilitiesScreen(language: String) {
    val facilities = listOf(
        Pair(Icons.Default.Computer, if (language == "English") "M3 Advanced Computing Labs" else "Laboratorios de Informática"),
        Pair(Icons.Default.Biotech, if (language == "English") "Advanced Biology & Physics Labs" else "Laboratorios de Biología y Física"),
        Pair(Icons.Default.SportsBasketball, if (language == "English") "Olympic Sports Complex" else "Complejo Deportivo Olímpico"),
        Pair(Icons.Default.MenuBook, if (language == "English") "Digital Central Library" else "Biblioteca Digital Central")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = if (language == "English") "Campus Facilities" else "Instalaciones del Campus",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (language == "English") "Apex features a high-density, smart-enabled learning infrastructure." else "Apex cuenta con una infraestructura de aprendizaje inteligente de alta densidad.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        items(facilities) { (icon, name) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, contentDescription = name, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(text = name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
fun WebContactScreen(language: String) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = if (language == "English") "Get in Touch" else "Contacta con Nosotros",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (language == "English") "Your Name" else "Tu Nombre") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text(if (language == "English") "Your Message" else "Tu Mensaje") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    maxLines = 5
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (name.isBlank() || email.isBlank() || message.isBlank()) {
                            Toast.makeText(context, if (language == "English") "Please fill in all fields!" else "¡Por favor complete todos los campos!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, if (language == "English") "Message sent! We will contact you soon." else "¡Mensaje enviado! Nos comunicaremos pronto.", Toast.LENGTH_LONG).show()
                            name = ""
                            email = ""
                            message = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(if (language == "English") "Submit Form" else "Enviar Formulario")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Map mockup
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (language == "English") "Campus Location" else "Ubicación del Campus",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("77 Academic Avenue, North Heights, DC 20009", style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(modifier = Modifier.height(12.dp))
                // Beautiful Blueprint Mockup Representing GPS Map Grid
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFE2E8F0)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Map, contentDescription = "Map Grid", tint = MaterialTheme.colorScheme.primary)
                        Text(if (language == "English") "Interactive Maps API Connected" else "Maps API Conectado", fontSize = 11.sp)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

fun translateWebTab(tab: String, language: String): String {
    if (language != "Spanish") return tab
    return when (tab) {
        "Home" -> "Inicio"
        "Academics" -> "Académico"
        "Admissions" -> "Admisiones"
        "Facilities" -> "Instalaciones"
        "Contact" -> "Contacto"
        else -> tab
    }
}
