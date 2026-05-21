package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: DashboardViewModel) {
    val currentTab = remember { mutableStateOf(0) } // 0=Dashboard, 1=AI Study, 2=Vault, 3=Tasks, 4=Exam Hub
    val coroutineScope = rememberCoroutineScope()
    
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val timetables by viewModel.timetables.collectAsStateWithLifecycle()
    val priorityState by viewModel.priorityClassState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = SpaceObsidian,
        bottomBar = {
            NavigationBar(
                containerColor = SpaceObsidian.copy(alpha = 0.85f),
                tonalElevation = 0.dp,
                windowInsets = WindowInsets.navigationBars,
                modifier = Modifier
                    .border(
                        BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                        RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    )
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            ) {
                val tabItems = listOf(
                    Triple("HUD Hub", Icons.Filled.GridWithGradient, 0),
                    Triple("Study AI", Icons.Default.AutoAwesome, 1),
                    Triple("Vault", Icons.Default.PermMedia, 2),
                    Triple("Tasks", Icons.Default.PlaylistAddCheck, 3),
                    Triple("Analytics", Icons.Default.Analytics, 4)
                )
                tabItems.forEach { (label, icon, index) ->
                    NavigationBarItem(
                        selected = currentTab.value == index,
                        onClick = { currentTab.value = index },
                        icon = { Icon(icon, contentDescription = label, modifier = Modifier.size(24.dp)) },
                        label = { Text(label, fontSize = 11.sp, fontFamily = FontFamily.Monospace) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyberCyan,
                            selectedTextColor = CyberCyan,
                            indicatorColor = CyberCyan.copy(alpha = 0.15f),
                            unselectedIconColor = Color(0xFF6F7E97),
                            unselectedTextColor = Color(0xFF6F7E97)
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .drawBehind {
                    // Modern background custom lighting effects (glowing dust)
                    drawCircle(
                        color = Color(0x0E00F3FF),
                        radius = size.width * 0.7f,
                        center = Offset(size.width * 0.2f, size.height * 0.1f)
                    )
                    drawCircle(
                        color = Color(0x0CBB86FC),
                        radius = size.width * 0.6f,
                        center = Offset(size.width * 0.8f, size.height * 0.8f)
                    )
                }
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Futuristic Title Banner
                HeaderBanner(viewModel)

                AnimatedContent(
                    targetState = currentTab.value,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                    },
                    label = "TabSwitcher"
                ) { index ->
                    when (index) {
                        0 -> DashboardSpace(viewModel)
                        1 -> AISpacetimeCore(viewModel)
                        2 -> LectureMediaVaultSpace(viewModel)
                        3 -> ReminderTaskSpace(viewModel)
                        4 -> ExamAnalyticsHubSpace(viewModel)
                        else -> DashboardSpace(viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun HeaderBanner(viewModel: DashboardViewModel) {
    val simActive by viewModel.isSimulationActive.collectAsStateWithLifecycle()
    val simDay by viewModel.simulatedDayOfWeek.collectAsStateWithLifecycle()
    val simMin by viewModel.simulatedTimeMinutes.collectAsStateWithLifecycle()
    val timeState by viewModel.priorityClassState.collectAsStateWithLifecycle()

    var showTimeSliders by remember { mutableStateOf(false) }

    val daysText = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SpaceObsidian)
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ACADEMIC OS v2.4",
                    color = CyberCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 2.sp,
                    style = TextStyle(shadow = Shadow(color = CyberCyan, blurRadius = 8f))
                )
                Text(
                    text = "DASHBOARD",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Real-time styled digital clock widget switching with simulated controls
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CyberCyan.copy(alpha = 0.15f))
                        .border(1.dp, CyberCyan.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .clickable { showTimeSliders = !showTimeSliders }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (simActive) HotPink else RadioactiveGreen)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (simActive) "SIM: " + daysText[simDay - 1].substring(0, 3) else "LIVE",
                            color = if (simActive) HotPink else RadioactiveGreen,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Text(
                        text = timeState.timeLabel.ifEmpty { "09:00 AM" },
                        color = Color.White,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                // AI Indicator (Pulsing style)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(CyberCyan.copy(alpha = 0.12f))
                        .border(1.dp, CyberCyan.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "AI",
                        color = CyberCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // User Initials Avatar with beautiful Indigo/Purple gradient
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF4F46E5), CyberPurple)
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "JD",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        AnimatedVisibility(visible = showTimeSliders) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF13192D))
                    .padding(12.dp)
            ) {
                Text(
                    text = "VIRTUAL CLOCK CONTROLLER",
                    color = CyberCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Slide to test transitions between running theory classes, lab events, customized schedules, and automatic countdown bulletins.",
                    color = Color(0xFFA0ADC4),
                    fontSize = 10.sp,
                    lineHeight = 14.sp
                )
                
                Spacer(modifier = Modifier.height(10.dp))
                
                // Day Slider
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Day:", color = Color.White, fontSize = 11.sp, modifier = Modifier.width(42.dp), fontFamily = FontFamily.Monospace)
                    Slider(
                        value = simDay.toFloat(),
                        onValueChange = { viewModel.simulatedDayOfWeek.value = it.toInt() },
                        valueRange = 1f..7f,
                        steps = 5,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(thumbColor = CyberCyan, activeTrackColor = CyberCyan)
                    )
                    Text(
                        text = daysText[simDay - 1].substring(0, 3).uppercase(),
                        color = CyberCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(36.dp),
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Time Slider
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Time:", color = Color.White, fontSize = 11.sp, modifier = Modifier.width(42.dp), fontFamily = FontFamily.Monospace)
                    Slider(
                        value = simMin.toFloat(),
                        onValueChange = { viewModel.simulatedTimeMinutes.value = it.toInt() },
                        valueRange = 480f..1140f, // 8:00 AM to 7:00 PM
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(thumbColor = HotPink, activeTrackColor = HotPink)
                    )
                    val hrs = simMin / 60
                    val mins = simMin % 60
                    Text(
                        text = String.format("%02d:%02d", if (hrs > 12) hrs - 12 else hrs, mins),
                        color = HotPink,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(42.dp),
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Toggle Simulation Mode Button
                Button(
                    onClick = { viewModel.isSimulationActive.value = !simActive },
                    modifier = Modifier.fillMaxWidth().height(32.dp).testTag("toggle_sim_button"),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (simActive) Color(0xFF321A2C) else Color(0xFF132F23))
                ) {
                    Text(
                        text = if (simActive) "RESTORE SYSTEM REALTIME CLOCK" else "ENABLE VIRTUAL SIMULATION CLOCK",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = if (simActive) HotPink else RadioactiveGreen
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardSpace(viewModel: DashboardViewModel) {
    val priorityState by viewModel.priorityClassState.collectAsStateWithLifecycle()
    val checklist by viewModel.resolvedChecklist.collectAsStateWithLifecycle()
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()

    var showQuickAddDialog by remember { mutableStateOf(false) }
    var quickAddText by remember { mutableStateOf("") }
    var quickAddCategory by remember { mutableStateOf("Gen") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- High-Priority Dashboard Slot ---
        item {
            Text(
                text = "ACTIVE PROTOCOL // PRIORITY CARD",
                color = Color(0xFF6F7E97),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Choose display depending on the active/simulated state & priority flips!
            if (priorityState.highPriorityOnMainCard) {
                // Case 1: Display active running class as priority
                if (priorityState.activeClass != null && priorityState.activeSubject != null) {
                    ActiveClassHighPriorityCard(
                        timetable = priorityState.activeClass!!,
                        subject = priorityState.activeSubject!!,
                        remainingMin = priorityState.activeRemainingMin
                    )
                } else {
                    EmptyActiveHudWidget(priorityState)
                }
            } else {
                // Case 2: Display next class as high priority because current class is almost ending!
                if (priorityState.nextClass != null && priorityState.nextSubject != null) {
                    NextClassHotPriorityCard(
                        timetable = priorityState.nextClass!!,
                        subject = priorityState.nextSubject!!,
                        startsInMin = priorityState.nextStartsInMin,
                        activeClassNotes = priorityState.activeSubject?.let { "[Ending soon: ${it.code}]" } ?: ""
                    )
                } else {
                    EmptyActiveHudWidget(priorityState)
                }
            }
        }

        // --- Low-Priority Bulletin Ticker ---
        item {
            Text(
                text = "SCHEDULE BULLETIN // SYSTEM TICKER",
                color = Color(0xFF6F7E97),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(6.dp))

            if (!priorityState.highPriorityOnMainCard) {
                // Flip ticker: Ending class goes into bulletin area
                if (priorityState.activeClass != null && priorityState.activeSubject != null) {
                    TickerBulletinView(
                        title = "ENDING CLASS BULLETIN",
                        text = "Professor ${priorityState.activeSubject!!.staffName} finishing ${priorityState.activeSubject!!.name} (${priorityState.activeClass!!.roomNumber}). Next up immediately.",
                        color = HotPink
                    )
                } else {
                    TickerBulletinView(
                        title = "NO RUNNING SESSIONS",
                        text = "System is in academic low-power idle mode. No current class to track.",
                        color = CyberCyan
                    )
                }
            } else {
                // Normal ticker: Next class displayed in ticker
                if (priorityState.nextClass != null && priorityState.nextSubject != null) {
                    val daysText = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday")
                    val currentDay = priorityState.nextClass!!.dayOfWeek
                    val dayPrefix = if (currentDay == viewModel.currentDayOfWeek.value) "Today" else daysText.getOrNull(currentDay - 1) ?: "Next Class"
                    TickerBulletinView(
                        title = "UPCOMING EVENT ALERT",
                        text = "[$dayPrefix] ${priorityState.nextSubject!!.code} ${priorityState.nextSubject!!.name} - Starts in ${priorityState.nextStartsInMin} mins at Room: ${priorityState.nextClass!!.roomNumber}.",
                        color = CyberCyan
                    )
                } else {
                    TickerBulletinView(
                        title = "SCHEDULE EXHAUSTED",
                        text = "No upcoming classes found for this semester layout. Revise syllabus on Study AI.",
                        color = CyberPurple
                    )
                }
            }
        }

        // --- Fast Input quick-add bar ---
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SpaceGlass)
                    .border(1.dp, CyberCyan.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                    .clickable { showQuickAddDialog = true }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.AddComment, contentDescription = "Add", tint = CyberCyan)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "FAST ACADEMIC HUD RECORDER", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    Text(text = "Tap to save sudden announcements, laboratory instructions, or test marks...", color = Color(0xFF6F7E97), fontSize = 10.sp)
                }
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Open", tint = Color(0xFF6F7E97))
            }
        }

        // --- Bring to College Checklist ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SpaceGlass),
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CardTravel, contentDescription = "Bag", tint = CyberCyan, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "BRING-TO-COLLEGE ALERTS",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CyberCyan.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "PACK AUTO",
                                color = CyberCyan,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    Text(
                        text = "Automated equipment suggestions derived from scheduled labs and active reminder files.",
                        color = Color(0xFFA0ADC4),
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    checklist.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.toggleCheckItem(item.name, !item.isChecked) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = item.isChecked,
                                onCheckedChange = { viewModel.toggleCheckItem(item.name, it) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = CyberCyan,
                                    uncheckedColor = Color(0xFF53637E)
                                ),
                                modifier = Modifier.scale(0.85f).testTag("checklist_${item.name.replace(" ", "_")}")
                            )
                            Text(
                                text = item.name,
                                color = if (item.isChecked) Color(0xFF6F7E97) else Color.White,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                style = TextStyle(
                                    textDecoration = if (item.isChecked) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                                )
                            )
                        }
                    }
                }
            }
        }

        // --- Fast Class Announcement Streams ---
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SUDDEN CLASSROOM FEED",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "${announcements.size} ALERTS",
                        color = CyberCyan,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                if (announcements.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF13192D))
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No sudden updates recorded in the feed. Log an update using the recorder above.",
                            color = Color(0xFF6F7E97),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        announcements.forEach { announce ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF12182D))
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.CenterVertically)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when (announce.tag) {
                                                    "Timetable" -> HotPink
                                                    "Assignment" -> CyberCyan
                                                    "Marks" -> RadioactiveGreen
                                                    else -> CyberPurple
                                                }
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = announce.contentText,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp
                                        )
                                        Text(
                                            text = "Tag: ${announce.tag} // Auto-saved",
                                            color = Color(0xFF6F7E97),
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { viewModel.deleteAnnouncement(announce.announceId) },
                                    modifier = Modifier.size(28.dp).testTag("delete_feed_${announce.announceId}")
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFF5252), modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showQuickAddDialog) {
        AlertDialog(
            onDismissRequest = { showQuickAddDialog = false },
            containerColor = Color(0xFF13192D),
            title = {
                Text(
                    text = "RECORD ANNOUNCEMENT",
                    color = CyberCyan,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Quickly log internal notes or sudden announcements with category tagging during lectures.",
                        color = Color(0xFFA0ADC4),
                        fontSize = 10.sp
                    )
                    OutlinedTextField(
                        value = quickAddText,
                        onValueChange = { quickAddText = it },
                        label = { Text("Note content details e.g., Lab canceled Thursday") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = Color(0xFF1E2849),
                            focusedLabelColor = CyberCyan,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("quick_add_text_input"),
                        singleLine = true
                    )

                    Text(
                        text = "CHOOSE FEED TAG",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    val tags = listOf("Timetable", "Assignment", "Marks", "General")
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        tags.forEach { tagItem ->
                            val selected = quickAddCategory == tagItem
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (selected) CyberCyan else Color(0xFF1E2A42))
                                    .clickable { quickAddCategory = tagItem }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = tagItem,
                                    color = if (selected) Color.Black else Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (quickAddText.isNotEmpty()) {
                            viewModel.insertQuickAnnouncement(quickAddText, quickAddCategory)
                            quickAddText = ""
                            showQuickAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                    modifier = Modifier.testTag("confirm_quick_add_button")
                ) {
                    Text("LOG NOW", color = Color.Black, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuickAddDialog = false }) {
                    Text("CANCEL", color = Color.White)
                }
            }
        )
    }
}

@Composable
fun ActiveClassHighPriorityCard(timetable: TimetableEntity, subject: SubjectEntity, remainingMin: Int) {
    val infiniteTransition = rememberInfiniteTransition(label = "Pulse")
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseDot"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("priority_class_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SpaceGlass),
        border = BorderStroke(2.dp, Brush.horizontalGradient(listOf(CyberCyan, CyberPurple)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    // Soft neon backlight inside cards
                    drawCircle(
                        color = Color(0x1100F3FF),
                        radius = size.width * 0.4f,
                        center = Offset(size.width * 0.8f, size.height * 0.2f)
                    )
                }
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(RadioactiveGreen.copy(alpha = dotAlpha))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "CLASS ACTIVE // RUNNING NOW",
                        color = RadioactiveGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        style = TextStyle(shadow = Shadow(color = RadioactiveGreen, blurRadius = 6f))
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF202A44))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = timetable.classType.uppercase(),
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "${subject.code} // ${subject.name}",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Person, contentDescription = "Staff", tint = Color(0xFF6F7E97), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = subject.staffName, color = Color(0xFFA0ADC4), fontSize = 13.sp)

                Spacer(modifier = Modifier.width(16.dp))

                Icon(Icons.Default.Place, contentDescription = "Room", tint = Color(0xFF6F7E97), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Room: ${timetable.roomNumber}", color = CyberCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            // Calculation mapping the clock values to progress bar
            val totalClassDuration = timetable.endTimeMinutes - timetable.startTimeMinutes
            val elapsed = totalClassDuration - remainingMin
            val progressPercent = if (totalClassDuration > 0) (elapsed.toFloat() / totalClassDuration.toFloat()).coerceIn(0f, 1f) else 0f

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REMAINING TIME: $remainingMin MINS",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${(progressPercent * 100).toInt()}% ELAPSED",
                    color = Color(0xFF6F7E97),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { progressPercent },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = CyberCyan,
                trackColor = Color(0xFF1C273C)
            )
        }
    }
}

