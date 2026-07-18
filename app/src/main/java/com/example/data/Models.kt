package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String,
    val name: String,
    val role: String, // "Admin", "Principal", "Teacher", "Student", "Parent", "Accountant", "Librarian"
    val email: String,
    val avatarRes: String = ""
)

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val rollNo: String,
    val className: String,
    val section: String,
    val parentName: String,
    val email: String,
    val phone: String = ""
)

@Entity(tableName = "teachers")
data class Teacher(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val subject: String,
    val email: String,
    val phone: String,
    val joinDate: String = "2024-09-01"
)

@Entity(tableName = "attendance")
data class Attendance(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // "YYYY-MM-DD"
    val studentId: Int,
    val studentName: String,
    val className: String,
    val status: String, // "Present", "Absent", "Late"
    val remarks: String = ""
)

@Entity(tableName = "homework")
data class Homework(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val subject: String,
    val className: String,
    val dueDate: String,
    val assignedBy: String
)

@Entity(tableName = "exam_results")
data class ExamResult(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val studentName: String,
    val examName: String,
    val subject: String,
    val marks: Int,
    val maxMarks: Int = 100,
    val grade: String,
    val gpa: Double
)

@Entity(tableName = "fee_payments")
data class FeePayment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val studentName: String,
    val className: String,
    val feeType: String, // "Tuition", "Admission", "Transport", "Exam"
    val amount: Double,
    val paidAmount: Double,
    val status: String, // "Paid", "Pending", "Partially Paid"
    val paymentDate: String,
    val receiptNo: String,
    val discount: Double = 0.0,
    val fine: Double = 0.0
)

@Entity(tableName = "library_books")
data class LibraryBook(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val author: String,
    val isbn: String,
    val status: String, // "Available", "Issued"
    val issuedTo: String = "",
    val issueDate: String = "",
    val dueDate: String = "",
    val fine: Double = 0.0
)

@Entity(tableName = "notices")
data class Notice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val date: String,
    val target: String, // "All", "Teacher", "Student", "Parent"
    val category: String // "Academics", "Admissions", "Events", "General"
)

@Entity(tableName = "bus_routes")
data class BusRoute(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val routeName: String,
    val driver: String,
    val vehicleNo: String,
    val phone: String
)
