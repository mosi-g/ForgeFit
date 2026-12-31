package com.forgefit.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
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
    var restTotal by remember { mutableIntStateOf(1) }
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProgressRing(
                fraction = if (totalSets == 0) 0f else doneSets.toFloat() / totalSets,
                label = "${faNum(doneSets)}/${faNum(totalSets)}",
                size = 72.dp,
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("پیشرفت جلسه", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold)
                Text("ست‌های انجام‌شده: ${faNum(doneSets)} از ${faNum(totalSets)}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { if (totalSets == 0) 0f else doneSets.toFloat() / totalSets },
                    modifier = Modifier.fillMaxWidth().height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                )
            }
        }

        if (finished) {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            ) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🎉 تمرین تمام شد!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                    Text("${faNum(exercisesDone)} حرکت، ${faNum(doneSets)} ست، ${faNum(elapsedSec / 60)} دقیقه")
                    day.finisher?.let { Text(it) }
                    Text("سرد کردن: " + day.cooldown.joinToString(" • "))
                    Button(
                        onClick = { onFinish(exercisesDone, doneSets, maxOf(1, elapsedSec / 60)) },
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(18.dp),
                    ) { Text("ثبت و برگشت به خانه", fontWeight = FontWeight.ExtraBold) }
                }
            }
            return@Column
        }

        if (restLeft > 0) {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            ) {
                Row(
                    Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(92.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = {
                                if (restTotal <= 0) 0f
                                else restLeft.toFloat() / restTotal
                            },
                            modifier = Modifier.size(92.dp),
                            strokeWidth = 8.dp,
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        )
                        Text(faNum(restLeft),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("استراحت کن 🌿", style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                restLeft += 15
                                restTotal += 15
                            }) { Text("+۱۵ ثانیه") }
                            Button(onClick = { restLeft = 0 }) { Text("رد کن") }
                        }
                    }
                }
            }
        }

        val item = day.items.getOrNull(index)
        if (item != null) {
            Text(
                "حرکت ${faNum(index + 1)} از ${faNum(day.items.size)}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AnimatedExerciseImage(item.exercise, Modifier.fillMaxWidth().height(310.dp))
            Text(item.exercise.nameFa, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Text(
                "${faNum(item.sets)} ست × ${item.reps} تکرار • استراحت ${faNum(item.restSec)} ثانیه",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
            item.exercise.steps.forEachIndexed { i, s -> StepRow(i + 1, s) }
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            ) {
                Text("💡 ${item.exercise.tip}", Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer)
            }

            for (set in 0 until item.sets) {
                val isChecked = checked[index]?.contains(set) == true
                Card(
                    onClick = {
                        val cur = checked[index] ?: emptySet()
                        checked = checked + (index to if (!isChecked) cur + set else cur - set)
                        if (!isChecked) {
                            restLeft = item.restSec
                            restTotal = item.restSec
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isChecked) 3.dp else 1.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isChecked)
                            MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface,
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isChecked) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .size(34.dp)
                                .background(
                                    if (isChecked) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(12.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                if (isChecked) "✓" else faNum(set + 1),
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isChecked)
                                    MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "ست ${faNum(set + 1)} — ${item.reps} تکرار",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            if (isChecked) "انجام شد" else "برای ثبت لمس کن",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { if (index > 0) index-- },
                    enabled = index > 0,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                ) { Text("قبلی") }
                if (index < day.items.lastIndex) {
                    Button(onClick = { index++ },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(16.dp)) {
                        Text("حرکت بعدی", fontWeight = FontWeight.ExtraBold)
                    }
                } else {
                    Button(onClick = { finished = true },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(16.dp)) {
                        Text("پایان تمرین 🎉", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
