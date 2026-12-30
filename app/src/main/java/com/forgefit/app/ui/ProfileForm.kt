package com.forgefit.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.forgefit.app.domain.ActivityLevel
import com.forgefit.app.domain.Equipment
import com.forgefit.app.domain.Experience
import com.forgefit.app.domain.Goal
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
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedTextField(
            value = p.name,
            onValueChange = { p = p.copy(name = it) },
            label = { Text("اسمت چیه؟") },
            singleLine = true,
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
        )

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
            modifier = Modifier.fillMaxWidth(),
        )
        if (p.limitations.isNotBlank()) {
            Text(
                "یادداشتت ذخیره می‌شود؛ حرکات دردناک را حذف کن و برای آسیب با پزشک یا فیزیوتراپ مشورت کن.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(6.dp))
        Button(
            onClick = { onSubmit(p.copy(name = p.name.trim())) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Text(submitLabel, fontWeight = FontWeight.Bold)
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
