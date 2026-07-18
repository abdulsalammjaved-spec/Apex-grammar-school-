package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class SchoolRepository(private val schoolDao: SchoolDao) {
    // Flows
    val allUsers: Flow<List<User>> = schoolDao.getAllUsers()
    val allStudents: Flow<List<Student>> = schoolDao.getAllStudents()
    val allTeachers: Flow<List<Teacher>> = schoolDao.getAllTeachers()
    val allAttendance: Flow<List<Attendance>> = schoolDao.getAllAttendance()
    val allHomework: Flow<List<Homework>> = schoolDao.getAllHomework()
    val allExamResults: Flow<List<ExamResult>> = schoolDao.getAllExamResults()
    val allFeePayments: Flow<List<FeePayment>> = schoolDao.getAllFeePayments()
    val allLibraryBooks: Flow<List<LibraryBook>> = schoolDao.getAllLibraryBooks()
    val allNotices: Flow<List<Notice>> = schoolDao.getAllNotices()
    val allBusRoutes: Flow<List<BusRoute>> = schoolDao.getAllBusRoutes()

    // Suspension methods
    suspend fun insertUser(user: User) = schoolDao.insertUser(user)
    suspend fun insertStudent(student: Student) = schoolDao.insertStudent(student)
    suspend fun deleteStudent(studentId: Int) = schoolDao.deleteStudent(studentId)
    
    suspend fun insertTeacher(teacher: Teacher) = schoolDao.insertTeacher(teacher)
    suspend fun deleteTeacher(teacherId: Int) = schoolDao.deleteTeacher(teacherId)
    
    suspend fun insertAttendance(attendance: Attendance) = schoolDao.insertAttendance(attendance)
    fun getAttendanceByStudentId(studentId: Int): Flow<List<Attendance>> = schoolDao.getAttendanceByStudentId(studentId)
    fun getAttendanceByDate(date: String): Flow<List<Attendance>> = schoolDao.getAttendanceByDate(date)

    suspend fun insertHomework(homework: Homework) = schoolDao.insertHomework(homework)
    suspend fun deleteHomework(homeworkId: Int) = schoolDao.deleteHomework(homeworkId)

    suspend fun insertExamResult(result: ExamResult) = schoolDao.insertExamResult(result)
    fun getExamResultsByStudentId(studentId: Int): Flow<List<ExamResult>> = schoolDao.getExamResultsByStudentId(studentId)

    suspend fun insertFeePayment(payment: FeePayment) = schoolDao.insertFeePayment(payment)
    fun getFeePaymentsByStudentId(studentId: Int): Flow<List<FeePayment>> = schoolDao.getFeePaymentsByStudentId(studentId)

    suspend fun insertLibraryBook(book: LibraryBook) = schoolDao.insertLibraryBook(book)
    suspend fun deleteLibraryBook(bookId: Int) = schoolDao.deleteLibraryBook(bookId)

    suspend fun insertNotice(notice: Notice) = schoolDao.insertNotice(notice)
    suspend fun deleteNotice(noticeId: Int) = schoolDao.deleteNotice(noticeId)

    suspend fun insertBusRoute(route: BusRoute) = schoolDao.insertBusRoute(route)
    suspend fun deleteBusRoute(routeId: Int) = schoolDao.deleteBusRoute(routeId)

    // Ensure initial sample data is seeded
    suspend fun seedSampleDataIfNeeded() {
        val users = schoolDao.getAllUsers().first()
        if (users.isEmpty()) {
            // Seed Users
            schoolDao.insertUser(User("admin", "Super Admin", "Admin", "admin@apex.edu"))
            schoolDao.insertUser(User("principal", "Dr. Robert Vance", "Principal", "principal@apex.edu"))
            schoolDao.insertUser(User("teacher", "Sarah Jenkins", "Teacher", "sarah.jenkins@apex.edu"))
            schoolDao.insertUser(User("student", "Ethan Miller", "Student", "ethan.miller@apex.edu"))
            schoolDao.insertUser(User("parent", "David Miller", "Parent", "david.miller@apex.edu"))
            schoolDao.insertUser(User("accountant", "Marcus Sterling", "Accountant", "marcus.sterling@apex.edu"))
            schoolDao.insertUser(User("librarian", "Clara Oswald", "Librarian", "clara.oswald@apex.edu"))

            // Seed Students
            schoolDao.insertStudent(Student(1, "Ethan Miller", "101", "Grade 10", "A", "David Miller", "ethan.miller@apex.edu", "+1 (555) 0122"))
            schoolDao.insertStudent(Student(2, "Olivia Taylor", "102", "Grade 10", "A", "Robert Taylor", "olivia.t@apex.edu", "+1 (555) 0134"))
            schoolDao.insertStudent(Student(3, "Noah Garcia", "103", "Grade 10", "B", "Elena Garcia", "noah.g@apex.edu", "+1 (555) 0145"))
            schoolDao.insertStudent(Student(4, "Sophia Patel", "104", "Grade 11", "A", "Amit Patel", "sophia.p@apex.edu", "+1 (555) 0156"))

            // Seed Teachers
            schoolDao.insertTeacher(Teacher(1, "Sarah Jenkins", "Mathematics", "sarah.jenkins@apex.edu", "+1 (555) 0192", "2023-01-15"))
            schoolDao.insertTeacher(Teacher(2, "David Alpert", "Physics", "david.alpert@apex.edu", "+1 (555) 0143", "2023-08-10"))
            schoolDao.insertTeacher(Teacher(3, "Maria Rossi", "English Literature", "maria.rossi@apex.edu", "+1 (555) 0112", "2024-02-20"))
            schoolDao.insertTeacher(Teacher(4, "Kenji Sato", "Chemistry", "kenji.sato@apex.edu", "+1 (555) 0177", "2022-09-01"))

            // Seed Notices
            schoolDao.insertNotice(Notice(1, "Annual Sports Day 2026", "We are excited to announce our Annual Sports Meet on July 20th, 2026. Students can register for track, football, and archery events with physical education instructors.", "2026-07-10", "All", "Events"))
            schoolDao.insertNotice(Notice(2, "First Term Examination Schedule", "The First Term Examinations will commence from August 1st, 2026. The full date sheet has been uploaded to the student portal. Return all library books beforehand.", "2026-07-08", "All", "Academics"))
            schoolDao.insertNotice(Notice(3, "Admissions Open for Session 2026-27", "Admissions for the new academic session are open for kindergarten through grade 11. Early bird tuition discount of 10% applies to registrations completed before July 31st.", "2026-07-05", "Parent", "Admissions"))

            // Seed Homework
            schoolDao.insertHomework(Homework(1, "Quadratic Equations Worksheet", "Complete the practice sheet on quadratic formulas (Questions 1 to 15). Bring solved worksheet to class.", "Mathematics", "Grade 10", "2026-07-15", "Sarah Jenkins"))
            schoolDao.insertHomework(Homework(2, "Newtonian Mechanics Lab", "Draft a complete lab report of the simple pendulum experiment, focusing on period calculations and error margins.", "Physics", "Grade 10", "2026-07-18", "David Alpert"))
            schoolDao.insertHomework(Homework(3, "Shakespeare Rhetoric Essay", "Write a 500-word analysis on the rhetorical devices used by Brutus vs Mark Antony in Julius Caesar.", "English Literature", "Grade 10", "2026-07-14", "Maria Rossi"))

            // Seed Library Books
            schoolDao.insertLibraryBook(LibraryBook(1, "Introduction to Calculus", "James Stewart", "978-0538497816", "Available"))
            schoolDao.insertLibraryBook(LibraryBook(2, "The Great Gatsby", "F. Scott Fitzgerald", "978-0743273565", "Issued", "Ethan Miller", "2026-07-01", "2026-07-15", 0.0))
            schoolDao.insertLibraryBook(LibraryBook(3, "University Physics", "Sears & Zemansky", "978-0133969290", "Available"))
            schoolDao.insertLibraryBook(LibraryBook(4, "To Kill a Mockingbird", "Harper Lee", "978-0446310789", "Available"))

            // Seed Exam Results for student 1 (Ethan Miller) and student 2 (Olivia Taylor)
            schoolDao.insertExamResult(ExamResult(1, 1, "Ethan Miller", "Mid-Term 2026", "Mathematics", 92, 100, "A", 4.0))
            schoolDao.insertExamResult(ExamResult(2, 1, "Ethan Miller", "Mid-Term 2026", "Physics", 85, 100, "B+", 3.5))
            schoolDao.insertExamResult(ExamResult(3, 1, "Ethan Miller", "Mid-Term 2026", "English Literature", 88, 100, "A-", 3.7))
            schoolDao.insertExamResult(ExamResult(4, 2, "Olivia Taylor", "Mid-Term 2026", "Mathematics", 95, 100, "A", 4.0))
            schoolDao.insertExamResult(ExamResult(5, 2, "Olivia Taylor", "Mid-Term 2026", "Physics", 90, 100, "A-", 3.7))

            // Seed Fee Payments for Ethan Miller (1) and Olivia Taylor (2)
            schoolDao.insertFeePayment(FeePayment(1, 1, "Ethan Miller", "Grade 10", "Tuition", 1200.0, 1200.0, "Paid", "2026-07-02", "REC-8849"))
            schoolDao.insertFeePayment(FeePayment(2, 1, "Ethan Miller", "Grade 10", "Admission", 500.0, 500.0, "Paid", "2026-06-15", "REC-8112"))
            schoolDao.insertFeePayment(FeePayment(3, 1, "Ethan Miller", "Grade 10", "Transport", 150.0, 0.0, "Pending", "", ""))
            schoolDao.insertFeePayment(FeePayment(4, 2, "Olivia Taylor", "Grade 10", "Tuition", 1200.0, 1200.0, "Paid", "2026-07-03", "REC-8850"))

            // Seed Bus Routes
            schoolDao.insertBusRoute(BusRoute(1, "North Sector & Plaza", "Robert Miller", "BUS-9921", "+1 (555) 9192"))
            schoolDao.insertBusRoute(BusRoute(2, "South Valley & Greens", "Thomas Wayne", "BUS-4412", "+1 (555) 9012"))

            // Seed Attendance
            schoolDao.insertAttendance(Attendance(1, "2026-07-10", 1, "Ethan Miller", "Grade 10", "Present", "On time"))
            schoolDao.insertAttendance(Attendance(2, "2026-07-10", 2, "Olivia Taylor", "Grade 10", "Present", "On time"))
            schoolDao.insertAttendance(Attendance(3, "2026-07-10", 3, "Noah Garcia", "Grade 10", "Absent", "Sick leave"))
            schoolDao.insertAttendance(Attendance(4, "2026-07-09", 1, "Ethan Miller", "Grade 10", "Present", ""))
            schoolDao.insertAttendance(Attendance(5, "2026-07-09", 2, "Olivia Taylor", "Grade 10", "Present", ""))
        }
    }
}
