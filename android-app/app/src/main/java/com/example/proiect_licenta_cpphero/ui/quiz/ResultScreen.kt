package com.example.proiect_licenta_cpphero.ui.quiz

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proiect_licenta_cpphero.ui.theme.CyanPrimary
import com.example.proiect_licenta_cpphero.ui.theme.NavyDark

@Composable
fun ResultScreen(
    score: Int,
    xpEarned: Int,
    xpTotal: Int,
    onContinue: () -> Unit
) {
    val isPerfect = xpEarned == 50

    // Animatie de bounce la aparitia ecranului
    val scale = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDark)
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Emoji in functie de rezultat
        Text(
            text = if (isPerfect) "🏆" else "✅",
            fontSize = 80.sp,
            modifier = Modifier.scale(scale.value)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = if (isPerfect) "Perfect!" else "Nivel completat!",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = CyanPrimary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (isPerfect) "Nicio greșeală — extraordinar!" else "Continuă să exersezi!",
            fontSize = 15.sp,
            color = Color.White.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Card cu statistici
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.05f)
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ResultRow(label = "Scor sesiune", value = "$score puncte")
                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                ResultRow(label = "XP câștigat", value = "+$xpEarned XP", valueColor = CyanPrimary)
                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                ResultRow(label = "XP total", value = "$xpTotal XP")
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary)
        ) {
            Text(
                text = "Înapoi la niveluri",
                color = NavyDark,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
fun ResultRow(
    label: String,
    value: String,
    valueColor: Color = Color.White
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 15.sp
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}