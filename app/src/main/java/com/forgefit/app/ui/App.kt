package com.forgefit.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.forgefit.app.data.ExerciseCatalog
import com.forgefit.app.data.Store
import com.forgefit.app.domain.Category
import com.forgefit.app.domain.EquipNeed
import com.forgefit.app.domain.Equipment
import com.forgefit.app.domain.Exercise
import com.forgefit.app.domain.HistoryEntry
import com.forgefit.app.domain.Metrics
import com.forgefit.app.domain.PlanGenerator
import com.forgefit.app.domain.Profile
import com.forgefit.app.domain.WorkoutDay
import java.time.DayOfWeek
import java.time.LocalDate

private enum class Tab(val fa: String, val icon: String) {
    HOME("خانه", "🏠"), PLAN("برنامه", "🗓"), LIBRARY("حرکات", "🏋"), PROFILE("پروفایل", "👤")
}

@Composable
fun ForgeFitApp() {
    val context = LocalContext.current
    val store = remember { Store(context) }
    var profile by remember { mutableStateOf(store.loadProfile()) }
    var history by remember { mutableStateOf(store.loadHistory()) }
    var tab by remember { mutableStateOf(Tab.HOME) }
    var sessionDay by remember { mutableStateOf<WorkoutDay?>(null) }
    var detail by remember { mutableStateOf<Exercise?>(null) }

    val p = profile
    if (p == null) {
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.secondaryContainer,
                                MaterialTheme.colorScheme.surface,
                            ),
                        ),
                    )
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                        RoundedCornerShape(32.dp),
                    )
                    .padding(24.dp),
            ) {
                Text("🏋 ForgeFit", style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "چند سؤال کوتاه، بعد برنامه‌ی تمرینی مخصوص خودت ساخته می‌شود؛ در باشگاه، با دمبل، یا در خانه بدون هیچ امکاناتی.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip("برنامه شخصی", accent = true)
                    Chip("خانه بدون امکانات هم دارد")
                    Chip("بدون حساب کاربری")
                }
            }
            ProfileForm(Profile(), "ساختن برنامه‌ی من") { new ->
                store.saveProfile(new)
                profile = new
            }
        }
        return
    }

    val plan = remember(p) { PlanGenerator.generate(ExerciseCatalog.all, p) }
    // LocalDate: Mon=1..Sun=7 -> our week starts Saturday.
    val todayIdx = (LocalDate.now().dayOfWeek.value + 1) % 7
    val today = plan.days[todayIdx]

    sessionDay?.let { day ->
        SessionScreen(
            day = day,
            onFinish = { exDone, setsDone, minutes ->
                val entry = HistoryEntry(LocalDate.now().toString(), day.title, exDone, setsDone, minutes)
                store.addHistory(entry)
                history = store.loadHistory()
                sessionDay = null
                tab = Tab.HOME
            },
            onExit = { sessionDay = null },
        )
        return
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(28.dp),
                    ),
            ) {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = { Text(t.icon, fontSize = 20.sp) },
                        label = { Text(t.fa, fontWeight = FontWeight.ExtraBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (tab) {
                Tab.HOME -> HomeTab(p, today, history, onStart = { sessionDay = today }, onExercise = { detail = it })
                Tab.PLAN -> PlanTab(plan.days, todayIdx, p.equipment, onStart = { sessionDay = it }, onExercise = { detail = it })
                Tab.LIBRARY -> LibraryTab(onExercise = { detail = it })
                Tab.PROFILE -> Column {
                    Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                        Text(
                            "پروفایل و هدف",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Chip(p.goal.fa, accent = true)
                            Chip(p.equipment.fa)
                        }
                    }
                    ProfileForm(p, "ذخیره و ساخت برنامه‌ی تازه") { new ->
                        store.saveProfile(new)
                        profile = new
                        tab = Tab.PLAN
                    }
                }
            }
        }
    }

    detail?.let { ex ->
        ExerciseDetailDialog(ex) { detail = null }
    }
}

