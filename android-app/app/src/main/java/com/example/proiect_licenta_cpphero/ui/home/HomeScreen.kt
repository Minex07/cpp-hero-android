package com.example.proiect_licenta_cpphero.ui.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proiect_licenta_cpphero.R
import com.example.proiect_licenta_cpphero.model.Difficulty
import com.example.proiect_licenta_cpphero.model.Level
import com.example.proiect_licenta_cpphero.ui.theme.ThemeState
import com.example.proiect_licenta_cpphero.utils.Constants

@Composable
fun HomeScreen(
    onLevelClick: (Level) -> Unit,
    unlockedLevels: Set<Int> = setOf(1),
    selectedTab: String = "home",
    onTabClick: (String) -> Unit = {}
) {
    val isDark = ThemeState.isDarkTheme

    Box(modifier = Modifier.fillMaxSize()) {

        // Dark mode
        if (isDark) {
            Image(
                painter = painterResource(id = R.drawable.backround_chero_dark),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Overlay semi-transparent
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x66000000))
            )
        } else {
            // Light mode
            Image(
                painter = painterResource(id = R.drawable.backround_chero_light),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x33FFFFFF))
            )
        }

        Column(modifier = Modifier.fillMaxSize()) {

            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween

            ) {
                // Logo
                Image(
                    painter = painterResource(id = R.drawable.logo_happy),
                    contentDescription = "C++ Hero Logo",
                    modifier = Modifier
                        .height(80.dp)
                        .width(160.dp),
                    contentScale = ContentScale.Fit
                )

                // Buton Dark/Light toggle
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (isDark) Color(0xFF1F2340) else Color(0xFFDDE3F0)
                        )
                        .clickable { ThemeState.isDarkTheme = !ThemeState.isDarkTheme }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (isDark) "☀️ Light" else "🌙 Dark",
                        fontSize = 13.sp,
                        color = if (isDark) Color.White else Color(0xFF1A3A5C),
                        fontWeight = FontWeight.Medium

                    )
                }
            }

            Text(
                text = "Alege un nivel",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) Color.White else Color(0xFF1A3A5C),
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Lista niveluri scrollabila
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Constants.LEVELS.forEachIndexed { index, level ->
                    val isUnlocked = level.id in unlockedLevels
                    LevelCard(
                        level = level.copy(isUnlocked = isUnlocked),
                        index = index,
                        isDark = isDark,
                        onClick = { onLevelClick(level) }
                    )
                }
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        // Bottom navigation bar
        BottomNavBar(
            isDark = isDark,
            selectedTab = selectedTab,
            onTabClick = onTabClick,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun LevelCard(
    level: Level,
    index: Int,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val isUnlocked = level.isUnlocked

    // Animatie bounce la aparitie
    val scale = remember { Animatable(0.85f) }
    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    // Alternare stanga/dreapta
    val alignment = if (index % 2 == 0) Alignment.CenterStart else Alignment.CenterEnd

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = alignment
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.80f)
                .scale(scale.value)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    when {
                        isUnlocked && isDark -> Color(0xCC1A2744)
                        isUnlocked && !isDark -> Color(0xFFDDE8F8)
                        !isUnlocked && isDark -> Color(0xAA0D1320)
                        else -> Color(0xFFEAEAEA)
                    }
                )
                .border(
                    width = 1.5.dp,
                    color = when {
                        isUnlocked && isDark -> Color(0xFF00E5FF)
                        isUnlocked && !isDark -> Color(0xFF1A3A5C)
                        else -> Color(0xFF2A3A4A)
                    },
                    shape = RoundedCornerShape(16.dp)
                )
                .clickable(enabled = isUnlocked) { onClick() }
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isUnlocked) level.title else "🔒 Blocat",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            isUnlocked && isDark -> Color.White
                            isUnlocked && !isDark -> Color(0xFF1A3A5C)
                            else -> Color(0xFF4A5568)
                        }
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isUnlocked) level.description else "Completează nivelul anterior",
                        fontSize = 12.sp,
                        color = when {
                            isUnlocked && isDark -> Color(0xFFADD8E6)
                            isUnlocked && !isDark -> Color(0xFF4A6080)
                            else -> Color(0xFF8A9BB0)
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    DifficultyBadge(difficulty = level.difficulty, isUnlocked = isUnlocked)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = if (isUnlocked) levelEmoji(level.difficulty) else "🔒",
                    fontSize = 32.sp
                )
            }
        }
    }
}

@Composable
fun BottomNavBar(
    isDark: Boolean,
    selectedTab: String,
    onTabClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                if (isDark) Color(0xEE0A1628) else Color(0xEEF0F4FF)
            )
            .padding(vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavBarItem(icon = "🏠", label = "Home", tabKey = "home", selectedTab = selectedTab, isDark = isDark, onTabClick = onTabClick)
            NavBarItem(icon = "📊", label = "Progress", tabKey = "progress", selectedTab = selectedTab, isDark = isDark, onTabClick = onTabClick)
            NavBarItem(icon = "🏆", label = "Leaderboard", tabKey = "leaderboard", selectedTab = selectedTab, isDark = isDark, onTabClick = onTabClick)
            NavBarItem(icon = "⚙️", label = "Settings", tabKey = "settings", selectedTab = selectedTab, isDark = isDark, onTabClick = onTabClick)
        }
    }
}

@Composable
fun NavBarItem(
    icon: String,
    label: String,
    tabKey: String,
    selectedTab: String,
    isDark: Boolean,
    onTabClick: (String) -> Unit
) {
    val isSelected = selectedTab == tabKey
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onTabClick(tabKey) }
    ) {
        Text(text = icon, fontSize = 24.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = when {
                isSelected && isDark -> Color(0xFF00E5FF)
                isSelected && !isDark -> Color(0xFF1A3A5C)
                isDark -> Color(0xFF8D9DB6)
                else -> Color(0xFF8A9BB0)
            },
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun DifficultyBadge(difficulty: Difficulty, isUnlocked: Boolean) {
    val (label, color) = when (difficulty) {
        Difficulty.BEGINNER -> "Începător" to Color(0xFF4CAF50)
        Difficulty.INTERMEDIATE -> "Intermediar" to Color(0xFFFFC107)
        Difficulty.ADVANCED -> "Avansat" to Color(0xFFF44336)
    }

    Box(
        modifier = Modifier
            .background(
                color = if (isUnlocked) color.copy(alpha = 0.25f) else Color(0xFF1A2030),
                shape = RoundedCornerShape(6.dp)
            )
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = if (isUnlocked) color else Color(0xFF2D3748),
            fontWeight = FontWeight.Medium
        )
    }
}

fun difficultyColor(difficulty: Difficulty): Color {
    return when (difficulty) {
        Difficulty.BEGINNER -> Color(0xFF1B5E20).copy(alpha = 0.6f)
        Difficulty.INTERMEDIATE -> Color(0xFFF57F17).copy(alpha = 0.6f)
        Difficulty.ADVANCED -> Color(0xFFB71C1C).copy(alpha = 0.6f)
    }
}

fun levelEmoji(difficulty: Difficulty): String {
    return when (difficulty) {
        Difficulty.BEGINNER -> "⭐"
        Difficulty.INTERMEDIATE -> "🔥"
        Difficulty.ADVANCED -> "💀"
    }
}