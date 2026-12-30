package com.forgefit.app.ui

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.forgefit.app.data.ExerciseCatalog
import com.forgefit.app.data.Store
import com.forgefit.app.domain.Category
import com.forgefit.app.domain.Exercise
import com.forgefit.app.domain.HistoryEntry
import com.forgefit.app.domain.Metrics
import com.forgefit.app.domain.PlanGenerator
import com.forgefit.app.domain.Profile
import com.forgefit.app.domain.WorkoutDay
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
            Column(Modifier.padding(20.dp)) {
                Text("ForgeFit", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    "چند سؤال کوتاه، بعد برنامه‌ی تمرینی مخصوص خودت ساخته می‌شود.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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
            NavigationBar {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = { Text(t.icon) },
                        label = { Text(t.fa) },
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (tab) {
                Tab.HOME -> HomeTab(p, today, history, onStart = { sessionDay = today }, onExercise = { detail = it })
                Tab.PLAN -> PlanTab(plan.days, todayIdx, onStart = { sessionDay = it }, onExercise = { detail = it })
                Tab.LIBRARY -> LibraryTab(onExercise = { detail = it })
                Tab.PROFILE -> Column {
                    Text(
                        "پروفایل و هدف",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(20.dp),
                    )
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
    LazyColumn(
        Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                if (p.name.isBlank()) "سلام! 👋" else "سلام ${p.name}! 👋",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "هدف: ${p.goal.fa} • ${faNum(p.daysPerWeek)} روز در هفته",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("تمرین انجام‌شده", faNum(history.size), Modifier.weight(1f))
                StatCard("روز پیاپی", faNum(streak), Modifier.weight(1f))
                StatCard("کالری هدف", faNum(Metrics.targetCalories(p)), Modifier.weight(1f))
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("بدن تو", fontWeight = FontWeight.Bold)
                    Text("BMI: ${faNum(String.format("%.1f", bmi).toDouble())} (${Metrics.bmiLabel(bmi)})")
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
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("امروز استراحت است 🌿", fontWeight = FontWeight.Bold)
                        Text(today.focus)
                    }
                }
            }
        } else {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(today.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(today.focus, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("گرم کردن: " + today.warmup.joinToString(" • "), style = MaterialTheme.typography.bodySmall)
                        today.finisher?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                        Button(onClick = onStart, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                            Text("شروع تمرین امروز ▶", fontWeight = FontWeight.Bold)
                        }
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
                Card(Modifier.fillMaxWidth()) {
                    Text(
                        "${h.title} — ${faNum(h.exercisesDone)} حرکت، ${faNum(h.setsDone)} ست، ${faNum(h.minutes)} دقیقه (${h.dateIso})",
                        Modifier.padding(14.dp),
                    )
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun PlanTab(
    days: List<WorkoutDay>,
    todayIdx: Int,
    onStart: (WorkoutDay) -> Unit,
    onExercise: (Exercise) -> Unit,
) {
    LazyColumn(
        Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("برنامه‌ی هفته", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("بر اساس پروفایل و هدفت ساخته شده؛ با تغییر پروفایل تازه می‌شود.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        days.forEachIndexed { i, day ->
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${PlanGenerator.weekdayFa[i]} — ${day.title}",
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                            )
                            if (i == todayIdx) Chip("امروز")
                        }
                        Text(day.focus, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall)
                        if (!day.restDay) {
                            day.items.forEach { item ->
                                Text(
                                    "• ${item.exercise.nameFa}: ${faNum(item.sets)}×${item.reps}",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                            day.finisher?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                            OutlinedButton(onClick = { onStart(day) }, modifier = Modifier.fillMaxWidth()) {
                                Text("شروع این تمرین")
                            }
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
        Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text("کتابخانه حرکات", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("${faNum(ExerciseCatalog.all.size)} حرکت با عکس و آموزش",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("جستجو: سینه، اسکوات، Bench…") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(category == null, { category = null }, { Text("همه") })
                Category.entries.forEach { c ->
                    FilterChip(category == c, { category = c }, { Text(c.fa) })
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

@Composable
private fun ExerciseDetailDialog(exercise: Exercise, onClose: () -> Unit) {
    Dialog(onDismissRequest = onClose) {
        Card(Modifier.fillMaxWidth()) {
            Column(
                Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AnimatedExerciseImage(exercise, Modifier.fillMaxWidth().height(240.dp))
                Text(exercise.nameFa, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(exercise.nameEn, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Chip(exercise.category.fa); Chip(exercise.muscleFa); Chip(exercise.level.fa)
                }
                exercise.steps.forEachIndexed { i, s -> Text("${faNum(i + 1)}. $s") }
                Text("💡 ${exercise.tip}", style = MaterialTheme.typography.bodySmall)
                Text(
                    "انیمیشن از دو عکس واقعی شروع/پایان حرکت ساخته شده (برای توقف لمس کن). تصاویر: free-exercise-db",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(onClick = onClose, modifier = Modifier.fillMaxWidth()) { Text("بستن") }
            }
        }
    }
}