@Composable
private fun HomeTab(
    p: Profile,
    today: WorkoutDay,
    history: List<HistoryEntry>,
    onStart: () -> Unit,
    onExercise: (Exercise) -> Unit,
) {
    val bmi = Metrics.bmi(p.weightKg, p.heightCm)
    val streak = remember(history) {
        val dates = history.map { it.dateIso }.toSet()
        var s = 0
        var d = LocalDate.now()
        if (d.toString() !in dates) d = d.minusDays(1)
        while (d.toString() in dates) { s++; d = d.minusDays(1) }
        s
    }
    val weekDone = remember(history) {
        val todayDate = LocalDate.now()
        val saturday = todayDate.minusDays(((todayDate.dayOfWeek.value + 1) % 7).toLong())
        history.count { h ->
            runCatching { LocalDate.parse(h.dateIso) }.getOrNull()
                ?.let { !it.isBefore(saturday) && !it.isAfter(todayDate) } == true
        }
    }
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (p.name.isBlank()) "سلام! 👋" else "سلام ${p.name}! 👋",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip(p.goal.fa, accent = true)
                        Chip("${faNum(p.daysPerWeek)} روز در هفته")
                        Chip(p.equipment.fa)
                    }
                }
                ProgressRing(
                    fraction = if (p.daysPerWeek == 0) 0f
                        else weekDone.toFloat() / p.daysPerWeek,
                    label = "${faNum(weekDone)}/${faNum(p.daysPerWeek)}",
                )
            }
            Text(
                "پیشرفت این هفته",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("🏋", "تمرین انجام‌شده", faNum(history.size), Modifier.weight(1f))
                StatCard("🔥", "روز پیاپی", faNum(streak), Modifier.weight(1f))
                StatCard("🎯", "کالری هدف", faNum(Metrics.targetCalories(p)), Modifier.weight(1f))
            }
        }
        item {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("بدن تو", style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                        Chip("BMI ${faNum(String.format("%.1f", bmi).toDouble())}", accent = true)
                        Spacer(Modifier.width(6.dp))
                        Chip(Metrics.bmiLabel(bmi))
                    }
                    Text("سوخت روزانه تقریبی (TDEE): ${faNum(Metrics.tdee(p).toInt())} کالری")
                    Text("پروتئین روزانه پیشنهادی: ${faNum(Metrics.proteinGrams(p))} گرم")
                    Text(
                        "این عددها تقریبی‌اند و جایگزین نظر پزشک یا متخصص تغذیه نیستند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        item { SectionTitle("تمرین امروز") }
        if (today.restDay) {
            item {
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(30.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f),
                    ),
                ) {
                    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("امروز استراحت است 🌿",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text(today.focus,
                            color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
            }
        } else {
            item {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(32.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.secondaryContainer,
                                    MaterialTheme.colorScheme.surface,
                                ),
                            ),
                        )
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                            RoundedCornerShape(32.dp),
                        )
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip("تمرین امروز", accent = true)
                        Chip(p.equipment.fa)
                        Chip("${faNum(today.items.size)} حرکت")
                    }
                    Text(today.title, style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold)
                    Text(today.focus, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(today.items) { item ->
                            AnimatedExerciseImage(
                                item.exercise,
                                Modifier.size(82.dp).clickable { onExercise(item.exercise) },
                                animate = false,
                            )
                        }
                    }
                    Text("گرم کردن: " + today.warmup.joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall)
                    today.finisher?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                    Button(
                        onClick = onStart,
                        modifier = Modifier.fillMaxWidth().height(58.dp),
                        shape = RoundedCornerShape(20.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                    ) {
                        Text("شروع تمرین امروز ▶", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            items(today.items) { item ->
                ExerciseRow(
                    item.exercise,
                    "${faNum(item.sets)} ست × ${item.reps} • استراحت ${faNum(item.restSec)} ثانیه",
                ) { onExercise(item.exercise) }
            }
        }
        if (history.isNotEmpty()) {
            item { SectionTitle("آخرین تمرین‌ها") }
            items(history.takeLast(5).reversed()) { h ->
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("✓", color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(h.title, fontWeight = FontWeight.Bold)
                            Text(
                                "${faNum(h.exercisesDone)} حرکت، ${faNum(h.setsDone)} ست، ${faNum(h.minutes)} دقیقه",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun StatCard(glyph: String, label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            Modifier.padding(vertical = 16.dp, horizontal = 8.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(glyph, fontSize = 18.sp)
            Text(value, style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlanTab(
    days: List<WorkoutDay>,
    todayIdx: Int,
    equipment: Equipment,
    onStart: (WorkoutDay) -> Unit,
    onExercise: (Exercise) -> Unit,
) {
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Spacer(Modifier.height(14.dp))
            Text("برنامه‌ی هفته", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
            Text("بر اساس پروفایل و هدفت ساخته شده؛ با تغییر پروفایل تازه می‌شود.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Chip(equipment.fa, accent = true)
        }
        if (equipment == Equipment.HOME_NONE) {
            item {
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    ),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f),
                    ),
                ) {
                    Text(
                        "🏠 همه حرکت‌ها بدون هیچ وسیله‌ای روی زمین انجام می‌شوند. بدون میله، حرکت مستقیم پشت و جلو بازو وجود ندارد؛ آن روزها با میان‌تنه، پا و هوازی درجا پر شده‌اند.",
                        Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
        }
        days.forEachIndexed { i, day ->
            item {
                val isToday = i == todayIdx
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isToday)
                            MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface,
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (isToday) 4.dp else 2.dp,
                    ),
                    border = BorderStroke(
                        if (isToday) 2.dp else 1.dp,
                        if (isToday) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant,
                    ),
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(PlanGenerator.weekdayFa[i],
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(day.title, style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold)
                            }
                            if (isToday) Chip("امروز", accent = true)
                            else if (day.restDay) Chip("استراحت 🌿")
                        }
                        Text(day.focus, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall)
                        if (!day.restDay) {
                            val muscles = day.items.map { it.exercise.category.fa }.distinct()
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                muscles.forEach { Chip(it) }
                                Chip("حدود ${faNum(day.items.sumOf { it.sets } * 3)} دقیقه", accent = true)
                            }
                            day.items.forEach { item ->
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onExercise(item.exercise) }
                                        .padding(vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    AnimatedExerciseImage(item.exercise,
                                        Modifier.size(54.dp), animate = false)
                                    Spacer(Modifier.width(10.dp))
                                    Text(item.exercise.nameFa, fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f))
                                    Text("${faNum(item.sets)}×${item.reps}",
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.ExtraBold)
                                }
                            }
                            day.finisher?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                            Button(
                                onClick = { onStart(day) },
                                modifier = Modifier.fillMaxWidth().height(54.dp),
                                shape = RoundedCornerShape(18.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                            ) { Text("شروع این تمرین", fontWeight = FontWeight.ExtraBold) }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LibraryTab(onExercise: (Exercise) -> Unit) {
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<Category?>(null) }
    val list = ExerciseCatalog.all.filter { e ->
        (category == null || e.category == category) &&
            (query.isBlank() || e.nameFa.contains(query) || e.nameEn.contains(query, true) ||
                e.muscleFa.contains(query))
    }
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Spacer(Modifier.height(14.dp))
            Text("کتابخانه حرکات", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
            Text("${faNum(ExerciseCatalog.all.size)} حرکت با عکس و آموزش",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("🔍 جستجو: سینه، اسکوات، Bench…") },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LibraryChip("همه", category == null) { category = null }
                Category.entries.forEach { c ->
                    LibraryChip(c.fa, category == c) { category = c }
                }
            }
        }
        if (list.isEmpty()) {
            item {
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        Modifier.padding(28.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text("🔎", style = MaterialTheme.typography.headlineMedium)
                        Text("حرکتی پیدا نشد", fontWeight = FontWeight.ExtraBold)
                        Text("جستجو یا دسته‌ی دیگری را امتحان کن.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        items(list) { ex ->
            ExerciseRow(ex, "${ex.nameEn} • ${ex.level.fa}") { onExercise(ex) }
        }
        item {
            Text(
                "تصاویر: free-exercise-db (github.com/yuhonas/free-exercise-db)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExerciseDetailDialog(exercise: Exercise, onClose: () -> Unit) {
    Dialog(onDismissRequest = onClose) {
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AnimatedExerciseImage(exercise, Modifier.fillMaxWidth().height(310.dp))
                Text(exercise.nameFa, style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold)
                Text(exercise.nameEn, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Chip(exercise.category.fa, accent = true)
                    Chip(exercise.muscleFa)
                    Chip(exercise.equip.fa, accent = exercise.equip == EquipNeed.FLOOR)
                    Chip(exercise.level.fa)
                }
                SectionTitle("آموزش حرکت")
                exercise.steps.forEachIndexed { i, s -> StepRow(i + 1, s) }
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                    ),
                ) {
                    Text("💡 ${exercise.tip}",
                        Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Text(
                    "انیمیشن از دو عکس واقعی شروع/پایان حرکت ساخته شده (برای توقف لمس کن). تصاویر: free-exercise-db",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = onClose,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                ) { Text("بستن", fontWeight = FontWeight.ExtraBold) }
            }
        }
    }
}

@Composable
private fun LibraryChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(label, fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold)
        },
        shape = RoundedCornerShape(14.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
            selectedBorderColor = MaterialTheme.colorScheme.primary,
            borderWidth = 1.dp,
            selectedBorderWidth = 1.5.dp,
        ),
    )
}
