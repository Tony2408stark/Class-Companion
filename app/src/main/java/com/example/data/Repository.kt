package com.example.data

import kotlinx.coroutines.flow.Flow

class Repository(private val appDao: AppDao) {
    // --- Subjects ---
    val allSubjects: Flow<List<SubjectEntity>> = appDao.getAllSubjects()

    suspend fun getSubjectById(id: Int): SubjectEntity? = appDao.getSubjectById(id)

    suspend fun insertSubject(subject: SubjectEntity): Long = appDao.insertSubject(subject)

    suspend fun updateSubject(subject: SubjectEntity) = appDao.updateSubject(subject)

    suspend fun deleteSubjectById(id: Int) = appDao.deleteSubjectById(id)

    // --- Timetables ---
    val allTimetables: Flow<List<TimetableEntity>> = appDao.getAllTimetables()

    suspend fun insertTimetable(timetable: TimetableEntity) = appDao.insertTimetable(timetable)

    suspend fun updateTimetable(timetable: TimetableEntity) = appDao.updateTimetable(timetable)

    suspend fun deleteTimetableById(id: Int) = appDao.deleteTimetableById(id)

    suspend fun clearTimetable() = appDao.clearTimetable()

    // --- Reminders ---
    val allReminders: Flow<List<ReminderEntity>> = appDao.getAllReminders()

    suspend fun insertReminder(reminder: ReminderEntity) = appDao.insertReminder(reminder)

    suspend fun updateReminder(reminder: ReminderEntity) = appDao.updateReminder(reminder)

    suspend fun deleteReminderById(id: Int) = appDao.deleteReminderById(id)

    // --- Chats ---
    fun getChatsForSubject(subjectId: Int): Flow<List<AIChatEntity>> = appDao.getChatsForSubject(subjectId)

    suspend fun insertChat(chat: AIChatEntity) = appDao.insertChat(chat)

    suspend fun clearChatForSubject(subjectId: Int) = appDao.clearChatForSubject(subjectId)

    // --- Media ---
    val allMedia: Flow<List<LectureMediaEntity>> = appDao.getAllMedia()

    suspend fun insertMedia(media: LectureMediaEntity) = appDao.insertMedia(media)

    suspend fun deleteMediaById(id: Int) = appDao.deleteMediaById(id)

    // --- Announcements ---
    val allAnnouncements: Flow<List<QuickAnnounceEntity>> = appDao.getAllAnnouncements()

    suspend fun insertAnnouncement(announce: QuickAnnounceEntity) = appDao.insertAnnouncement(announce)

    suspend fun deleteAnnouncementById(id: Int) = appDao.deleteAnnouncementById(id)

    // --- Attendance ---
    val allAttendance: Flow<List<AttendanceEntity>> = appDao.getAllAttendance()

    suspend fun insertAttendance(attendance: AttendanceEntity) = appDao.insertAttendance(attendance)

    suspend fun updateAttendance(attendance: AttendanceEntity) = appDao.updateAttendance(attendance)
}