@Composable
fun NextClassHotPriorityCard(timetable: TimetableEntity, subject: SubjectEntity, startsInMin: Int, activeClassNotes: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("priority_class_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = HotPink.copy(alpha = 0.15f)),
        border = BorderStroke(2.dp, Brush.horizontalGradient(listOf(HotPink, CyberPurple)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(HotPink)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "IMPENDING FLIP // NEXT CLASS PRIORITY",
                        color = HotPink,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        style = TextStyle(shadow = Shadow(color = HotPink, blurRadius = 6f))
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF4C1027))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "TRANSITIONING",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "${subject.code} // ${subject.name}",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Person, contentDescription = "Staff", tint = Color(0xFFFCA3C8), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = subject.staffName, color = Color(0xFFFFD4E2), fontSize = 13.sp)

                Spacer(modifier = Modifier.width(16.dp))

                Icon(Icons.Default.Place, contentDescription = "Room", tint = Color(0xFFFCA3C8), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Room: ${timetable.roomNumber}", color = HotPink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "NEXT SESSION STARTS IN: $startsInMin MINS",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = activeClassNotes,
                    color = HotPink,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Pulse progress transition indicator
            LinearProgressIndicator(
                progress = { 1f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = HotPink,
                trackColor = Color(0xFF4C1027)
            )
        }
    }
}

