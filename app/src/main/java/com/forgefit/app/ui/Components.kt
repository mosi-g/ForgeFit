package com.forgefit.app.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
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
            .clip(RoundedCornerShape(16.dp))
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
                    .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
fun Chip(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
fun ExerciseRow(exercise: Exercise, subtitle: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AnimatedExerciseImage(
                exercise,
                Modifier
                    .height(72.dp)
                    .fillMaxWidth(0.28f),
                animate = false,
            )
            Spacer(Modifier.padding(6.dp))
            Column(Modifier.weight(1f)) {
                Text(exercise.nameFa, fontWeight = FontWeight.Bold)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Row { Chip(exercise.muscleFa); Spacer(Modifier.padding(3.dp)); Chip(exercise.category.fa) }
            }
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(vertical = 8.dp),
    )
}
