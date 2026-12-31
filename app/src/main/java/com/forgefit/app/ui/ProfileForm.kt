package com.forgefit.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.forgefit.app.domain.ActivityLevel
import com.forgefit.app.domain.Equipment
import com.forgefit.app.domain.Experience
import com.forgefit.app.domain.Goal
import com.forgefit.app.domain.Metrics
import com.forgefit.app.domain.Profile
import com.forgefit.app.domain.Sex
import kotlin.math.roundToInt

private fun goalGlyph(g: Goal): String = when (g) {
    Goal.MUSCLE -> "💪"
    Goal.FAT_LOSS -> "🔥"
    Goal.STRENGTH -> "⚡"
    Goal.ENDURANCE -> "🏃"
    Goal.MOBILITY -> "🧘"
}

private fun equipmentGlyph(e: Equipment): String = when (e) {
    Equipment.GYM -> "🏋"
    Equipment.DUMBBELL -> "🏠"
    Equipment.BODYWEIGHT -> "🧗"
    Equipment.HOME_NONE -> "🧘"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileForm(
    initial: Profile,
    submitLabel: String,
    onSubmit: (Profile) -> Unit,
) {
    var p by remember(initial) { mutableStateOf(initial) }
    var weightText by remember(initial) { mutableStateOf(initial.weightKg.toInt().toString()) }

    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Spacer(Modifier.height(2.dp))
        GroupCard("مشخصات تو") {
            OutlinedTextField(
                value = p.name,
                onValueChange = { p = p.copy(name = it) },
                label = { Text("اسمت چیه؟") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            SectionTitle("جنسیت")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Sex.entries.forEach { s ->
                    ChoiceChip(s.fa, p.sex == s) { p = p.copy(sex = s) }
                }
            }

            SliderRow("سن", "${faNum(p.age)} سال", p.age.toFloat(), 12f..80f) {
                p = p.copy(age = it.roundToInt())
            }
            SliderRow("قد", "${faNum(p.heightCm)} سانتی‌متر", p.heightCm.toFloat(), 130f..210f) {
                p = p.copy(heightCm = it.roundToInt())
            }
            OutlinedTextField(
                value = weightText,
                onValueChange = { v ->
                    weightText = v.filter { it.isDigit() || it == '.' }
                    weightText.toDoubleOrNull()?.let { if (it in 30.0..250.0) p = p.copy(weightKg = it) }
                },
                label = { Text("وزن (کیلوگرم)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
            )
            BmiGauge(Metrics.bmi(p.weightKg, p.heightCm))
        }

        GroupCard("هدف و برنامه") {
            SectionTitle("سطح فعالیت روزانه")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ActivityLevel.entries.forEach { a ->
                    ChoiceChip(a.fa, p.activity == a) { p = p.copy(activity = a) }
                }
            }

            SectionTitle("تجربه تمرین")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Experience.entries.forEach { e ->
                    ChoiceChip(e.fa, p.experience == e) { p = p.copy(experience = e) }
                }
            }

            SectionTitle("هدفت چیه؟", "برنامه و ست و تکرارها بر اساس همین هدف چیده می‌شود")
            Goal.entries.forEach { g ->
                OptionCard(
                    glyph = goalGlyph(g),
                    title = g.fa,
                    subtitle = g.desc,
                    selected = p.goal == g,
                    modifier = Modifier.fillMaxWidth(),
                ) { p = p.copy(goal = g) }
            }

            SliderRow("روز تمرین در هفته", "${faNum(p.daysPerWeek)} روز", p.daysPerWeek.toFloat(), 2f..6f, steps = 3) {
                p = p.copy(daysPerWeek = it.roundToInt())
            }
            SliderRow("مدت هر جلسه", "${faNum(p.sessionMinutes)} دقیقه", p.sessionMinutes.toFloat(), 20f..120f, steps = 9) {
                p = p.copy(sessionMinutes = (it.roundToInt() / 10) * 10)
            }
        }

        GroupCard("امکانات و محدودیت") {
            SectionTitle(
                "امکانات تمرین",
                "صادقانه انتخاب کن؛ برنامه فقط با همان چیزی ساخته می‌شود که داری",
            )
            // 2x2 selectable cards: gym / dumbbells / bodyweight with
            // bar-chair / truly no equipment at home.
            Equipment.entries.chunked(2).forEach { rowItems ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowItems.forEach { e ->
                        OptionCard(
                            glyph = equipmentGlyph(e),
                            title = e.fa,
                            subtitle = e.desc,
                            selected = p.equipment == e,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 132.dp),
                            stacked = true,
                        ) { p = p.copy(equipment = e) }
                    }
                    if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            if (p.equipment == Equipment.HOME_NONE) {
                Text(
                    "برنامه‌ات فقط با حرکت‌هایی ساخته می‌شود که روی زمین و بدون هیچ وسیله‌ای انجام می‌شوند؛ نه میله، نه صندلی، نه طناب.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            OutlinedTextField(
                value = p.limitations,
                onValueChange = { p = p.copy(limitations = it) },
                label = { Text("محدودیت یا آسیب (اختیاری)") },
                placeholder = { Text("مثلاً زانوی چپ حساس است") },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            if (p.limitations.isNotBlank()) {
                Text(
                    "یادداشتت ذخیره می‌شود؛ حرکات دردناک را حذف کن و برای آسیب با پزشک یا فیزیوتراپ مشورت کن.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(2.dp))
        Button(
            onClick = { onSubmit(p.copy(name = p.name.trim())) },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedCornerShape(20.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
        ) {
            Text(submitLabel, style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold)
        }
        Text(
            "این اپ جایگزین پزشک نیست. اگر درد تیز حس کردی تمرین را قطع کن.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold) },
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

@Composable
private fun SliderRow(
    label: String,
    value: String,
    current: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    onChange: (Float) -> Unit,
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f))
            Chip(value, accent = true)
        }
        Slider(
            value = current,
            onValueChange = onChange,
            valueRange = range,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                activeTickColor = MaterialTheme.colorScheme.onPrimary,
                inactiveTickColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        )
    }
}

@Composable
private fun GroupCard(title: String, content: @Composable () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(10.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.secondary,
                                ),
                            ),
                            RoundedCornerShape(3.dp),
                        ),
                )
                Spacer(Modifier.size(9.dp))
                Text(title, style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold)
            }
            content()
        }
    }
}