@Composable
fun EmptyActiveHudWidget(priorityState: DashboardViewModel.PriorityClassState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101526)),
        border = BorderStroke(1.dp, Color(0xFF1A213D))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.OfflineBolt, contentDescription = "Idle", tint = Color(0xFF6F7E97), modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "SYSTEM STATUS: ACADEMIC IDLE",
                color = CyberCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "No active timetable slots running at this time slot on today's calendar.",
                color = Color(0xFFA0ADC4),
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )
            
            if (priorityState.nextSubject != null) {
                Text(
                    text = "NEXT SCHEDULED: [${priorityState.nextSubject!!.code}] starts in ${priorityState.nextStartsInMin} mins.",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF1C2237))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun TickerBulletinView(title: String, text: String, color: Color) {
    val infiniteTransition = rememberInfiniteTransition(label = "Blink")
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Dot"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.08f))
            .border(1.dp, color.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = dotAlpha))
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                color = color,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = text,
                color = Color.White,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// --- Tab 1: AI Study Core ---
@Composable
fun AISpacetimeCore(viewModel: DashboardViewModel) {
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val selectedSubject by viewModel.selectedAISubject.collectAsStateWithLifecycle()
    val chatHistory by viewModel.subjectAIChatHistory.collectAsStateWithLifecycle()
    val isGenerating by viewModel.aiResponseGenerating.collectAsStateWithLifecycle()

    var textInput by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    // Sound wave simulation loop when AI is typing
    val infiniteTransition = rememberInfiniteTransition(label = "Waves")
    val waveHeight1 by infiniteTransition.animateFloat(
        initialValue = 8f, targetValue = 24f,
        animationSpec = infiniteRepeatable(tween(300, easing = EaseInOutSine), RepeatMode.Reverse), label = "w1"
    )
    val waveHeight2 by infiniteTransition.animateFloat(
        initialValue = 5f, targetValue = 18f,
        animationSpec = infiniteRepeatable(tween(400, delayMillis = 100, easing = EaseInOutSine), RepeatMode.Reverse), label = "w2"
    )
    val waveHeight3 by infiniteTransition.animateFloat(
        initialValue = 12f, targetValue = 28f,
        animationSpec = infiniteRepeatable(tween(250, delayMillis = 50, easing = EaseInOutSine), RepeatMode.Reverse), label = "w3"
    )

    // Select first subject by default after launch
    LaunchedEffect(subjects) {
        if (selectedSubject == null && subjects.isNotEmpty()) {
            viewModel.selectedAISubject.value = subjects.first()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "AI ACADEMIC SCI-CORE ASSISTANT",
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = "Provides step-by-step signals calculations, numerical equations diagnostics, VHDL design, & exam notes synthesizers below.",
            color = Color(0xFFA0ADC4),
            fontSize = 10.sp,
            lineHeight = 13.sp,
            modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
        )

        // Course Selector Horizontal list (Saves separately in subject chat timelines!)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(subjects) { subject ->
                val active = selectedSubject?.subjectId == subject.subjectId
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) CyberCyan else Color(0xFF151B2E))
                        .border(1.dp, if (active) CyberCyan else Color(0xFF202A44), RoundedCornerShape(8.dp))
                        .clickable { viewModel.selectedAISubject.value = subject }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "${subject.code} // ${subject.name.substringBefore(" ")}",
                        color = if (active) Color.Black else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Chat timeline space
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0D1224))
                .border(1.dp, Color(0xFF1D2644), RoundedCornerShape(16.dp))
        ) {
            // Chat history list or friendly context memory overview
            if (chatHistory.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = "AI", tint = CyberCyan, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "READY FOR DISCUSSION",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Chat history is persistently saved subject-wise inside local Room storage file. Hit a template button below to start solving engineering problems.",
                        color = Color(0xFF6F7E97),
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 14.sp,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )
                    
                    // Math & Tech quick prompt shortcuts
                    Text(
                        text = "QUICK STUDY CHIPS // LAUNCH:",
                        color = CyberCyan,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val promptChips = listOf(
                        "Explain Mesh analysis system step-by-step",
                        "Show equations for Fourier coefficient formulas",
                        "Design VHDL 4-bit binary up-counter code",
                        "Generate study list for Signals exam"
                    )
                    promptChips.forEach { prompt ->
                        Text(
                            text = prompt,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF1E2849))
                                .clickable {
                                    textInput = prompt
                                    viewModel.sendMessageToAI(prompt)
                                    textInput = ""
                                }
                                .padding(8.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                Box(modifier = Modifier.weight(1f)) {
                    val scrollState = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        chatHistory.forEach { chat ->
                            val isUser = chat.role == "user"
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                            ) {
                                Card(
                                    shape = RoundedCornerShape(
                                        topStart = 12.dp,
                                        topEnd = 12.dp,
                                        bottomStart = if (isUser) 12.dp else 0.dp,
                                        bottomEnd = if (isUser) 0.dp else 12.dp
                                    ),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isUser) Color(0xFF1B264B) else Color(0xFF131A2D)
                                    ),
                                    border = BorderStroke(1.dp, if (isUser) CyberCyan.copy(alpha = 0.3f) else Color(0xFF1E2949)),
                                    modifier = Modifier.widthIn(max = 280.dp)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = if (isUser) "STUDENT // CONSOLE" else "COMP-AI-NION",
                                            color = if (isUser) CyberCyan else CyberPurple,
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = chat.messageText,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp,
                                            fontFamily = if (isUser) FontFamily.Default else FontFamily.Monospace
                                        )
                                    }
                                }
                            }
                        }

                        // Streaming AI typing wave indicators
                        if (isGenerating) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF131A2D))
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "AI RESOLVING",
                                        color = CyberPurple,
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    // Bouncing dots wave
                                    Row(
                                        modifier = Modifier.width(28.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(modifier = Modifier.width(3.dp).height(waveHeight1.dp).background(CyberCyan))
                                        Box(modifier = Modifier.width(3.dp).height(waveHeight2.dp).background(CyberPurple))
                                        Box(modifier = Modifier.width(3.dp).height(waveHeight3.dp).background(HotPink))
                                    }
                                }
                            }
                        }

                        LaunchedEffect(chatHistory.size, isGenerating) {
                            scrollState.animateScrollTo(scrollState.maxValue)
                        }
                    }
                }
            }

            // Chat input control panel
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF090E1F))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Clear chat
                IconButton(
                    onClick = { viewModel.clearSubjectChatHistory() },
                    modifier = Modifier.size(36.dp).testTag("clear_chat_button")
                ) {
                    Icon(Icons.Default.ClearAll, contentDescription = "Clear Chat", tint = Color(0xFFFF5252))
                }

                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = { Text("Ask technical subject questions...", fontSize = 11.sp, color = Color(0xFF6F7E97)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = Color(0xFF1D2644),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("ai_chat_input"),
                    singleLine = true,
                )

                Spacer(modifier = Modifier.width(6.dp))

                // Voice Prompt simulator (Students love voice recording updates!)
                IconButton(
                    onClick = {
                        val voicePrompt = "Solve: Compute Fourier Transform of step pulse u(t-2)."
                        textInput = voicePrompt
                        viewModel.sendMessageToAI(voicePrompt)
                        textInput = ""
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E2849))
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Voice prompt", tint = CyberCyan, modifier = Modifier.size(18.dp))
                }

                Spacer(modifier = Modifier.width(4.dp))

                IconButton(
                    onClick = {
                        if (textInput.isNotEmpty()) {
                            viewModel.sendMessageToAI(textInput)
                            textInput = ""
                        }
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(CyberCyan)
                        .testTag("send_ai_message_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.Black, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

// --- Tab 2: Lecture Capture Vault ---
@Composable
fun LectureMediaVaultSpace(viewModel: DashboardViewModel) {
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val mediaVaultItems by viewModel.filteredMedia.collectAsStateWithLifecycle()
    val searchVal by viewModel.mediaSearchQuery.collectAsStateWithLifecycle()
    val activeTag by viewModel.mediaTagFilter.collectAsStateWithLifecycle()

    var showRecordingSimulator by remember { mutableStateOf(false) }
    var showCameraSimulator by remember { mutableStateOf(false) }
    var simulatedRecordSeconds by remember { mutableStateOf(0) }
    var selectedSubjectId by remember { mutableStateOf(0) }
    var recordingTagInput by remember { mutableStateOf("Prof lecture") }
    var recordingNoteInput by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(subjects) {
        if (selectedSubjectId == 0 && subjects.isNotEmpty()) {
            selectedSubjectId = subjects.first().subjectId
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "LECTURE CAPTURE VAULT Core",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "Secure classroom media dashboard. Simulates direct recordings of audio and board whiteboards.",
                color = Color(0xFF6F7E97),
                fontSize = 10.sp
            )
        }

        // Vault Top Quick recorders
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Record Audio Class Button
                Button(
                    onClick = { showRecordingSimulator = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("record_audio_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF35112F)),
                    border = BorderStroke(1.dp, HotPink)
                ) {
                    Icon(Icons.Default.MicNone, contentDescription = "Audio Rec", tint = HotPink)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("RECORD AUDIO", color = HotPink, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }

                // Snap Whiteboard Schema Button
                Button(
                    onClick = { showCameraSimulator = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("capture_camera_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF11323C)),
                    border = BorderStroke(1.dp, CyberCyan)
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = "Board Snap", tint = CyberCyan)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SNAP BOARD", color = CyberCyan, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Tag Filters & Search Bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchVal,
                    onValueChange = { viewModel.mediaSearchQuery.value = it },
                    placeholder = { Text("Search lecture logs, notes, tags...", color = Color(0xFF6F7E97)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = Color(0xFF1D2644)
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color(0xFF6F7E97)) }
                )

                // Tags switcher
                val typeFilters = listOf("All", "Audio", "Photo", "Video")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    typeFilters.forEach { category ->
                        val active = activeTag == category
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) CyberPurple else Color(0xFF151B2E))
                                .clickable { viewModel.mediaTagFilter.value = category }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = category.uppercase(),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        // List Saved vault artifacts
        if (mediaVaultItems.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF12182D))
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "The media archive vault is empty.\nUse the 'RECORD AUDIO' or 'SNAP BOARD' buttons to create simulated college recordings.",
                        color = Color(0xFF6F7E97),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        } else {
            items(mediaVaultItems) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vault_item_${item.media.mediaId}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF12182D)),
                    border = BorderStroke(1.dp, Color(0xFF1D2644))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (item.media.mediaType.equals("Audio", ignoreCase = true)) Color(0xFF35112F) else Color(0xFF11323C)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (item.media.mediaType.equals("Audio", ignoreCase = true)) Icons.Default.Audiotrack else Icons.Default.Collections,
                                        contentDescription = "MediaType",
                                        tint = if (item.media.mediaType.equals("Audio", ignoreCase = true)) HotPink else CyberCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "${item.subject?.code ?: "GEN"} // ${item.media.mediaType.uppercase()}",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = "Saved on ${SimpleDateFormat("MMM dd, yyyy h:mm a", Locale.getDefault()).format(Date(item.media.timestamp))}",
                                        color = Color(0xFF6F7E97),
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            // Delete Action
                            IconButton(onClick = { viewModel.deleteMedia(item.media.mediaId) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFF5252), modifier = Modifier.size(18.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Render rich simulated previews
                        if (item.media.mediaType.equals("Photo", ignoreCase = true)) {
                            // Subtly simulated captured whiteboard graphic
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFE2E8F0))
                                    .border(1.dp, CyberCyan, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.ArtTrack, contentDescription = "Schema draft", tint = Color(0xFF334155), modifier = Modifier.size(32.dp))
                                    Text(text = "[BOARD SCHEMA SNAPSHOT]", color = Color(0xFF334155), fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                    Text(text = "Circuit diagrams / Equations auto-enhanced", color = Color(0xFF64748B), fontSize = 8.sp)
                                }
                            }
                        } else {
                            // Simulated audio wave recording indicator
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF261226))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = HotPink)
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "Captured Classroom Audio .WAV", color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                    Text(text = "${item.media.recordingDurationSec} seconds duration // Prof ${item.subject?.staffName}", color = Color(0xFFE890D1), fontSize = 9.sp)
                                }
                            }
                        }

                        // Capture notes
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Note: ${item.media.note}",
                            color = Color(0xFFA0ADC4),
                            fontSize = 11.sp,
                            lineHeight = 14.sp
                        )
                        Text(
                            text = "TAGS: #${item.media.tag}",
                            color = CyberCyan,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }

    // Classroom Audio recorder popup simulator with waveform visualizer
    if (showRecordingSimulator) {
        var isRecordingActive by remember { mutableStateOf(false) }

        // Simulated timer
        LaunchedEffect(isRecordingActive) {
            if (isRecordingActive) {
                while (isRecordingActive) {
                    delay(1000L)
                    simulatedRecordSeconds++
                }
            }
        }

        AlertDialog(
            onDismissRequest = {
                showRecordingSimulator = false
                simulatedRecordSeconds = 0
            },
            containerColor = Color(0xFF1F121F),
            title = {
                Text(
                    text = "CLASS AUDIO RECORDER Core",
                    color = HotPink,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "Simulates real-world dictation, lecture recordings, and saves audio locally.", color = Color(0xFFFFAFD2), fontSize = 10.sp)

                    Text("SELECT RELEVANT SUBJECT:", color = Color.White, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(subjects) { sub ->
                            val active = selectedSubjectId == sub.subjectId
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (active) HotPink else Color(0xFF3A1E35))
                                    .clickable { selectedSubjectId = sub.subjectId }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(text = sub.code, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = recordingNoteInput,
                        onValueChange = { recordingNoteInput = it },
                        label = { Text("Note summary details (e.g. Signals Quiz prep)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, focusedLabelColor = HotPink, focusedBorderColor = HotPink, unfocusedBorderColor = Color(0xFF4C1027)),
                        modifier = Modifier.fillMaxWidth().testTag("audio_note_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Simulated live recording audio levels waveform
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF381A32)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isRecordingActive) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val bars = 10
                                for (i in 0 until bars) {
                                    val randomHeight = remember { mutableStateOf(10f) }
                                    LaunchedEffect(simulatedRecordSeconds) {
                                        randomHeight.value = (10..40).random().toFloat()
                                    }
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 2.dp)
                                            .width(4.dp)
                                            .height(randomHeight.value.dp)
                                            .clip(CircleShape)
                                            .background(HotPink)
                                    )
                                }
                            }
                        } else {
                            Text("Ready. Press Start to stream professor speech...", color = Color(0xFFE890D1), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                    }

                    Text(
                        text = "TIMER: $simulatedRecordSeconds SECONDS SECURE",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            },
            confirmButton = {
                if (!isRecordingActive) {
                    Button(
                        onClick = { isRecordingActive = true },
                        colors = ButtonDefaults.buttonColors(containerColor = HotPink)
                    ) {
                        Text("START RECORDING", color = Color.White)
                    }
                } else {
                    Button(
                        onClick = {
                            isRecordingActive = false
                            viewModel.saveMediaToVault(
                                subjectId = selectedSubjectId,
                                mediaType = "Audio",
                                filePath = "lecture_voice_$selectedSubjectId.wav",
                                tag = recordingTagInput,
                                note = recordingNoteInput.ifEmpty { "Professor dictate overview" },
                                durationSec = simulatedRecordSeconds
                            )
                            simulatedRecordSeconds = 0
                            recordingNoteInput = ""
                            showRecordingSimulator = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                        modifier = Modifier.testTag("confirm_save_audio_button")
                    ) {
                        Text("SAVE AUDIO", color = Color.Black)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showRecordingSimulator = false
                    simulatedRecordSeconds = 0
                }) {
                    Text("CANCEL", color = Color.White)
                }
            }
        )
    }

    // Simulated camera whiteboard snapshot popups
    if (showCameraSimulator) {
        AlertDialog(
            onDismissRequest = { showCameraSimulator = false },
            containerColor = Color(0xFF102621),
            title = {
                Text(
                    text = "WHITEBOARD CAMERA DRAFT",
                    color = CyberCyan,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "Auto-enhances mathematical formulas, circuit diagrams, and professor notes.", color = Color(0xFFBFF3EA), fontSize = 10.sp)

                    Text("SELECT RELEVANT SUBJECT:", color = Color.White, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(subjects) { sub ->
                            val active = selectedSubjectId == sub.subjectId
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (active) CyberCyan else Color(0xFF15332F))
                                    .clickable { selectedSubjectId = sub.subjectId }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(text = sub.code, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = recordingNoteInput,
                        onValueChange = { recordingNoteInput = it },
                        label = { Text("Note content details (e.g. Circuit graph formulas)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, focusedLabelColor = CyberCyan, focusedBorderColor = CyberCyan, unfocusedBorderColor = Color(0xFF15443B)),
                        modifier = Modifier.fillMaxWidth().testTag("camera_note_input"),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveMediaToVault(
                            subjectId = selectedSubjectId,
                            mediaType = "Photo",
                            filePath = "whiteboard_notes_$selectedSubjectId.png",
                            tag = "Whiteboard Snap",
                            note = recordingNoteInput.ifEmpty { "Formulas and diagram outline snap" },
                            durationSec = 0
                        )
                        recordingNoteInput = ""
                        showCameraSimulator = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                    modifier = Modifier.testTag("confirm_save_camera_button")
                ) {
                    Text("SNAP BOARD & RECORD", color = Color.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCameraSimulator = false }) {
                    Text("CANCEL", color = Color.White)
                }
            }
        )
    }
}

// --- Tab 3: Reminders, Tasks & Urgencies ---
@Composable
fun ReminderTaskSpace(viewModel: DashboardViewModel) {
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()

    var showAddReminderDialog by remember { mutableStateOf(false) }
    var taskTitle by remember { mutableStateOf("") }
    var taskDesc by remember { mutableStateOf("") }
    var taskType by remember { mutableStateOf("Assignment") }
    var taskBringItems by remember { mutableStateOf("Printed notebook, Pen") }
    var taskUrgency by remember { mutableStateOf(2) } // Medium default
    var taskSelectedSubId by remember { mutableStateOf(0) }

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(subjects) {
        if (taskSelectedSubId == 0 && subjects.isNotEmpty()) {
            taskSelectedSubId = subjects.first().subjectId
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ACADEMIC TASK DIRECTORY",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Centralized assignment deadlines, upcoming viva counters, and Bring checklists.",
                        color = Color(0xFF6F7E97),
                        fontSize = 10.sp
                    )
                }

                Button(
                    onClick = { showAddReminderDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(34.dp).testTag("add_task_form_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.Black, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("NEW TASK", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            }
        }

        if (reminders.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF12182D))
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Perfect! No overdue tasks logged inside the database.",
                        color = Color(0xFF6F7E97),
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        } else {
            items(reminders) { reminder ->
                val associatedSub = subjects.firstOrNull { it.subjectId == reminder.subjectId }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_item_${reminder.reminderId}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF12182D)),
                    border = BorderStroke(
                        width = 1.dp,
                        color = when (reminder.urgencyLevel) {
                            3 -> HotPink
                            2 -> GlowingAmber
                            else -> CyberCyan
                        }
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (reminder.urgencyLevel) {
                                                3 -> Color(0xFF4C1027)
                                                2 -> Color(0xFF382310)
                                                else -> Color(0xFF102D3C)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when (reminder.urgencyLevel) {
                                                    3 -> HotPink
                                                    2 -> GlowingAmber
                                                    else -> CyberCyan
                                                }
                                            )
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = associatedSub?.code ?: "GENERAL",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = reminder.reminderType.uppercase(),
                                    color = Color(0xFFA0ADC4),
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            Checkbox(
                                checked = reminder.isCompleted,
                                onCheckedChange = { viewModel.toggleReminderCompleted(reminder) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = CyberCyan,
                                    uncheckedColor = Color(0xFF53637E)
                                ),
                                modifier = Modifier.scale(0.9f).testTag("task_checkbox_${reminder.reminderId}")
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = reminder.title,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(
                                textDecoration = if (reminder.isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                            )
                        )
                        Text(
                            text = reminder.description,
                            color = Color(0xFF6F7E97),
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        if (reminder.bringCollegeItems.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF161F38))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CardTravel, contentDescription = "bring", tint = CyberCyan, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "BRING: ${reminder.bringCollegeItems}",
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DUE: " + SimpleDateFormat("MMM dd, yyyy // h:mm a", Locale.getDefault()).format(Date(reminder.dueDate)),
                                color = if (reminder.urgencyLevel == 3 && !reminder.isCompleted) HotPink else Color(0xFF6F7E97),
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )

                            IconButton(
                                onClick = { viewModel.deleteReminder(reminder.reminderId) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Trash", tint = Color(0xFFFF5252), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddReminderDialog) {
        AlertDialog(
            onDismissRequest = { showAddReminderDialog = false },
            containerColor = Color(0xFF13192D),
            title = {
                Text(
                    text = "ACADEMIC TASK GENERATOR",
                    color = CyberCyan,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = taskTitle,
                        onValueChange = { taskTitle = it },
                        label = { Text("Task Title e.g., Fourier Lab Report") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, focusedBorderColor = CyberCyan, focusedLabelColor = CyberCyan),
                        modifier = Modifier.fillMaxWidth().testTag("add_task_title_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = taskDesc,
                        onValueChange = { taskDesc = it },
                        label = { Text("Task description notes") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, focusedBorderColor = CyberCyan, focusedLabelColor = CyberCyan),
                        modifier = Modifier.fillMaxWidth().testTag("add_task_desc_input"),
                        singleLine = true
                    )

                    Text("SELECT RELEVANT SUBJECT:", color = Color.White, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(subjects) { sub ->
                            val active = taskSelectedSubId == sub.subjectId
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (active) CyberCyan else Color(0xFF1E2849))
                                    .clickable { taskSelectedSubId = sub.subjectId }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(text = sub.code, color = if (active) Color.Black else Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Text("TASK TYPE:", color = Color.White, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    val reminderTypes = listOf("Assignment", "Project", "Exam", "Lab Submission", "Viva", "Homework")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(reminderTypes) { type ->
                            val active = taskType == type
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (active) CyberPurple else Color(0xFF1E2849))
                                    .clickable { taskType = type }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(text = type, color = Color.White, fontSize = 10.sp)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = taskBringItems,
                        onValueChange = { taskBringItems = it },
                        label = { Text("Bring list (tools, notes comma separated)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, focusedBorderColor = CyberCyan, focusedLabelColor = CyberCyan),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text("URGENCY PRIORITY SCALE:", color = Color.White, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    val scales = listOf(Triple("LOW", 1, CyberCyan), Triple("MED", 2, GlowingAmber), Triple("HIGH", 3, HotPink))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        scales.forEach { (label, value, color) ->
                            val selected = taskUrgency == value
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (selected) color else Color(0xFF1E2849))
                                    .clickable { taskUrgency = value }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(text = label, color = if (selected) Color.Black else Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (taskTitle.isNotEmpty()) {
                            viewModel.insertNewReminder(
                                subjectId = taskSelectedSubId,
                                title = taskTitle,
                                description = taskDesc,
                                dueDate = System.currentTimeMillis() + 2 * 24 * 60 * 60 * 1000L, // Default next 48 hrs deadline
                                type = taskType,
                                bringItems = taskBringItems,
                                urgency = taskUrgency
                            )
                            taskTitle = ""
                            taskDesc = ""
                            showAddReminderDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                    modifier = Modifier.testTag("confirm_add_task_button")
                ) {
                    Text("ADD DEADLINE", color = Color.Black, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddReminderDialog = false }) {
                    Text("CANCEL", color = Color.White)
                }
            }
        )
    }
}

// --- Tab 4: Exam Hub & Analytics Space ---
@Composable
fun ExamAnalyticsHubSpace(viewModel: DashboardViewModel) {
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()

    var activeSyllabusSubject by remember { mutableStateOf<SubjectEntity?>(null) }
    var syllabusRangeSlider by remember { mutableStateOf(0f) }

    var manualCreditGradePairs = remember {
        mutableStateListOf(
            mutableStateOf(Pair(4, 9)), // GPA Prediction pairs (Credit, Grade [scale 0-10])
            mutableStateOf(Pair(3, 8)),
            mutableStateOf(Pair(3, 7)),
            mutableStateOf(Pair(2, 10))
        )
    }

    LaunchedEffect(subjects) {
        if (activeSyllabusSubject == null && subjects.isNotEmpty()) {
            activeSyllabusSubject = subjects.first()
            syllabusRangeSlider = subjects.first().targetSyllabusProg.toFloat()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "EXAM HUB AND DIAGNOSTICS CONTROL",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "Tracks engineering syllabus targets, exam test counters, GPA projections, & weak fields diagnostic charts below.",
                color = Color(0xFF6F7E97),
                fontSize = 10.sp
            )
        }

        // Upcoming Test countdown panel
        item {
            val examsCount = reminders.count { it.reminderType.equals("Exam", ignoreCase = true) && !it.isCompleted }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0x66FF007F)),
                border = BorderStroke(1.dp, HotPink)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "IMPENDING ACADEMIC EXAMS ALERT",
                            color = HotPink,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "You have $examsCount overdue exams scheduled inside the system calendar.",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF3E1624)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Timer, contentDescription = "Clock", tint = HotPink)
                    }
                }
            }
        }

        // Syllabus tracker section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF12182D)),
                border = BorderStroke(1.dp, Color(0xFF1D2644))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "SYLLABUS COVERAGE RATIOS",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Adjust targets progress dynamically. Long-term revision indicators are automatically logged.",
                        color = Color(0xFF6F7E97),
                        fontSize = 10.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    subjects.forEach { sub ->
                        val active = activeSyllabusSubject?.subjectId == sub.subjectId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    activeSyllabusSubject = sub
                                    syllabusRangeSlider = sub.targetSyllabusProg.toFloat()
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color(android.graphics.Color.parseColor(sub.colorHex)))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${sub.code} // ${sub.name}",
                                        color = if (active) CyberCyan else Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = "${sub.targetSyllabusProg}% DONE",
                                        color = if (sub.targetSyllabusProg < 60) HotPink else RadioactiveGreen,
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { sub.targetSyllabusProg / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp)),
                                    color = if (sub.targetSyllabusProg < 60) HotPink else CyberCyan,
                                    trackColor = Color(0xFF1C273C)
                                )
                            }
                        }
                    }

                    activeSyllabusSubject?.let { sub ->
                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFF1E2849))
                        Text(
                            text = "EDIT PROTOCOL PROGRESS: ${sub.code}",
                            color = CyberCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Slider(
                                value = syllabusRangeSlider,
                                onValueChange = {
                                    syllabusRangeSlider = it
                                    viewModel.updateSubjectSyllabus(sub, it.toInt())
                                },
                                valueRange = 0f..100f,
                                modifier = Modifier.weight(1f).testTag("syllabus_slider"),
                                colors = SliderDefaults.colors(thumbColor = CyberCyan, activeTrackColor = CyberCyan)
                            )
                            Text(
                                text = "${syllabusRangeSlider.toInt()}%",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.width(36.dp)
                            )
                        }
                    }
                }
            }
        }

        // Weak subject diagnostics panel
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF12182D)),
                border = BorderStroke(1.dp, Color(0xFF1D2644))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "WEAK SUBJECT DIAGNOSIS CORE",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Subjects flagging weak targets or test score anomalies (< 75% Marks). Critical review recommended.",
                        color = Color(0xFF6F7E97),
                        fontSize = 10.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    val weakSubjects = subjects.filter { it.isWeakSubject || (it.examMarks != null && it.examMarks < 75) }
                    if (weakSubjects.isEmpty()) {
                        Text(
                            text = "Brilliant Diagnostics: No severe subjects flagged as weak inside system files currently.",
                            color = RadioactiveGreen,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    } else {
                        weakSubjects.forEach { sub ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.PriorityHigh, contentDescription = "Weak flag", tint = HotPink)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(text = "${sub.code} // ${sub.name}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text(text = "Instructor Prof ${sub.staffName}", color = Color(0xFF6F7E97), fontSize = 9.sp)
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFF31102A))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (sub.examMarks != null) "Marks: ${sub.examMarks}%" else "FLAGGED WEAK",
                                        color = HotPink,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // GPA / CGPA Predictor
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF12182D)),
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "INTELLIGENT INTEGRATED GPA PREDICTOR",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Slide grade expectations of upcoming semesters and track prediction model of your target CGPA instantly.",
                        color = Color(0xFF6F7E97),
                        fontSize = 10.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Credit & expected grade sliders
                    manualCreditGradePairs.forEachIndexed { index, state ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Course ${index + 1}:",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.width(64.dp)
                            )
                            
                            // Grade expectations slider
                            Slider(
                                value = state.value.second.toFloat(),
                                onValueChange = {
                                    state.value = Pair(state.value.first, it.toInt())
                                },
                                valueRange = 4f..10f,
                                modifier = Modifier.weight(1f).testTag("predict_grade_slider_$index"),
                                colors = SliderDefaults.colors(thumbColor = CyberPurple, activeTrackColor = CyberPurple)
                            )
                            
                            Text(
                                text = "Cr: ${state.value.first} // Gr: ${state.value.second}/10",
                                color = CyberCyan,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.width(100.dp)
                            )
                        }
                    }

                    // Calculation
                    val totalCredits = manualCreditGradePairs.sumOf { it.value.first }
                    val totalGradePoints = manualCreditGradePairs.sumOf { it.value.first * it.value.second }
                    val predictedGPA = if (totalCredits > 0) totalGradePoints.toFloat() / totalCredits.toFloat() else 0f

                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFF1E2849))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PREDICTED SEMESTER SECURED GPA:",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = String.format("%.2f / 10.00", predictedGPA),
                            color = RadioactiveGreen,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            style = TextStyle(shadow = Shadow(color = RadioactiveGreen, blurRadius = 8f))
                        )
                    }
                }
            }
        }
    }
}

// Custom Material Icons vectors to keep navigation gorgeous and compile-safe
val Icons.Filled.GridWithGradient: androidx.compose.ui.graphics.vector.ImageVector
    get() = Icons.Filled.Dashboard

val Icons.Filled.AddComment: androidx.compose.ui.graphics.vector.ImageVector
    get() = Icons.Filled.CommentBank
