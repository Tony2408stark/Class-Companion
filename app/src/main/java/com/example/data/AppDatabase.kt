package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        SubjectEntity::class,
        TimetableEntity::class,
        ReminderEntity::class,
        AIChatEntity::class,
        LectureMediaEntity::class,
        QuickAnnounceEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "college_academic_os_db"
                )
                    .addCallback(DatabaseCallback(context))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val context: Context
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            // Populate database with rich default items using a coroutine
            val database = getDatabase(context)
            val dao = database.appDao()
            CoroutineScope(Dispatchers.IO).launch {
                // Populate default subjects
                val s1 = dao.insertSubject(SubjectEntity(
                    code = "EC304", name = "Signals & Systems", staffName = "Dr. Robert Chen", colorHex = "#00F3FF", targetSyllabusProg = 75, examMarks = 85, credits = 4, isWeakSubject = false
                )).toInt()

                val s2 = dao.insertSubject(SubjectEntity(
                    code = "EE201", name = "Circuit Analysis", staffName = "Prof. Linda Vance", colorHex = "#BB86FC", targetSyllabusProg = 65, examMarks = 72, credits = 3, isWeakSubject = true
                )).toInt()

                val s3 = dao.insertSubject(SubjectEntity(
                    code = "MA301", name = "Applied Mathematics", staffName = "Dr. Alan Turing", colorHex = "#FF007F", targetSyllabusProg = 80, examMarks = null, credits = 4, isWeakSubject = false
                )).toInt()

                val s4 = dao.insertSubject(SubjectEntity(
                    code = "CS203", name = "Digital Electronics & HDL", staffName = "Prof. Grace Hopper", colorHex = "#39FF14", targetSyllabusProg = 50, examMarks = null, credits = 3, isWeakSubject = false
                )).toInt()

                val s5 = dao.insertSubject(SubjectEntity(
                    code = "PH101", name = "Spars Engineering Physics", staffName = "Dr. Marie Curie", colorHex = "#FFDD00", targetSyllabusProg = 90, examMarks = 95, credits = 2, isWeakSubject = false
                )).toInt()

                // Populate default timetable slots (e.g., 1 = Monday ... 5 = Friday)
                // Let's create realistic schedules!
                // Monday: Applied Mathematics (9:00 - 10:00), Circuit Analysis (10:15 - 11:15), Digital Electronics Lab (11:30 - 13:30)
                dao.insertTimetable(TimetableEntity(
                    subjectId = s3, dayOfWeek = 1, startTimeMinutes = 540, endTimeMinutes = 600, classType = "Theory", roomNumber = "Math Hall 1A"
                ))
                dao.insertTimetable(TimetableEntity(
                    subjectId = s2, dayOfWeek = 1, startTimeMinutes = 615, endTimeMinutes = 675, classType = "Theory", roomNumber = "Lecture Complex 402"
                ))
                dao.insertTimetable(TimetableEntity(
                    subjectId = s4, dayOfWeek = 1, startTimeMinutes = 690, endTimeMinutes = 810, classType = "Lab Session", roomNumber = "Digital Hardware Lab"
                ))

                // Tuesday: Signals & Systems (9:00 - 10:00), Systems Lab (10:15 - 12:15)
                dao.insertTimetable(TimetableEntity(
                    subjectId = s1, dayOfWeek = 2, startTimeMinutes = 540, endTimeMinutes = 600, classType = "Theory", roomNumber = "Telecom Wing 303"
                ))
                dao.insertTimetable(TimetableEntity(
                    subjectId = s1, dayOfWeek = 2, startTimeMinutes = 615, endTimeMinutes = 735, classType = "Lab Session", roomNumber = "DSP Lab B"
                ))

                // Wednesday: Circuit Analysis (9:00 - 10:00), Applied Mathematics (10:15 - 11:15)
                dao.insertTimetable(TimetableEntity(
                    subjectId = s2, dayOfWeek = 3, startTimeMinutes = 540, endTimeMinutes = 600, classType = "Theory", roomNumber = "Lecture Complex 402"
                ))
                dao.insertTimetable(TimetableEntity(
                    subjectId = s3, dayOfWeek = 3, startTimeMinutes = 615, endTimeMinutes = 675, classType = "Theory", roomNumber = "Math Hall 1A"
                ))

                // Thursday: Engineering Physics (10:00 - 11:00), Signals & Systems (11:15 - 12:15)
                dao.insertTimetable(TimetableEntity(
                    subjectId = s5, dayOfWeek = 4, startTimeMinutes = 600, endTimeMinutes = 660, classType = "Theory", roomNumber = "Physics Room 102"
                ))
                dao.insertTimetable(TimetableEntity(
                    subjectId = s1, dayOfWeek = 4, startTimeMinutes = 675, endTimeMinutes = 735, classType = "Theory", roomNumber = "Telecom Wing 303"
                ))

                // Friday - Weekly Test & Seminar Sessions (9:30 - 11:30)
                dao.insertTimetable(TimetableEntity(
                    subjectId = s2, dayOfWeek = 5, startTimeMinutes = 570, endTimeMinutes = 690, classType = "Seminar", roomNumber = "Department Seminar Room"
                ))

                // Populate some early academic reminders
                val now = System.currentTimeMillis()
                val oneDay = 24 * 60 * 60 * 1000L
                dao.insertReminder(ReminderEntity(
                    subjectId = s2, title = "Mesh Analysis Homework", description = "Complete problems 4.1 to 4.5 in Section B.", dueDate = now + oneDay, reminderType = "Homework", bringCollegeItems = "Scientific Calculator, Grid Notebook", urgencyLevel = 2, notifyBeforeMinutes = 45
                ))

                dao.insertReminder(ReminderEntity(
                    subjectId = s1, title = "Signals & Systems Term Paper", description = "Submit a brief 3-page overview of Fourier Transforms.", dueDate = now + 4 * oneDay, reminderType = "Assignment", bringCollegeItems = "Printed Cover Page, ID Card", urgencyLevel = 3, notifyBeforeMinutes = 60
                ))

                dao.insertReminder(ReminderEntity(
                    subjectId = s4, title = "Digital Logic VHDL Code Demo", description = "Verilog simulator validation of binary counters.", dueDate = now + 6 * oneDay, reminderType = "Lab Submission", bringCollegeItems = "VHDL Test Bench File, Special USB Module", urgencyLevel = 1, notifyBeforeMinutes = 15
                ))

                dao.insertReminder(ReminderEntity(
                    subjectId = s3, title = "Engineering Calculus Exam", description = "Syllabus covers triple integrals and Laplace curves.", dueDate = now + 12 * oneDay, reminderType = "Exam", bringCollegeItems = "Hall Ticket, Writing Clipboard, Dual Calculators", urgencyLevel = 3, notifyBeforeMinutes = 120
                ))

                // Seed some fast academic notifications/updates
                dao.insertAnnouncement(QuickAnnounceEntity(
                    contentText = "Signals Lab rescheduled tomorrow to DSP Lab B.", tag = "Timetable"
                ))
                dao.insertAnnouncement(QuickAnnounceEntity(
                    contentText = "Bring scientific calculator for Circuit Analysis quiz this Friday.", tag = "General"
                ))
            }
        }
    }
}
