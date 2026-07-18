package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import androidx.compose.material3.TextButton
import com.example.data.*
import com.example.viewmodel.SchoolViewModel

@Composable
fun SchoolPortalsView(
    viewModel: SchoolViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val language by viewModel.currentLanguage.collectAsState()

    var isLoggingIn by remember { mutableStateOf(false) }
    var showRoleSelector by remember { mutableStateOf(true) }

    Column(modifier = modifier.fillMaxSize()) {
        // Active Role Indicator / Selection Header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.AccountCircle,
                            contentDescription = "User Profile",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = currentUser?.name ?: "Guest User",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${translateRole(currentUser?.role ?: "None", language)} Portal",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }

                Button(
                    onClick = { showRoleSelector = !showRoleSelector },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("switch_portal_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (language == "English") "Portals" else "Portales", fontSize = 12.sp)
                    }
                }
            }
        }

        if (showRoleSelector) {
            PortalRoleSelector(
                currentRole = currentUser?.role ?: "Principal",
                onRoleSelected = { role ->
                    viewModel.switchRole(role)
                    showRoleSelector = false
                },
                language = language
            )
        } else {
            // Main Active Portal Views
            Box(modifier = Modifier.weight(1f)) {
                when (currentUser?.role) {
                    "Admin", "Principal" -> AdminPortalView(viewModel, language)
                    "Teacher" -> TeacherPortalView(viewModel, language)
                    "Student" -> StudentPortalView(viewModel, language)
                    "Parent" -> ParentPortalView(viewModel, language)
                    "Accountant" -> AccountantPortalView(viewModel, language)
                    "Librarian" -> LibrarianPortalView(viewModel, language)
                    else -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No Portal Loaded")
                    }
                }
            }
        }
    }
}

@Composable
fun PortalRoleSelector(
    currentRole: String,
    onRoleSelected: (String) -> Unit,
    language: String
) {
    val roles = listOf("Principal", "Teacher", "Student", "Parent", "Accountant", "Librarian", "Admin")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (language == "English") "Select Role Dashboard" else "Seleccionar Portal de Rol",
            fontWeight = FontWeight.Black,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(12.dp))

        roles.forEach { role ->
            val isSelected = currentRole == role
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clickable { onRoleSelected(role) }
                    .testTag("role_select_${role.lowercase()}"),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = getRoleIcon(role),
                        contentDescription = role,
                        tint = if (isSelected) Color.White else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = translateRole(role, language),
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.sp
                        )
                        Text(
                            text = getRoleDetail(role, language),
                            fontSize = 11.sp,
                            color = if (isSelected) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }
    }
}

