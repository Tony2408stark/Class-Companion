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

    init {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                prepopulateDatabaseIfEmpty()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // --- Dynamic Time & Simulation Clock State ---
    // Allow simulating days (1 = Mon ... 7 = Sun) and hour/minutes to demonstrate transitions at any time.
    val isSimulationActive = MutableStateFlow(false)
    val simulatedDayOfWeek = MutableStateFlow(1) // Monday
    val simulatedTimeMinutes = MutableStateFlow(555) // 09:15 AM (540 + 15)

    // --- UI Preferences ---
    val tabLayoutMode = MutableStateFlow("BOTTOM") // "BOTTOM" or "PILL" or "RAIL"
    val studentWebPortalLink = MutableStateFlow("")
    val githubRepoLink = MutableStateFlow("")
    val userLinkedInLink = MutableStateFlow("")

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

    val attendanceRecords = repository.allAttendance.stateIn(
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

    fun toggleAttendance(timetableId: Int, subjectId: Int, dateEpochDay: Long, isPresent: Boolean) {
        viewModelScope.launch {
            val records = repository.allAttendance.first()
            val existing = records.find { it.timetableId == timetableId && it.dateEpochDay == dateEpochDay }
            if (existing != null) {
                repository.updateAttendance(existing.copy(isPresent = isPresent))
            } else {
                repository.insertAttendance(AttendanceEntity(
                    timetableId = timetableId,
                    subjectId = subjectId,
                    dateEpochDay = dateEpochDay,
                    isPresent = isPresent
                ))
            }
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

    fun updateSubjectDetails(subjectId: Int, code: String, name: String, staffName: String, credits: Int, colorHex: String, isWeak: Boolean) {
        viewModelScope.launch {
            val existing = repository.getSubjectById(subjectId)
            if (existing != null) {
                repository.updateSubject(
                    existing.copy(
                        code = code,
                        name = name,
                        staffName = staffName,
                        credits = credits,
                        colorHex = colorHex,
                        isWeakSubject = isWeak
                    )
                )
            }
        }
    }

    fun insertClass(
        code: String,
        name: String,
        staffName: String,
        colorHex: String,
        credits: Int,
        dayOfWeek: Int,
        startTimeMinutes: Int,
        endTimeMinutes: Int,
        classType: String,
        roomNumber: String
    ) {
        viewModelScope.launch {
            val existingList = repository.allSubjects.first()
            val existing = existingList.find { it.code.trim().equals(code.trim(), ignoreCase = true) }
            val subjectId = if (existing != null) {
                repository.updateSubject(
                    existing.copy(
                        name = name,
                        staffName = staffName,
                        colorHex = if (colorHex.isNotEmpty()) colorHex else existing.colorHex,
                        credits = credits
                    )
                )
                existing.subjectId
            } else {
                repository.insertSubject(
                    SubjectEntity(
                        code = code,
                        name = name,
                        staffName = staffName,
                        colorHex = if (colorHex.isNotEmpty()) colorHex else "#22D3EE",
                        credits = credits
                    )
                ).toInt()
            }

            repository.insertTimetable(
                TimetableEntity(
                    subjectId = subjectId,
                    dayOfWeek = dayOfWeek,
                    startTimeMinutes = startTimeMinutes,
                    endTimeMinutes = endTimeMinutes,
                    classType = classType,
                    roomNumber = roomNumber
                )
            )
        }
    }

    fun deleteTimetableSlot(id: Int) {
        viewModelScope.launch {
            repository.deleteTimetableById(id)
        }
    }

    // AI Parser States
    val aiTimetableParsingState = MutableStateFlow<String?>(null)
    val aiExamParsingState = MutableStateFlow<String?>(null)

    fun parseTranscriptImage(base64Image: String, onFinished: (List<String>, List<String>) -> Unit) {
        viewModelScope.launch {
            try {
                val apiKey = com.example.BuildConfig.GEMINI_API_KEY
                if (apiKey == "MY_GEMINI_API_KEY" || apiKey.isEmpty()) {
                     onFinished(emptyList(), emptyList())
                     return@launch
                }
                
                val prompt = """
                    Analyze this uploaded academic transcript or mark sheet. Extract every subject's grade and its corresponding credit value.
                    Respond ONLY with a raw JSON array of objects, no markdown formatting.
                    [
                      {
                        "grade": "String (e.g. A+, O, B, S)",
                        "credits": "String (e.g. 3, 4)"
                      }
                    ]
                """.trimIndent()
                
                val request = com.example.data.GenerateContentRequest(
                    contents = listOf(
                        com.example.data.Content(
                            parts = listOf(
                                com.example.data.Part(text = prompt),
                                com.example.data.Part(
                                    inlineData = com.example.data.InlineData(
                                        mimeType = "image/jpeg",
                                        data = base64Image
                                    )
                                )
                            )
                        )
                    )
                )

                val apiResponse = com.example.data.RetrofitClient.service.generateContent(apiKey, request)
                val response = apiResponse.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: throw Exception("Empty AI output.")
                
                var jsonText = response.trim()
                if (jsonText.startsWith("```json")) jsonText = jsonText.removePrefix("```json")
                if (jsonText.endsWith("```")) jsonText = jsonText.removeSuffix("```")
                
                val jsonArray = org.json.JSONArray(jsonText)
                val gradesList = mutableListOf<String>()
                val creditsList = mutableListOf<String>()
                
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    gradesList.add(obj.optString("grade", ""))
                    creditsList.add(obj.optString("credits", "3"))
                }
                
                onFinished(gradesList, creditsList)
            } catch (e: Exception) {
                e.printStackTrace()
                onFinished(emptyList(), emptyList())
            }
        }
    }

    fun importExamTimetable(base64Image: String, onFinished: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            aiExamParsingState.value = "parsing"
            try {
                val apiKey = com.example.BuildConfig.GEMINI_API_KEY
                if (apiKey == "MY_GEMINI_API_KEY" || apiKey.isEmpty()) {
                     throw Exception("API Key pending configuration in Secrets panel.")
                }

                val prompt = """
                    Analyze this uploaded exam timetable document. Extract every exam or deadline date for subjects.
                    Respond ONLY with a raw JSON array of objects, no markdown formatting.
                    [
                      {
                        "title": "String (e.g. End Semester Exam)",
                        "subjectCode": "String (e.g. EC402, optional)",
                        "description": "String (e.g. Details about chapters or weightage)",
                        "dueTimestamp": 1690000000000 
                      }
                    ]
                    Make sure dueTimestamp is a Long representing epoch MS of the exam date.
                """.trimIndent()

                val request = com.example.data.GenerateContentRequest(
                    contents = listOf(
                        com.example.data.Content(
                            parts = listOf(
                                com.example.data.Part(text = prompt),
                                com.example.data.Part(inlineData = com.example.data.InlineData(mimeType = "image/jpeg", data = base64Image))
                            )
                        )
                    )
                )

                val apiResponse = com.example.data.RetrofitClient.service.generateContent(apiKey, request)
                val response = apiResponse.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: throw Exception("Empty AI output.")

                var jsonText = response.trim()
                if (jsonText.startsWith("```json")) jsonText = jsonText.removePrefix("```json")
                if (jsonText.endsWith("```")) jsonText = jsonText.removeSuffix("```")
                jsonText = jsonText.trim()

                val jsonArray = org.json.JSONArray(jsonText)
                if (jsonArray.length() == 0) throw Exception("No exams found in image content.")

                val currentSubjects = repository.allSubjects.first()

                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val title = obj.optString("title", "Exam Notification")
                    val subjectCode = obj.optString("subjectCode", "")
                    val description = obj.optString("description", "Imported exam.")
                    val dueTimestamp = obj.optLong("dueTimestamp", System.currentTimeMillis() + 86400000)

                    val sub = currentSubjects.find { it.code.equals(subjectCode, true) || it.name.contains(subjectCode, true) }

                    repository.insertReminder(
                        ReminderEntity(
                            subjectId = sub?.subjectId,
                            title = title,
                            description = description,
                            dueDate = dueTimestamp,
                            reminderType = "Exam",
                            bringCollegeItems = "ID Card, Exam Board, Pens",
                            isCompleted = false,
                            urgencyLevel = 3,
                            notifyBeforeMinutes = 60 * 24 * 7 // 1 week
                        )
                    )
                }

                aiExamParsingState.value = "success"
                onFinished(true, "Parsed ${jsonArray.length()} exams into Planner!")
            } catch (e: Exception) {
                e.printStackTrace()
                aiExamParsingState.value = "error: ${e.message}"
                onFinished(false, e.localizedMessage ?: "Network/Parsing Error")
            }
        }
    }

    fun importImageTimetable(base64Image: String, onFinished: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            aiTimetableParsingState.value = "parsing"
            try {
                val response = GeminiService.recognizeTimetableFromImage(base64Image)
                
                // Clean the response if it has ```json headers
                var jsonText = response.trim()
                if (jsonText.startsWith("```json")) {
                    jsonText = jsonText.removePrefix("```json")
                }
                if (jsonText.endsWith("```")) {
                    jsonText = jsonText.removeSuffix("```")
                }
                jsonText = jsonText.trim()

                val jsonArray = org.json.JSONArray(jsonText)
                if (jsonArray.length() == 0) {
                    throw Exception("No classes identified in the timetable.")
                }

                // First clear existing timetable if successfully parsed
                repository.clearTimetable()

                // Parse and insert subjects & timetable slots
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val code = obj.optString("code", "SUB_${i}")
                    val name = obj.optString("name", "Class ${i}")
                    val staffName = obj.optString("staffName", "Professor")
                    val credits = obj.optInt("credits", 3)
                    val dayOfWeek = obj.optInt("dayOfWeek", 1)
                    val startTimeMinutes = obj.optInt("startTimeMinutes", 540)
                    val endTimeMinutes = obj.optInt("endTimeMinutes", 600)
                    val classType = obj.optString("classType", "Theory")
                    val roomNumber = obj.optString("roomNumber", "TBD")

                    // Check if subject exists or insert new
                    val existing = repository.allSubjects.first().find { it.code.equals(code, ignoreCase = true) || it.name.equals(name, ignoreCase = true) }
                    val subjectId = if (existing != null) {
                        existing.subjectId
                    } else {
                        repository.insertSubject(
                            SubjectEntity(
                                code = code,
                                name = name,
                                staffName = staffName,
                                colorHex = getRandomNeonColorHex(i),
                                credits = credits
                            )
                        ).toInt()
                    }

                    // Insert timetable slot
                    repository.insertTimetable(
                        TimetableEntity(
                            subjectId = subjectId,
                            dayOfWeek = dayOfWeek,
                            startTimeMinutes = startTimeMinutes,
                            endTimeMinutes = endTimeMinutes,
                            classType = classType,
                            roomNumber = roomNumber
                        )
                    )
                }

                aiTimetableParsingState.value = "success"
                onFinished(true, "Timetable parsed and ${jsonArray.length()} classes successfully imported.")
            } catch (e: Exception) {
                e.printStackTrace()
                val errMsg = e.localizedMessage ?: "Parsing failure. Check format or connection."
                aiTimetableParsingState.value = errMsg
                onFinished(false, errMsg)
            }
        }
    }

    private fun getRandomNeonColorHex(index: Int): String {
        val colors = listOf("#22D3EE", "#9333EA", "#EC4899", "#10B981", "#F59E0B", "#F43F5E", "#84CC16", "#06B6D4")
        return colors[index % colors.size]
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

    private suspend fun prepopulateDatabaseIfEmpty() {
        // Sample data disabled, starting from blank skeleton.
    }
}
