package com.example.cosmeticsapp.ui.compose

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun CosmeticInteractiveCard(
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit
) {
    var selectedSkinType by remember { mutableStateOf("Усі типи шкіри") }
    val skinTypes = listOf("Суха", "Комбінована", "Жирна", "Усі типи шкіри")

    val buttonColor by animateColorAsState(
        targetValue = if (isFavorite) Color(0xFFD81B60) else Color(0xFF6200EE),
        animationSpec = tween(durationMillis = 350),
        label = "favoriteColorAnimation"
    )

    ElevatedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Перевірка сумісності (Jetpack Compose)",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                skinTypes.forEach { type ->
                    FilterChip(
                        selected = selectedSkinType == type,
                        onClick = { selectedSkinType = type },
                        label = { Text(type) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Рекомендовано для: $selectedSkinType",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onToggleFavorite,
                colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isFavorite) "У списку бажань ★" else "Додати до списку бажань ☆")
            }
        }
    }
}