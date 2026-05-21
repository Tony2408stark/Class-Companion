package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = Repository(database.appDao())

    // --- Dynamic Time & Simulation Clock State ---
    // Allow simulating days (1 = Mon ... 7 = Sun) and hour/minutes to demonstrate transitions at any time.
    val isSimulationActive = MutableStateFlow(true)
    val simulatedDayOfWeek = MutableStateFlow(1) // Monday
    val simulatedTimeMinutes = MutableStateFlow(555) // 09:15 AM (540 + 15)

    // Current real-world calendar values for backup
    private val _realTimeMinutes = MutableStateFlow(getRealMinuteOfDay())
    private val _realDayOfWeek = MutableStateFlow(getRealDayOfWeek())

    // Combined current time state
    val currentDayOfWeek = combine(isSimulationActive, simulatedDayOfWeek, _realDayOfWeek) { sim, simDay, realDay ->
        if (sim) simDay else realDay
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    val currentTimeMinutes = combine(isSimulationActive, simulatedTimeMinutes, _realTimeMinutes) { sim, simMin, realMin ->
        if (sim) simMin else realMin
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 555)

    // --- Core Data Flows ---
    val subjects = repository.allSubjects.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val timetables = repository.allTimetables.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val reminders = repository.allReminders.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val mediaVault = repository.allMedia.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val announcements = repository.allAnnouncements.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- Timetable Dynamic Prioritizer Output State ---
    // Represents calculated active and upcoming college classes
    data class PriorityClassState(
        val activeClass: TimetableEntity? = null,
        val activeSubject: SubjectEntity? = null,
        val activeRemainingMin: Int = 0,
        val nextClass: TimetableEntity? = null,
        val nextSubject: SubjectEntity? = null,
        val nextStartsInMin: Int = 0,
        val highPriorityOnMainCard: Boolean = true, // True = Current, False = Next (Close to ending state transition!)
        val timeLabel: String = ""
    )

    val priorityClassState = combine(
        subjects,
        timetables,
        currentDayOfWeek,
        currentTimeMinutes
    ) { subList, timeList, day, timeMin ->
        if (subList.isEmpty() || timeList.isEmpty()) {
            return@combine PriorityClassState()
        }

        val todayClasses = timeList.filter { it.dayOfWeek == day && !it.isHoliday }.sortedBy { it.startTimeMinutes }
        
        // Find if there's any active class right now
        val active = todayClasses.firstOrNull { timeMin in it.startTimeMinutes until it.endTimeMinutes }
        
        // Find next class today
        val next = todayClasses.firstOrNull { it.startTimeMinutes > timeMin }
            ?: timeList.filter { it.dayOfWeek == (day % 7) + 1 && !it.isHoliday }.minByOrNull { it.startTimeMinutes } // Fallback to tomorrow first class

        val activeSub = active?.let { act -> subList.firstOrNull { it.subjectId == act.subjectId } }
        val nextSub = next?.let { nxt -> subList.firstOrNull { it.subjectId == nxt.subjectId } }

        val remaining = active?.let { it.endTimeMinutes - timeMin } ?: 0
        
        val startsIn = next?.let {
            if (it.dayOfWeek == day) {
                it.startTimeMinutes - timeMin
            } else {
                it.startTimeMinutes + (1444 - timeMin) // Roughly tomorrow
            }
        } ?: 0

        // Transition Logic: Close to ending (remaining <= 15 min), flip priority!
        val isCloseToEnding = active != null && remaining <= 15
        
        // Determine what is displayed on the main High-Priority Card and what's on the Ticker
        val highPriorityOnMain = !isCloseToEnding

        PriorityClassState(
            activeClass = active,
            activeSubject = activeSub,
            activeRemainingMin = remaining,
            nextClass = next,
            nextSubject = nextSub,
            nextStartsInMin = startsIn,
            highPriorityOnMainCard = highPriorityOnMain,
            timeLabel = formatMinutesToTime(timeMin)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PriorityClassState())

    // --- Bring to College Automated Checklist state ---
    val bringChecklist = combine(
        priorityClassState,
        reminders,
        currentTimeMinutes
    ) { priority, reminderList, _ ->
        val itemsSet = mutableSetOf<String>()
        
        // 1. Items needed for the running class e.g. Lab requirements
        priority.activeClass?.let { cls ->
            if (cls.classType.contains("Lab", ignoreCase = true)) {
                itemsSet.add("Lab Record Notebook")
                itemsSet.add("Special Experiment Guide")
            }
        }
        
        // 2. Items needed for the next upcoming class
        priority.nextClass?.let { cls ->
            if (cls.classType.contains("Lab", ignoreCase = true)) {
                itemsSet.add("Lab Equipment / Component kit")
                itemsSet.add("USB Flash Drive")
            }
        }

        // 3. Outstanding assignments / reminder bring checklist
        reminderList.filter { !it.isCompleted }.forEach { rem ->
            if (rem.bringCollegeItems.isNotEmpty()) {
                rem.bringCollegeItems.split(",").forEach {
                    val trimmed = it.trim()
                    if (trimmed.isNotEmpty()) itemsSet.add(trimmed)
                }
            }
        }

        // Ensure basic standard tools are included
        if (itemsSet.isEmpty()) {
            itemsSet.addAll(listOf("College ID Card", "Scientific Calculator FX-991EX", "Reference Notebook"))
        }

        itemsSet.toList().map { BringItem(name = it, isChecked = false) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Simple checklist check state holder to avoid resetting lists on update
    data class BringItem(val name: String, val isChecked: Boolean)
    private val _checkedBringItems = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val resolvedChecklist = combine(bringChecklist, _checkedBringItems) { initialList, checkedMap ->
        initialList.map { item ->
            item.copy(isChecked = checkedMap[item.name] ?: false)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun toggleCheckItem(name: String, checked: Boolean) {
        val currentMap = _checkedBringItems.value.toMutableMap()
        currentMap[name] = checked
        _checkedBringItems.value = currentMap
    }

    // --- AI Academic Assistant State ---
    val selectedAISubject = MutableStateFlow<SubjectEntity?>(null)
    val aiResponseGenerating = MutableStateFlow(false)
    val lastAIResponseText = MutableStateFlow("")

    val subjectAIChatHistory: StateFlow<List<AIChatEntity>> = selectedAISubject
        .flatMapLatest { subject ->
            if (subject != null) {
                repository.getChatsForSubject(subject.subjectId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun sendMessageToAI(text: String) {
        val sSubject = selectedAISubject.value ?: return
        if (text.trim().isEmpty()) return

        viewModelScope.launch {
            val userMsg = AIChatEntity(
                subjectId = sSubject.subjectId,
                role = "user",
                messageText = text,
                timestamp = System.currentTimeMillis()
            )
            repository.insertChat(userMsg)
            
            aiResponseGenerating.value = true
            
            // Get conversation history to send to Gemini (limit to last 10 messages for speed)
            val history = subjectAIChatHistory.value.takeLast(10)
            
            val responseText = GeminiService.generateAcademicResponse(
                subjectName = "${sSubject.code} ${sSubject.name}",
                contextHistory = history,
                userMessage = text
            )

            val modelMsg = AIChatEntity(
                subjectId = sSubject.subjectId,
                role = "model",
                messageText = responseText,
                timestamp = System.currentTimeMillis()
            )
            repository.insertChat(modelMsg)
            aiResponseGenerating.value = false
        }
    }

    fun clearSubjectChatHistory() {
        val sSubject = selectedAISubject.value ?: return
        viewModelScope.launch {
            repository.clearChatForSubject(sSubject.subjectId)
        }
    }

    // --- Media Vault Interactions ---
    val mediaSearchQuery = MutableStateFlow("")
    val mediaTagFilter = MutableStateFlow("All")

    val filteredMedia = combine(mediaVault, mediaSearchQuery, mediaTagFilter, subjects) { list, query, tag, subs ->
        list.filter { item ->
            val matchQuery = query.isEmpty() || item.note.contains(query, ignoreCase = true) || item.tag.contains(query, ignoreCase = true)
            val matchTag = tag == "All" || item.mediaType.equals(tag, ignoreCase = true)
            matchQuery && matchTag
        }.map { item ->
            // Pair subject color & code for rich visual cues in the collection
            val sub = subs.firstOrNull { it.subjectId == item.subjectId }
            mediaItemWithDetails(item, sub)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    data class mediaItemWithDetails(
        val media: LectureMediaEntity,
        val subject: SubjectEntity?
    )

    fun saveMediaToVault(subjectId: Int, mediaType: String, filePath: String, tag: String, note: String, durationSec: Int = 0) {
        viewModelScope.launch {
            repository.insertMedia(
                LectureMediaEntity(
                    subjectId = subjectId,
                    mediaType = mediaType,
                    filePath = filePath,
                    tag = tag,
                    note = note,
                    recordingDurationSec = durationSec
                )
            )
        }
    }

    fun deleteMedia(id: Int) {
        viewModelScope.launch {
            repository.deleteMediaById(id)
        }
    }

    // --- Reminders CRUD ---
    fun insertNewReminder(
        subjectId: Int?,
        title: String,
        description: String,
        dueDate: Long,
        type: String,
        bringItems: String,
        urgency: Int
    ) {
        viewModelScope.launch {
            repository.insertReminder(
                ReminderEntity(
                    subjectId = subjectId,
                    title = title,
                    description = description,
                    dueDate = dueDate,
                    reminderType = type,
                    bringCollegeItems = bringItems,
                    urgencyLevel = urgency
                )
            )
        }
    }

    fun toggleReminderCompleted(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.updateReminder(reminder.copy(isCompleted = !reminder.isCompleted))
        }
    }

    fun deleteReminder(id: Int) {
        viewModelScope.launch {
            repository.deleteReminderById(id)
        }
    }

    // --- Announcements CRUD ---
    fun insertQuickAnnouncement(text: String, tag: String) {
        viewModelScope.launch {
            repository.insertAnnouncement(
                QuickAnnounceEntity(contentText = text, tag = tag)
            )
        }
    }

    fun deleteAnnouncement(id: Int) {
        viewModelScope.launch {
            repository.deleteAnnouncementById(id)
        }
    }

    // --- Subjects syllabus & score counters ---
    fun updateSubjectSyllabus(subject: SubjectEntity, progress: Int) {
        viewModelScope.launch {
            repository.updateSubject(subject.copy(targetSyllabusProg = progress))
        }
    }

    fun updateSubjectMarks(subject: SubjectEntity, marks: Int?) {
        viewModelScope.launch {
            repository.updateSubject(subject.copy(examMarks = marks))
        }
    }

    fun insertCustomSubject(code: String, name: String, staff: String, color: String, credits: Int) {
        viewModelScope.launch {
            repository.insertSubject(
                SubjectEntity(
                    code = code,
                    name = name,
                    staffName = staff,
                    colorHex = color,
                    credits = credits
                )
            )
        }
    }

    fun deleteSubject(id: Int) {
        viewModelScope.launch {
            repository.deleteSubjectById(id)
        }
    }

    // --- Helpers / Utils ---
    private fun getRealMinuteOfDay(): Int {
        val calendar = Calendar.getInstance()
        return calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
    }

    private fun getRealDayOfWeek(): Int {
        val calendar = Calendar.getInstance()
        val raw = calendar.get(Calendar.DAY_OF_WEEK)
        // Convert Sun=1, Mon=2 ... Sat=7 to Kotlin Day: Mon=1 ... Sun=7
        return when (raw) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }
    }

    private fun formatMinutesToTime(minutes: Int): String {
        val hrs = minutes / 60
        val mins = minutes % 60
        val ampm = if (hrs >= 12) "PM" else "AM"
        val displayHrs = when {
            hrs == 0 -> 12
            hrs > 12 -> hrs - 12
            else -> hrs
        }
        return String.format("%02d:%02d %s", displayHrs, mins, ampm)
    }
}
