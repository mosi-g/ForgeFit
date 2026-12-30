package com.forgefit.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.forgefit.app.domain.WorkoutDay
import kotlinx.coroutines.delay

/**
 * Guided session: one exercise at a time, check off sets, rest
 * timer between sets. Returns (exercisesDone, setsDone, minutes).
 */
@Composable
fun SessionScreen(
    day: WorkoutDay,
    onFinish: (exercisesDone: Int, setsDone: Int, minutes: Int) -> Unit,
    onExit: () -> Unit,
) {
    var index by remember { mutableIntStateOf(0) }
    var checked by remember { mutableStateOf<Map<Int, Set<Int>>>(emptyMap()) }
    var restLeft by remember { mutableIntStateOf(0) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (!finished) {
            delay(1000)
            elapsedSec++
            if (restLeft > 0) restLeft--
        }
    }

    val totalSets = day.items.sumOf { it.sets }
    val doneSets = checked.values.sumOf { it.size }
    val exercisesDone = day.items.indices.count { i ->
        (checked[i]?.size ?: 0) >= day.items[i].sets
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(day.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    "زمان: ${faNum(elapsedSec / 60)}:${faNum((elapsedSec % 60).toString().padStart(2, '0').toInt())} دقیقه",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            OutlinedButton(onClick = onExit) { Text("خروج") }
        }
        LinearProgressIndicator(
            progress = { if (totalSets == 0) 0f else doneSets.toFloat() / totalSets },
            modifier = Modifier.fillMaxWidth(),
        )
        Text("ست‌های انجام‌شده: ${faNum(doneSets)} از ${faNum(totalSets)}")

        if (finished) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🎉 تمرین تمام شد!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("${faNum(exercisesDone)} حرکت، ${faNum(doneSets)} ست، ${faNum(elapsedSec / 60)} دقیقه")
                    day.finisher?.let { Text(it) }
                    Text("سرد کردن: " + day.cooldown.joinToString(" • "))
                    Button(
                        onClick = { onFinish(exercisesDone, doneSets, maxOf(1, elapsedSec / 60)) },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("ثبت و برگشت به خانه") }
                }
            }
            return@Column
        }

        if (restLeft > 0) {
            Card(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "استراحت: ${faNum(restLeft)} ثانیه",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(onClick = { restLeft += 15 }) { Text("+۱۵") }
                    Spacer(Modifier.padding(4.dp))
                    Button(onClick = { restLeft = 0 }) { Text("رد کن") }
                }
            }
        }

        val item = day.items.getOrNull(index)
        if (item != null) {
            Text(
                "حرکت ${faNum(index + 1)} از ${faNum(day.items.size)}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AnimatedExerciseImage(item.exercise, Modifier.fillMaxWidth().height(260.dp))
            Text(item.exercise.nameFa, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                "${faNum(item.sets)} ست × ${item.reps} تکرار • استراحت ${faNum(item.restSec)} ثانیه",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
            item.exercise.steps.forEachIndexed { i, s ->
                Text("${faNum(i + 1)}. $s", style = MaterialTheme.typography.bodyMedium)
            }
            Text("💡 ${item.exercise.tip}", style = MaterialTheme.typography.bodySmall)

            for (set in 0 until item.sets) {
                val isChecked = checked[index]?.contains(set) == true
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isChecked,
                        onCheckedChange = { on ->
                            val cur = checked[index] ?: emptySet()
                            checked = checked + (index to if (on) cur + set else cur - set)
                            if (on) restLeft = item.restSec
                        },
                    )
                    Text("ست ${faNum(set + 1)} — ${item.reps} تکرار")
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { if (index > 0) index-- },
                    enabled = index > 0,
                    modifier = Modifier.weight(1f),
                ) { Text("قبلی") }
                if (index < day.items.lastIndex) {
                    Button(onClick = { index++ }, modifier = Modifier.weight(1f)) { Text("حرکت بعدی") }
                } else {
                    Button(onClick = { finished = true }, modifier = Modifier.weight(1f)) { Text("پایان تمرین") }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
