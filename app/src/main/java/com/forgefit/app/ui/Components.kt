package com.forgefit.app.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.forgefit.app.domain.EquipNeed
import com.forgefit.app.domain.Exercise
import kotlinx.coroutines.delay

/**
 * Frame animation from the two real photos of the exercise
 * (start/end positions from free-exercise-db), crossfading every
 * ~900ms. Tap to pause/resume. Not a GIF and not generated.
 */
@Composable
fun AnimatedExerciseImage(
    exercise: Exercise,
    modifier: Modifier = Modifier,
    animate: Boolean = true,
) {
    var showEnd by remember(exercise.id) { mutableStateOf(false) }
    var paused by remember(exercise.id) { mutableStateOf(false) }
    LaunchedEffect(exercise.id, animate, paused) {
        if (!animate || paused) return@LaunchedEffect
        while (true) {
            delay(900)
            showEnd = !showEnd
        }
    }
    Box(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .clickable { paused = !paused },
    ) {
        Crossfade(targetState = showEnd, animationSpec = tween(350), label = "frame") { end ->
            AsyncImage(
                model = if (end) exercise.imageEnd else exercise.imageStart,
                contentDescription = exercise.nameFa,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (paused && animate) {
            Text(
                "⏸",
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
fun Chip(text: String, accent: Boolean = false) {
    val shape = RoundedCornerShape(50)
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = if (accent) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .background(
                if (accent) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainerLow,
                shape,
            )
            .then(
                if (accent) Modifier
                else Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape),
            )
            .padding(horizontal = 11.dp, vertical = 5.dp),
    )
}

/** Progress ring with a centred label; fraction is clamped. */
@Composable
fun ProgressRing(
    fraction: Float,
    label: String,
    modifier: Modifier = Modifier,
    size: Dp = 80.dp,
) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    val bar = MaterialTheme.colorScheme.primary
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 10.dp.toPx()
            drawArc(track, -90f, 360f, false,
                style = Stroke(stroke, cap = StrokeCap.Round))
            drawArc(bar, -90f, 360f * fraction.coerceIn(0f, 1f), false,
                style = Stroke(stroke, cap = StrokeCap.Round))
        }
        Text(label, style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold)
    }
}

/** Numbered instruction step with a filled accent badge. */
@Composable
fun StepRow(number: Int, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            Modifier
                .size(28.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(faNum(number), style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f).padding(top = 3.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseRow(exercise: Exercise, subtitle: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            AnimatedExerciseImage(
                exercise,
                Modifier
                    .height(92.dp)
                    .fillMaxWidth(0.30f),
                animate = false,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(exercise.nameFa, style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(3.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Chip(exercise.muscleFa, accent = exercise.equip != EquipNeed.FLOOR)
                    Chip(exercise.category.fa)
                    // The honest equipment label; floor work is the
                    // one highlighted so home users spot it at once.
                    Chip(exercise.equip.fa, accent = exercise.equip == EquipNeed.FLOOR)
                }
            }
        }
    }
}

/**
 * Big selectable option card (goal, equipment): glyph tile, title,
 * one-line subtitle, filled check when selected. Used instead of
 * bare chips wherever the choice needs explaining.
 */
@Composable
fun OptionCard(
    glyph: String,
    title: String,
    subtitle: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    stacked: Boolean = false,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (selected) 4.dp else 1.dp,
        ),
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier,
    ) {
        val glyphTile = @Composable {
            Box(
                Modifier
                    .size(46.dp)
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant,
                        RoundedCornerShape(15.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(glyph, style = MaterialTheme.typography.titleLarge)
            }
        }
        val checkBadge = @Composable {
            if (selected) {
                Box(
                    Modifier
                        .size(26.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(50)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("✓", fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
        val texts = @Composable {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (stacked) {
            // Half-width cards (equipment 2x2): glyph row on top so
            // the Persian title gets the full card width.
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    glyphTile()
                    Spacer(Modifier.weight(1f))
                    checkBadge()
                }
                texts()
            }
        } else {
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                glyphTile()
                Spacer(Modifier.width(12.dp))
                Box(Modifier.weight(1f)) { texts() }
                if (selected) Spacer(Modifier.width(8.dp))
                checkBadge()
            }
        }
    }
}

@Composable
fun SectionTitle(text: String, subtitle: String? = null) {
    Column(Modifier.padding(top = 8.dp, bottom = 2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .width(5.dp)
                    .height(22.dp)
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
            Spacer(Modifier.width(9.dp))
            Text(text, style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold)
        }
        if (subtitle != null) {
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 14.dp, top = 2.dp),
            )
        }
    }
}
