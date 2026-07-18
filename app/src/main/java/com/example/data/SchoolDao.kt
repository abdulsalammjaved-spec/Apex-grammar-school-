package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SchoolDao {
    // Users
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: String): User?

    // Students
    @Query("SELECT * FROM students ORDER BY name ASC")
    fun getAllStudents(): Flow<List<Student>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student)

    @Query("DELETE FROM students WHERE id = :studentId")
    suspend fun deleteStudent(studentId: Int)

    // Teachers
    @Query("SELECT * FROM teachers ORDER BY name ASC")
    fun getAllTeachers(): Flow<List<Teacher>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacher(teacher: Teacher)

    @Query("DELETE FROM teachers WHERE id = :teacherId")
    suspend fun deleteTeacher(teacherId: Int)

    // Attendance
    @Query("SELECT * FROM attendance ORDER BY date DESC, studentName ASC")
    fun getAllAttendance(): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance WHERE date = :date")
    fun getAttendanceByDate(date: String): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance WHERE studentId = :studentId")
    fun getAttendanceByStudentId(studentId: Int): Flow<List<Attendance>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: Attendance)

    // Homework
    @Query("SELECT * FROM homework ORDER BY dueDate ASC")
    fun getAllHomework(): Flow<List<Homework>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHomework(homework: Homework)

    @Query("DELETE FROM homework WHERE id = :homeworkId")
    suspend fun deleteHomework(homeworkId: Int)

    // Exam Results
    @Query("SELECT * FROM exam_results")
    fun getAllExamResults(): Flow<List<ExamResult>>

    @Query("SELECT * FROM exam_results WHERE studentId = :studentId")
    fun getExamResultsByStudentId(studentId: Int): Flow<List<ExamResult>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamResult(result: ExamResult)

    // Fee Payments
    @Query("SELECT * FROM fee_payments ORDER BY paymentDate DESC")
    fun getAllFeePayments(): Flow<List<FeePayment>>

    @Query("SELECT * FROM fee_payments WHERE studentId = :studentId")
    fun getFeePaymentsByStudentId(studentId: Int): Flow<List<FeePayment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeePayment(payment: FeePayment)

    // Library Books
    @Query("SELECT * FROM library_books")
    fun getAllLibraryBooks(): Flow<List<LibraryBook>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLibraryBook(book: LibraryBook)

    @Query("DELETE FROM library_books WHERE id = :bookId")
    suspend fun deleteLibraryBook(bookId: Int)

    // Notices
    @Query("SELECT * FROM notices ORDER BY date DESC")
    fun getAllNotices(): Flow<List<Notice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotice(notice: Notice)

    @Query("DELETE FROM notices WHERE id = :noticeId")
    suspend fun deleteNotice(noticeId: Int)

    // Bus Routes
    @Query("SELECT * FROM bus_routes")
    fun getAllBusRoutes(): Flow<List<BusRoute>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBusRoute(route: BusRoute)

    @Query("DELETE FROM bus_routes WHERE id = :routeId")
    suspend fun deleteBusRoute(routeId: Int)
}
