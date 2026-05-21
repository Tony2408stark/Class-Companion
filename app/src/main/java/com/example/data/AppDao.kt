package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // --- Subjects ---
    @Query("SELECT * FROM subjects")
    fun getAllSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects WHERE subjectId = :subjectId")
    suspend fun getSubjectById(subjectId: Int): SubjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: SubjectEntity): Long

    @Update
    suspend fun updateSubject(subject: SubjectEntity)

    @Query("DELETE FROM subjects WHERE subjectId = :subjectId")
    suspend fun deleteSubjectById(subjectId: Int)

    // --- Timetables ---
    @Query("SELECT * FROM timetable")
    fun getAllTimetables(): Flow<List<TimetableEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetable(timetable: TimetableEntity)

    @Update
    suspend fun updateTimetable(timetable: TimetableEntity)

    @Query("DELETE FROM timetable WHERE timetableId = :id")
    suspend fun deleteTimetableById(id: Int)

    @Query("DELETE FROM timetable")
    suspend fun clearTimetable()

    // --- Reminders & Bring-To-College ---
    @Query("SELECT * FROM reminders ORDER BY dueDate ASC")
    fun getAllReminders(): Flow<List<ReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity)

    @Update
    suspend fun updateReminder(reminder: ReminderEntity)

    @Query("DELETE FROM reminders WHERE reminderId = :id")
    suspend fun deleteReminderById(id: Int)

    // --- AI Chat History ---
    @Query("SELECT * FROM ai_chats WHERE subjectId = :subjectId ORDER BY timestamp ASC")
    fun getChatsForSubject(subjectId: Int): Flow<List<AIChatEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChat(chat: AIChatEntity)

    @Query("DELETE FROM ai_chats WHERE subjectId = :subjectId")
    suspend fun clearChatForSubject(subjectId: Int)

    // --- Lecture Captured Media ---
    @Query("SELECT * FROM lecture_media ORDER BY timestamp DESC")
    fun getAllMedia(): Flow<List<LectureMediaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(media: LectureMediaEntity)

    @Query("DELETE FROM lecture_media WHERE mediaId = :id")
    suspend fun deleteMediaById(id: Int)

    // --- Quick Announcements ---
    @Query("SELECT * FROM quick_announcements ORDER BY timestamp DESC")
    fun getAllAnnouncements(): Flow<List<QuickAnnounceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(announce: QuickAnnounceEntity)

    @Query("DELETE FROM quick_announcements WHERE announceId = :id")
    suspend fun deleteAnnouncementById(id: Int)

    // --- Attendance ---
    @Query("SELECT * FROM attendance")
    fun getAllAttendance(): Flow<List<AttendanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: AttendanceEntity)

    @Update
    suspend fun updateAttendance(attendance: AttendanceEntity)
}
