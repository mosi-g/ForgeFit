package com.forgefit.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Spacer(Modifier.height(4.dp))
        GroupCard("مشخصات تو") {
        OutlinedTextField(
            value = p.name,
            onValueChange = { p = p.copy(name = it) },
            label = { Text("اسمت چیه؟") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )

        SectionTitle("جنسیت")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Sex.entries.forEach { s ->
                FilterChip(p.sex == s, { p = p.copy(sex = s) }, { Text(s.fa) })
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
            shape = RoundedCornerShape(16.dp),
        )
        BmiGauge(Metrics.bmi(p.weightKg, p.heightCm))
        }

        GroupCard("هدف و برنامه") {
        SectionTitle("سطح فعالیت روزانه")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ActivityLevel.entries.forEach { a ->
                FilterChip(p.activity == a, { p = p.copy(activity = a) }, { Text(a.fa) })
            }
        }

        SectionTitle("تجربه تمرین")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Experience.entries.forEach { e ->
                FilterChip(p.experience == e, { p = p.copy(experience = e) }, { Text(e.fa) })
            }
        }

        SectionTitle("هدفت چیه؟")
        Goal.entries.forEach { g ->
            FilterChip(
                selected = p.goal == g,
                onClick = { p = p.copy(goal = g) },
                label = { Text("${g.fa} — ${g.desc}") },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        SliderRow("روز تمرین در هفته", "${faNum(p.daysPerWeek)} روز", p.daysPerWeek.toFloat(), 2f..6f, steps = 3) {
            p = p.copy(daysPerWeek = it.roundToInt())
        }
        SliderRow("مدت هر جلسه", "${faNum(p.sessionMinutes)} دقیقه", p.sessionMinutes.toFloat(), 20f..120f, steps = 9) {
            p = p.copy(sessionMinutes = (it.roundToInt() / 10) * 10)
        }

        }
        GroupCard("امکانات و محدودیت") {
        SectionTitle("امکانات تمرین")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Equipment.entries.forEach { e ->
                FilterChip(p.equipment == e, { p = p.copy(equipment = e) }, { Text(e.fa) })
            }
        }

        OutlinedTextField(
            value = p.limitations,
            onValueChange = { p = p.copy(limitations = it) },
            label = { Text("محدودیت یا آسیب (اختیاری)") },
            placeholder = { Text("مثلاً زانوی چپ حساس است") },
            shape = RoundedCornerShape(16.dp),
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
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
        ) {
            Text(submitLabel, fontWeight = FontWeight.ExtraBold)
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
private fun SliderRow(
    label: String,
    value: String,
    current: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    onChange: (Float) -> Unit,
) {
    Column {
        Text("$label: $value", fontWeight = FontWeight.SemiBold)
        Slider(value = current, onValueChange = onChange, valueRange = range, steps = steps)
    }
}

@Composable
private fun GroupCard(title: String, content: @Composable () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold)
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