// ------------------- ADMIN & PRINCIPAL PORTAL -------------------
@Composable
fun AdminPortalView(viewModel: SchoolViewModel, language: String) {
    val students by viewModel.students.collectAsState()
    val teachers by viewModel.teachers.collectAsState()
    val notices by viewModel.notices.collectAsState()

    var activeTab by remember { mutableStateOf("Overview") }
    val tabs = listOf("Overview", "Students", "Teachers", "Notices")

    var showAddStudentDialog by remember { mutableStateOf(false) }
    var showAddTeacherDialog by remember { mutableStateOf(false) }
    var showAddNoticeDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = tabs.indexOf(activeTab),
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEach { tab ->
                Tab(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    text = { Text(translateAdminTab(tab, language), fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (activeTab) {
                "Overview" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(if (language == "English") "Administrative Insights" else "Perspectivas de Administración", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            InsightCard(modifier = Modifier.weight(1f), "Total Students", "${students.size}", Icons.Default.Groups)
                            InsightCard(modifier = Modifier.weight(1f), "Active Faculty", "${teachers.size}", Icons.Default.School)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            InsightCard(modifier = Modifier.weight(1f), "Announcements", "${notices.size}", Icons.Default.Campaign)
                            InsightCard(modifier = Modifier.weight(1f), "System Safety", "Secure", Icons.Default.Shield)
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        Text(if (language == "English") "Academic Operations" else "Operaciones Académicas", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(if (language == "English") "Role Based Control Active" else "Control de Rol Activo", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(if (language == "English") "As a Superintendent/Principal, you have complete read and write clearance over student listings, faculty deployment, and notification dispatch desks." else "Como Director, tiene autorización de lectura y escritura sobre listados de alumnos y anuncios.", fontSize = 12.sp)
                            }
                        }
                    }
                }
                "Students" -> {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(if (language == "English") "Student Directory" else "Directorio de Alumnos", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Button(
                                onClick = { showAddStudentDialog = true },
                                modifier = Modifier.testTag("add_student_button")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (language == "English") "Add" else "Agregar", fontSize = 12.sp)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = viewModel.studentSearchQuery.collectAsState().value,
                            onValueChange = { viewModel.updateStudentSearch(it) },
                            label = { Text(if (language == "English") "Search Student Name" else "Buscar Alumno") },
                            modifier = Modifier.fillMaxWidth().testTag("student_search_input"),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        val filteredList by viewModel.filteredStudents.collectAsState()
                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(filteredList) { student ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().testTag("student_item_${student.id}"),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(student.name, fontWeight = FontWeight.Bold)
                                            Text("Roll: ${student.rollNo} | ${student.className} - ${student.section}", fontSize = 12.sp)
                                        }
                                        IconButton(
                                            onClick = { viewModel.removeStudent(student.id) },
                                            modifier = Modifier.testTag("delete_student_${student.id}")
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                "Teachers" -> {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(if (language == "English") "Faculty Deployments" else "Despliegue Docente", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Button(onClick = { showAddTeacherDialog = true }) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (language == "English") "Add" else "Agregar", fontSize = 12.sp)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(teachers) { teacher ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.School, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(teacher.name, fontWeight = FontWeight.Bold)
                                            Text("Subject: ${teacher.subject} | Ph: ${teacher.phone}", fontSize = 12.sp)
                                        }
                                        IconButton(onClick = { viewModel.removeTeacher(teacher.id) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                "Notices" -> {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(if (language == "English") "Notice Dispatch Board" else "Anuncios Oficiales", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Button(
                                onClick = { showAddNoticeDialog = true },
                                modifier = Modifier.testTag("add_notice_button")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (language == "English") "Post" else "Publicar", fontSize = 12.sp)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(notices) { notice ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().testTag("notice_item_${notice.id}"),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(notice.title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            IconButton(onClick = { viewModel.removeNotice(notice.id) }, modifier = Modifier.size(24.dp)) {
                                                Icon(Icons.Default.Close, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                        Text("Date: ${notice.date} | Target: ${notice.target}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(notice.content, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Student Dialog
    if (showAddStudentDialog) {
        var name by remember { mutableStateOf("") }
        var roll by remember { mutableStateOf("") }
        var cls by remember { mutableStateOf("Grade 10") }
        var sec by remember { mutableStateOf("A") }
        var parentName by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddStudentDialog = false },
            title = { Text(if (language == "English") "Add Student" else "Agregar Alumno") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Student Name") }, modifier = Modifier.testTag("input_student_name"))
                    OutlinedTextField(value = roll, onValueChange = { roll = it }, label = { Text("Roll Number") }, modifier = Modifier.testTag("input_student_roll"))
                    OutlinedTextField(value = parentName, onValueChange = { parentName = it }, label = { Text("Parent Name") }, modifier = Modifier.testTag("input_student_parent"))
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email Address") }, modifier = Modifier.testTag("input_student_email"))
                }
            },
            confirmButton = {
                Button(
                    modifier = Modifier.testTag("save_student_confirm"),
                    onClick = {
                        if (name.isNotBlank() && roll.isNotBlank()) {
                            viewModel.addStudent(name, roll, cls, sec, parentName, email, "")
                            showAddStudentDialog = false
                        }
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddStudentDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Add Teacher Dialog
    if (showAddTeacherDialog) {
        var name by remember { mutableStateOf("") }
        var subject by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddTeacherDialog = false },
            title = { Text(if (language == "English") "Add Faculty Member" else "Agregar Profesor") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Teacher Name") })
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Primary Subject") })
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank() && subject.isNotBlank()) {
                        viewModel.addTeacher(name, subject, email, phone)
                        showAddTeacherDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddTeacherDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Add Notice Dialog
    if (showAddNoticeDialog) {
        var title by remember { mutableStateOf("") }
        var content by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("All") }

        AlertDialog(
            onDismissRequest = { showAddNoticeDialog = false },
            title = { Text(if (language == "English") "Post School Announcement" else "Publicar Anuncio") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Notice Title") }, modifier = Modifier.testTag("input_notice_title"))
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Notice Message") }, modifier = Modifier.testTag("input_notice_content"))
                }
            },
            confirmButton = {
                Button(
                    modifier = Modifier.testTag("save_notice_confirm"),
                    onClick = {
                        if (title.isNotBlank() && content.isNotBlank()) {
                            viewModel.addNotice(title, content, "General", target)
                            showAddNoticeDialog = false
                        }
                    }
                ) { Text("Dispatch") }
            },
            dismissButton = {
                TextButton(onClick = { showAddNoticeDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun InsightCard(modifier: Modifier = Modifier, title: String, value: String, icon: ImageVector) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(text = title, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
    }
}

// ------------------- TEACHER PORTAL -------------------
@Composable
fun TeacherPortalView(viewModel: SchoolViewModel, language: String) {
    val students by viewModel.students.collectAsState()
    val activeTab = remember { mutableStateOf("Attendance") }
    val tabs = listOf("Attendance", "Gradebook", "Homework")
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = tabs.indexOf(activeTab.value),
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEach { tab ->
                Tab(
                    selected = activeTab.value == tab,
                    onClick = { activeTab.value = tab },
                    text = { Text(translateTeacherTab(tab, language), fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        Box(modifier = Modifier.weight(1f).padding(16.dp)) {
            when (activeTab.value) {
                "Attendance" -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text(if (language == "English") "Mark Roster Attendance" else "Registrar Asistencia del Roster", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(10.dp))

                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(students) { student ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column {
                                            Text(student.name, fontWeight = FontWeight.Bold)
                                            Text("Roll: ${student.rollNo} | ${student.className}", fontSize = 11.sp)
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Button(
                                                onClick = {
                                                    viewModel.recordAttendance(student.id, student.name, student.className, "Present", "")
                                                    Toast.makeText(context, "${student.name} marked Present!", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                            ) { Text("Present", fontSize = 10.sp, color = Color.White) }

                                            Button(
                                                onClick = {
                                                    viewModel.recordAttendance(student.id, student.name, student.className, "Absent", "")
                                                    Toast.makeText(context, "${student.name} marked Absent!", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                            ) { Text("Absent", fontSize = 10.sp, color = Color.White) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                "Gradebook" -> {
                    var selectedStudent by remember { mutableStateOf<Student?>(null) }
                    var examName by remember { mutableStateOf("Term 1 Exam") }
                    var subject by remember { mutableStateOf("Mathematics") }
                    var scoreText by remember { mutableStateOf("") }
                    var dropdownExpanded by remember { mutableStateOf(false) }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(if (language == "English") "Enter Academic Marks" else "Registrar Calificaciones Académicas", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)

                        Box(modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { dropdownExpanded = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(selectedStudent?.name ?: "Select Target Student")
                            }
                            DropdownMenu(
                                expanded = dropdownExpanded,
                                onDismissRequest = { dropdownExpanded = false }
                            ) {
                                students.forEach { student ->
                                    DropdownMenuItem(
                                        text = { Text(student.name) },
                                        onClick = {
                                            selectedStudent = student
                                            dropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(value = examName, onValueChange = { examName = it }, label = { Text("Exam Name") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = scoreText, onValueChange = { scoreText = it }, label = { Text("Marks (0-100)") }, modifier = Modifier.fillMaxWidth())

                        Button(
                            onClick = {
                                val score = scoreText.toIntOrNull()
                                val student = selectedStudent
                                if (student != null && score != null) {
                                    viewModel.addExamResult(student.id, student.name, examName, subject, score)
                                    Toast.makeText(context, "Saved marks for ${student.name}!", Toast.LENGTH_SHORT).show()
                                    scoreText = ""
                                } else {
                                    Toast.makeText(context, "Please complete fields correctly!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Record Result Card")
                        }
                    }
                }
                "Homework" -> {
                    var title by remember { mutableStateOf("") }
                    var description by remember { mutableStateOf("") }
                    var subject by remember { mutableStateOf("Mathematics") }
                    var clsName by remember { mutableStateOf("Grade 10") }
                    var dueDate by remember { mutableStateOf("2026-07-15") }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(if (language == "English") "Upload Assignment Task" else "Subir Tarea de Alumnos", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)

                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Homework Title") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Homework Details") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = clsName, onValueChange = { clsName = it }, label = { Text("Class Name") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("Due Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())

                        Button(
                            onClick = {
                                if (title.isNotBlank()) {
                                    viewModel.addHomework(title, description, subject, clsName, dueDate, "Sarah Jenkins")
                                    Toast.makeText(context, "Homework assigned successfully!", Toast.LENGTH_SHORT).show()
                                    title = ""
                                    description = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Dispatch Assignment")
                        }
                    }
                }
            }
        }
    }
}

// ------------------- STUDENT PORTAL (Ethan Miller) -------------------
@Composable
fun StudentPortalView(viewModel: SchoolViewModel, language: String) {
    val results by viewModel.examResults.collectAsState()
    val homeworks by viewModel.homework.collectAsState()
    val fees by viewModel.feePayments.collectAsState()

    var activeTab by remember { mutableStateOf("Profile") }
    val tabs = listOf("Profile", "Grades", "Homework", "Invoice")

    val studentResults = results.filter { it.studentId == 1 }
    val studentFees = fees.filter { it.studentId == 1 }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = tabs.indexOf(activeTab),
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEach { tab ->
                Tab(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    text = { Text(translateStudentTab(tab, language), fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        Box(modifier = Modifier.weight(1f).padding(16.dp)) {
            when (activeTab) {
                "Profile" -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Face, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Ethan Miller", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text("Registration ID: APEX-2026-101", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))

                        Spacer(modifier = Modifier.height(20.dp))
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ProfileRow("Class Room", "Grade 10 - Section A")
                                ProfileRow("Roll Number", "101")
                                ProfileRow("Emergency Parent", "David Miller")
                                ProfileRow("Admitted Year", "2024")
                            }
                        }
                    }
                }
                "Grades" -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text(if (language == "English") "Term Report Card" else "Boleta de Calificaciones", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))

                        if (studentResults.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("No exam results registered yet.")
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(studentResults) { result ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                    ) {
                                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column {
                                                Text(result.subject, fontWeight = FontWeight.Bold)
                                                Text(result.examName, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("${result.marks}/${result.maxMarks}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                Spacer(modifier = Modifier.width(16.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .size(32.dp)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.primary),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(result.grade, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                "Homework" -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text(if (language == "English") "Active Classroom Tasks" else "Tareas de Aula Activas", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))

                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(homeworks) { hw ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(hw.title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            Box(modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                                                Text("Due: ${hw.dueDate}", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                                            }
                                        }
                                        Text("Subject: ${hw.subject} | Assigned by: ${hw.assignedBy}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(hw.description, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
                "Invoice" -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text(if (language == "English") "Fee Statements" else "Facturas de Matrícula", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))

                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(studentFees) { fee ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column {
                                            Text(fee.feeType + " Voucher", fontWeight = FontWeight.Bold)
                                            Text("Amt: \$${fee.amount} | Rec: ${fee.receiptNo.ifEmpty { "N/A" }}", fontSize = 11.sp)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(if (fee.status == "Paid") Color(0xFFDCFCE7) else Color(0xFFFEE2E2))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = fee.status,
                                                color = if (fee.status == "Paid") Color(0xFF15803D) else Color(0xFFB91C1C),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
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
    }
}

@Composable
fun ProfileRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        Text(text = value, fontWeight = FontWeight.Medium, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
    }
}

// ------------------- PARENT PORTAL (David Miller) -------------------
@Composable
fun ParentPortalView(viewModel: SchoolViewModel, language: String) {
    val results by viewModel.examResults.collectAsState()
    val attendanceList by viewModel.attendance.collectAsState()
    val fees by viewModel.feePayments.collectAsState()
    val context = LocalContext.current

    var activeTab by remember { mutableStateOf("Progress") }
    val tabs = listOf("Progress", "Fees Ledger", "Chat Drawer")

    val childResults = results.filter { it.studentId == 1 }
    val childAttendance = attendanceList.filter { it.studentId == 1 }
    val childFees = fees.filter { it.studentId == 1 }

    var showPaymentSheet by remember { mutableStateOf<FeePayment?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = tabs.indexOf(activeTab),
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEach { tab ->
                Tab(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    text = { Text(translateParentTab(tab, language), fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        Box(modifier = Modifier.weight(1f).padding(16.dp)) {
            when (activeTab) {
                "Progress" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(if (language == "English") "Ethan's Performance Monitor" else "Monitor de Desempeño de Ethan", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)

                        // Progress Score
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("GPA Standing", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text("3.82", fontSize = 24.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                                    Text("/4.0 GPA", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), modifier = Modifier.padding(bottom = 4.dp))
                                }
                            }
                        }

                        // Child's Attendance Log
                        Text(if (language == "English") "Attendance Records" else "Registro de Asistencias", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            childAttendance.take(5).forEach { record ->
                                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(record.date, fontWeight = FontWeight.Bold)
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(if (record.status == "Present") Color(0xFFDCFCE7) else Color(0xFFFEE2E2))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(record.status, color = if (record.status == "Present") Color(0xFF15803D) else Color(0xFFB91C1C), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                "Fees Ledger" -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text(if (language == "English") "Outstanding Fees & Payments" else "Facturas Pendientes y Pagos", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))

                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(childFees) { fee ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().testTag("fee_item_${fee.id}"),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column {
                                            Text(fee.feeType + " Invoice", fontWeight = FontWeight.Bold)
                                            Text("Amount: \$${fee.amount}", fontSize = 11.sp)
                                        }
                                        if (fee.status == "Pending") {
                                            Button(
                                                onClick = { showPaymentSheet = fee },
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                                                modifier = Modifier.testTag("pay_fee_button_${fee.id}")
                                            ) {
                                                Text("Pay Now", fontSize = 11.sp)
                                            }
                                        } else {
                                            Box(modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFFDCFCE7)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                                                Text("Paid", color = Color(0xFF15803D), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                "Chat Drawer" -> {
                    var textMessage by remember { mutableStateOf("") }
                    val messages = remember { mutableStateListOf("Hello David! Ethan did great in his Algebra test today. - Sarah Jenkins (Math)") }

                    Column(modifier = Modifier.fillMaxSize()) {
                        Text(if (language == "English") "Teacher Communication Room" else "Canal de Mensajes con Profesores", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(10.dp))

                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(messages) { msg ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                                ) {
                                    Text(msg, modifier = Modifier.padding(10.dp), fontSize = 12.sp)
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = textMessage,
                                onValueChange = { textMessage = it },
                                label = { Text("Send Message") },
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(onClick = {
                                if (textMessage.isNotBlank()) {
                                    messages.add("Parent: $textMessage")
                                    textMessage = ""
                                }
                            }) {
                                Icon(Icons.Default.Send, contentDescription = "Send", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }

    // Payment Sheet Mockup
    if (showPaymentSheet != null) {
        val targetFee = showPaymentSheet!!
        AlertDialog(
            onDismissRequest = { showPaymentSheet = null },
            title = { Text(if (language == "English") "Online Checkout Platform" else "Plataforma de Checkout en Línea") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Paying Invoice: ${targetFee.feeType}", fontWeight = FontWeight.Bold)
                    Text("Total Charge: \$${targetFee.amount}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(value = "4111 2222 3333 4444", onValueChange = {}, label = { Text("Card Number") }, modifier = Modifier.fillMaxWidth(), enabled = false)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = "12/28", onValueChange = {}, label = { Text("Expiry") }, modifier = Modifier.weight(1f), enabled = false)
                        OutlinedTextField(value = "342", onValueChange = {}, label = { Text("CVV") }, modifier = Modifier.weight(1f), enabled = false)
                    }
                }
            },
            confirmButton = {
                Button(
                    modifier = Modifier.testTag("submit_payment_confirm"),
                    onClick = {
                        viewModel.payFee(targetFee.id, targetFee.amount)
                        Toast.makeText(context, "Payment successful! Receipt Generated.", Toast.LENGTH_LONG).show()
                        showPaymentSheet = null
                    }
                ) { Text("Confirm Payment") }
            },
            dismissButton = {
                TextButton(onClick = { showPaymentSheet = null }) { Text("Cancel") }
            }
        )
    }
}

// ------------------- ACCOUNTANT PORTAL -------------------
@Composable
fun AccountantPortalView(viewModel: SchoolViewModel, language: String) {
    val feePayments by viewModel.feePayments.collectAsState()
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(if (language == "English") "Financial & Tuition Ledger" else "Libro Financiero y Matrículas", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(12.dp))

        // Stats Row
        val totalRevenue = feePayments.filter { it.status == "Paid" }.sumOf { it.amount }
        val pendingRevenue = feePayments.filter { it.status == "Pending" }.sumOf { it.amount }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color(0xFFDCFCE7))) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Collected Fees", fontSize = 10.sp, color = Color(0xFF16803D))
                    Text("\$${totalRevenue}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                }
            }
            Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF9C3))) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Receivables Outstanding", fontSize = 10.sp, color = Color(0xFF854D0E))
                    Text("\$${pendingRevenue}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF854D0E))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(if (language == "English") "Invoices Records" else "Listado de Facturas", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            items(feePayments) { payment ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(payment.studentName, fontWeight = FontWeight.Bold)
                            Text("Type: ${payment.feeType} | \$${payment.amount}", fontSize = 12.sp)
                        }
                        Button(
                            onClick = {
                                viewModel.payFee(payment.id, payment.amount)
                                Toast.makeText(context, "Marked Paid manually!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = if (payment.status == "Paid") Color(0xFF22C55E) else MaterialTheme.colorScheme.primary),
                            enabled = payment.status != "Paid",
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text(if (payment.status == "Paid") "Paid" else "Mark Paid", fontSize = 10.sp, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

// ------------------- LIBRARIAN PORTAL -------------------
@Composable
fun LibrarianPortalView(viewModel: SchoolViewModel, language: String) {
    val books by viewModel.libraryBooks.collectAsState()
    val context = LocalContext.current

    var activeTab by remember { mutableStateOf("Registry") }
    val tabs = listOf("Registry", "Issue Desk")

    var showAddBookDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = tabs.indexOf(activeTab),
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEach { tab ->
                Tab(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    text = { Text(tab, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        Box(modifier = Modifier.weight(1f).padding(16.dp)) {
            when (activeTab) {
                "Registry" -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(if (language == "English") "Library Catalog System" else "Catálogo General de Biblioteca", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Button(onClick = { showAddBookDialog = true }) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("New Book", fontSize = 11.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(books) { book ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column {
                                            Text(book.title, fontWeight = FontWeight.Bold)
                                            Text("Author: ${book.author} | ISBN: ${book.isbn}", fontSize = 11.sp)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(if (book.status == "Available") Color(0xFFDCFCE7) else Color(0xFFFEF3C7))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(book.status, color = if (book.status == "Available") Color(0xFF15803D) else Color(0xFFD97706), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                "Issue Desk" -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text(if (language == "English") "Circulation Control Desk" else "Control de Préstamos", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(10.dp))

                        val issuedBooks = books.filter { it.status == "Issued" }
                        if (issuedBooks.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("No books currently issued out.")
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(issuedBooks) { book ->
                                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column {
                                                Text(book.title, fontWeight = FontWeight.Bold)
                                                Text("Issued To: ${book.issuedTo} | Due: ${book.dueDate}", fontSize = 11.sp)
                                            }
                                            Button(
                                                onClick = {
                                                    viewModel.returnBook(book.id)
                                                    Toast.makeText(context, "Book returned to library shelves!", Toast.LENGTH_SHORT).show()
                                                },
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text("Record Return", fontSize = 10.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddBookDialog) {
        var title by remember { mutableStateOf("") }
        var author by remember { mutableStateOf("") }
        var isbn by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddBookDialog = false },
            title = { Text("Register New Catalog Book") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Book Title") })
                    OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Author") })
                    OutlinedTextField(value = isbn, onValueChange = { isbn = it }, label = { Text("ISBN Code") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && author.isNotBlank()) {
                        viewModel.addBook(title, author, isbn)
                        showAddBookDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddBookDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// Helper Translation and icon mappings
fun translateRole(role: String, language: String): String {
    if (language != "Spanish") return role
    return when (role) {
        "Principal" -> "Director"
        "Teacher" -> "Profesor"
        "Student" -> "Estudiante"
        "Parent" -> "Padre"
        "Accountant" -> "Contador"
        "Librarian" -> "Bibliotecario"
        "Admin" -> "Administrador"
        else -> role
    }
}

fun getRoleIcon(role: String): ImageVector {
    return when (role) {
        "Principal" -> Icons.Default.School
        "Teacher" -> Icons.Default.CoPresent
        "Student" -> Icons.Default.Face
        "Parent" -> Icons.Default.FamilyRestroom
        "Accountant" -> Icons.Default.AccountBalanceWallet
        "Librarian" -> Icons.Default.AutoStories
        "Admin" -> Icons.Default.Shield
        else -> Icons.Default.Person
    }
}

fun getRoleDetail(role: String, language: String): String {
    if (language == "Spanish") {
        return when (role) {
            "Principal" -> "Autorización ejecutiva completa de la escuela"
            "Teacher" -> "Calificar asistencia, subir notas y tareas"
            "Student" -> "Ver reportes de notas, tareas y facturas"
            "Parent" -> "Supervisar asistencia, progreso y pagar matrículas"
            "Accountant" -> "Registrar cobros de aranceles y salarios"
            "Librarian" -> "Controlar inventario y préstamos de libros"
            "Admin" -> "Configuración administrativa avanzada"
            else -> ""
        }
    }
    return when (role) {
        "Principal" -> "Full school superintendent executive oversight"
        "Teacher" -> "Log attendances, assign grades and worksheets"
        "Student" -> "View grade reports, homework tasks, and invoices"
        "Parent" -> "Monitor child's progress, logs, and pay invoices"
        "Accountant" -> "Record manual fee vouchers and salary schedules"
        "Librarian" -> "Check books inside catalog shelves, issues & returns"
        "Admin" -> "Advanced executive settings & user controls"
        else -> ""
    }
}

fun translateAdminTab(tab: String, language: String): String {
    if (language != "Spanish") return tab
    return when (tab) {
        "Overview" -> "Resumen"
        "Students" -> "Alumnos"
        "Teachers" -> "Profesores"
        "Notices" -> "Anuncios"
        else -> tab
    }
}

fun translateTeacherTab(tab: String, language: String): String {
    if (language != "Spanish") return tab
    return when (tab) {
        "Attendance" -> "Asistencia"
        "Gradebook" -> "Boleta"
        "Homework" -> "Tareas"
        else -> tab
    }
}

fun translateStudentTab(tab: String, language: String): String {
    if (language != "Spanish") return tab
    return when (tab) {
        "Profile" -> "Perfil"
        "Grades" -> "Notas"
        "Homework" -> "Tareas"
        "Invoice" -> "Vouchers"
        else -> tab
    }
}

fun translateParentTab(tab: String, language: String): String {
    if (language != "Spanish") return tab
    return when (tab) {
        "Progress" -> "Progreso"
        "Fees Ledger" -> "Matrícula"
        "Chat Drawer" -> "Mensajes"
        else -> tab
    }
}
