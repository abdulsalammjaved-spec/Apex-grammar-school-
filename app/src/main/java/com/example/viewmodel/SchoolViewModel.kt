package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SchoolViewModel(private val repository: SchoolRepository) : ViewModel() {

    init {
        // Automatically seed sample data on startup
        viewModelScope.launch {
            repository.seedSampleDataIfNeeded()
        }
    }

    // Theme and Language settings
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _currentLanguage = MutableStateFlow("English") // "English" or "Spanish"
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun setLanguage(lang: String) {
        _currentLanguage.value = lang
    }

    // Role-based User State
    private val _currentUser = MutableStateFlow<User?>(
        User("principal", "Dr. Robert Vance", "Principal", "principal@apex.edu")
    )
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    fun switchRole(roleName: String) {
        viewModelScope.launch {
            val users = repository.allUsers.first()
            val user = users.find { it.role.equals(roleName, ignoreCase = true) }
            if (user != null) {
                _currentUser.value = user
            } else {
                // Fallback default
                _currentUser.value = User(
                    roleName.lowercase(),
                    "Representative $roleName",
                    roleName,
                    "${roleName.lowercase()}@apex.edu"
                )
            }
        }
    }

    // Reactive database states
    val students: StateFlow<List<Student>> = repository.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val teachers: StateFlow<List<Teacher>> = repository.allTeachers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attendance: StateFlow<List<Attendance>> = repository.allAttendance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val homework: StateFlow<List<Homework>> = repository.allHomework
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val examResults: StateFlow<List<ExamResult>> = repository.allExamResults
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val feePayments: StateFlow<List<FeePayment>> = repository.allFeePayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val libraryBooks: StateFlow<List<LibraryBook>> = repository.allLibraryBooks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notices: StateFlow<List<Notice>> = repository.allNotices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val busRoutes: StateFlow<List<BusRoute>> = repository.allBusRoutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Search states
    private val _studentSearchQuery = MutableStateFlow("")
    val studentSearchQuery = _studentSearchQuery.asStateFlow()

    private val _bookSearchQuery = MutableStateFlow("")
    val bookSearchQuery = _bookSearchQuery.asStateFlow()

    fun updateStudentSearch(query: String) {
        _studentSearchQuery.value = query
    }

    fun updateBookSearch(query: String) {
        _bookSearchQuery.value = query
    }

    // Filtered lists
    val filteredStudents = combine(students, studentSearchQuery) { list, query ->
        if (query.isBlank()) list else list.filter {
            it.name.contains(query, ignoreCase = true) || it.rollNo.contains(query)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredBooks = combine(libraryBooks, bookSearchQuery) { list, query ->
        if (query.isBlank()) list else list.filter {
            it.title.contains(query, ignoreCase = true) || it.author.contains(query, ignoreCase = true) || it.isbn.contains(query)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Database insertions (mutations)
    fun addStudent(name: String, rollNo: String, className: String, section: String, parentName: String, email: String, phone: String) {
        viewModelScope.launch {
            repository.insertStudent(
                Student(
                    name = name,
                    rollNo = rollNo,
                    className = className,
                    section = section,
                    parentName = parentName,
                    email = email,
                    phone = phone
                )
            )
        }
    }

    fun removeStudent(id: Int) {
        viewModelScope.launch {
            repository.deleteStudent(id)
        }
    }

    fun addTeacher(name: String, subject: String, email: String, phone: String) {
        viewModelScope.launch {
            repository.insertTeacher(
                Teacher(
                    name = name,
                    subject = subject,
                    email = email,
                    phone = phone
                )
            )
        }
    }

    fun removeTeacher(id: Int) {
        viewModelScope.launch {
            repository.deleteTeacher(id)
        }
    }

    fun addNotice(title: String, content: String, category: String, target: String) {
        viewModelScope.launch {
            repository.insertNotice(
                Notice(
                    title = title,
                    content = content,
                    category = category,
                    target = target,
                    date = "2026-07-10"
                )
            )
        }
    }

    fun removeNotice(id: Int) {
        viewModelScope.launch {
            repository.deleteNotice(id)
        }
    }

    fun addHomework(title: String, description: String, subject: String, className: String, dueDate: String, assignedBy: String) {
        viewModelScope.launch {
            repository.insertHomework(
                Homework(
                    title = title,
                    description = description,
                    subject = subject,
                    className = className,
                    dueDate = dueDate,
                    assignedBy = assignedBy
                )
            )
        }
    }

    fun recordAttendance(studentId: Int, studentName: String, className: String, status: String, remarks: String) {
        viewModelScope.launch {
            repository.insertAttendance(
                Attendance(
                    date = "2026-07-10",
                    studentId = studentId,
                    studentName = studentName,
                    className = className,
                    status = status,
                    remarks = remarks
                )
            )
        }
    }

    fun payFee(paymentId: Int, payAmount: Double) {
        viewModelScope.launch {
            val payment = feePayments.value.find { it.id == paymentId }
            if (payment != null) {
                val newPaidAmount = payment.paidAmount + payAmount
                val newStatus = if (newPaidAmount >= payment.amount) "Paid" else "Partially Paid"
                repository.insertFeePayment(
                    payment.copy(
                        paidAmount = newPaidAmount,
                        status = newStatus,
                        paymentDate = "2026-07-10",
                        receiptNo = "REC-${(1000..9999).random()}"
                    )
                )
            }
        }
    }

    fun addFeePayment(studentId: Int, studentName: String, className: String, feeType: String, amount: Double) {
        viewModelScope.launch {
            repository.insertFeePayment(
                FeePayment(
                    studentId = studentId,
                    studentName = studentName,
                    className = className,
                    feeType = feeType,
                    amount = amount,
                    paidAmount = 0.0,
                    status = "Pending",
                    paymentDate = "",
                    receiptNo = ""
                )
            )
        }
    }

    fun addBook(title: String, author: String, isbn: String) {
        viewModelScope.launch {
            repository.insertLibraryBook(
                LibraryBook(
                    title = title,
                    author = author,
                    isbn = isbn,
                    status = "Available"
                )
            )
        }
    }

    fun issueBook(bookId: Int, issuedTo: String, dueDate: String) {
        viewModelScope.launch {
            val book = libraryBooks.value.find { it.id == bookId }
            if (book != null) {
                repository.insertLibraryBook(
                    book.copy(
                        status = "Issued",
                        issuedTo = issuedTo,
                        issueDate = "2026-07-10",
                        dueDate = dueDate
                    )
                )
            }
        }
    }

    fun returnBook(bookId: Int) {
        viewModelScope.launch {
            val book = libraryBooks.value.find { it.id == bookId }
            if (book != null) {
                repository.insertLibraryBook(
                    book.copy(
                        status = "Available",
                        issuedTo = "",
                        issueDate = "",
                        dueDate = "",
                        fine = 0.0
                    )
                )
            }
        }
    }

    fun addBusRoute(routeName: String, driver: String, vehicleNo: String, phone: String) {
        viewModelScope.launch {
            repository.insertBusRoute(
                BusRoute(
                    routeName = routeName,
                    driver = driver,
                    vehicleNo = vehicleNo,
                    phone = phone
                )
            )
        }
    }

    fun addExamResult(studentId: Int, studentName: String, examName: String, subject: String, marks: Int) {
        viewModelScope.launch {
            val grade = when {
                marks >= 90 -> "A"
                marks >= 80 -> "B"
                marks >= 70 -> "C"
                marks >= 60 -> "D"
                else -> "F"
            }
            val gpa = when (grade) {
                "A" -> 4.0
                "B" -> 3.0
                "C" -> 2.0
                "D" -> 1.0
                else -> 0.0
            }
            repository.insertExamResult(
                ExamResult(
                    studentId = studentId,
                    studentName = studentName,
                    examName = examName,
                    subject = subject,
                    marks = marks,
                    grade = grade,
                    gpa = gpa
                )
            )
        }
    }
}