/** BMI bar: under / normal / over / obese segments with a marker. */
@Composable
private fun BmiGauge(bmi: Double) {
    val segments = listOf(
        0.18f to Color(0xFF38BDF8),
        0.34f to Accent,
        0.24f to Color(0xFFFBBF24),
        0.24f to Color(0xFFF87171),
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("شاخص توده بدنی (BMI)", fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f))
            Chip("${faNum(String.format("%.1f", bmi).toDouble())} • ${Metrics.bmiLabel(bmi)}",
                accent = true)
        }
        BoxWithConstraints(Modifier.fillMaxWidth().height(18.dp)) {
            Row(
                Modifier.fillMaxWidth().height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .align(Alignment.Center),
            ) {
                segments.forEach { (weight, color) ->
                    Box(Modifier.weight(weight).height(10.dp).background(color))
                }
            }
            // Map BMI 14..40 onto the bar.
            val fraction = ((bmi - 14.0) / 26.0).toFloat().coerceIn(0f, 1f)
            Box(
                Modifier
                    .offset(x = maxWidth * fraction - 7.dp)
                    .size(14.dp)
                    .background(MaterialTheme.colorScheme.onSurface, RoundedCornerShape(7.dp))
                    .align(Alignment.CenterStart),
            )
        }
        Row(Modifier.fillMaxWidth()) {
            Text("کم‌وزن", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f))
            Text("طبیعی", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f))
            Text("اضافه‌وزن", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f))
            Text("چاقی", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
