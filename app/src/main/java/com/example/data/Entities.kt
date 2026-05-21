package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val subjectId: Int = 0,
    val code: String,
    val name: String,
    val staffName: String,
    val colorHex: String, // Neon codes: e.g., #00F3FF (Cyan), #BB86FC (Purple), etc.
    val targetSyllabusProg: Int = 0, // Percentage 0 - 100
    val examMarks: Int? = null, // Set to score, e.g., 85
    val credits: Int = 3,
    val isWeakSubject: Boolean = false
)

@Entity(tableName = "timetable")
data class TimetableEntity(
    @PrimaryKey(autoGenerate = true) val timetableId: Int = 0,
    val subjectId: Int, // Foreign key linking to SubjectEntity
    val dayOfWeek: Int, // 1 = Monday, 2 = Tuesday ... 7 = Sunday
    val startTimeMinutes: Int, // e.g., 540 = 9:00 AM
    val endTimeMinutes: Int, // e.g., 600 = 10:00 AM
    val classType: String, // "Theory", "Lab Session", "Seminar"
    val roomNumber: String,
    val isCancelled: Boolean = false,
    val isModifiedTemporarily: Boolean = false,
    val isHoliday: Boolean = false,
    val customNotes: String? = null
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val reminderId: Int = 0,
    val subjectId: Int?, // Optional link to Subject
    val title: String,
    val description: String,
    val dueDate: Long, // Epoch timestamp in MS
    val reminderType: String, // "Assignment", "Project", "Exam", "Lab Submission", "Viva", "Homework"
    val bringCollegeItems: String, // Comma-separated list like "Printed Documents, Calculator, Lab Coat"
    val isCompleted: Boolean = false,
    val urgencyLevel: Int = 1, // 1 = Low, 2 = Medium, 3 = Critical
    val notifyBeforeMinutes: Int = 30, // Custom notification timing
    val isRepeatingWeekly: Boolean = false
)

@Entity(tableName = "ai_chats")
data class AIChatEntity(
    @PrimaryKey(autoGenerate = true) val chatId: Int = 0,
    val subjectId: Int, // Context memory per subject
    val role: String, // "user" or "model"
    val messageText: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "lecture_media")
data class LectureMediaEntity(
    @PrimaryKey(autoGenerate = true) val mediaId: Int = 0,
    val subjectId: Int,
    val mediaType: String, // "audio", "photo", "video"
    val filePath: String, // In structured device folder or mock identifier
    val tag: String = "General",
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val recordingDurationSec: Int = 0
)

@Entity(tableName = "quick_announcements")
data class QuickAnnounceEntity(
    @PrimaryKey(autoGenerate = true) val announceId: Int = 0,
    val contentText: String,
    val tag: String, // "Timetable", "Assignment", "Marks", "General"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "attendance")
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val attendanceId: Int = 0,
    val timetableId: Int,
    val subjectId: Int,
    val dateEpochDay: Long, // e.g. LocalDate.toEpochDay()
    val isPresent: Boolean
)
