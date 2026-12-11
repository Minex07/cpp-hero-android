package com.example.proiect_licenta_cpphero.ui.leaderboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proiect_licenta_cpphero.ui.home.BottomNavBar
import com.example.proiect_licenta_cpphero.ui.theme.CyanPrimary
import com.example.proiect_licenta_cpphero.ui.theme.NavyDark
import com.example.proiect_licenta_cpphero.ui.theme.ThemeState
import com.example.proiect_licenta_cpphero.viewmodel.LeaderboardViewModel

@Composable
fun LeaderboardScreen(
    selectedTab: String = "leaderboard",
    onTabClick: (String) -> Unit = {}
) {
    val leaderboardViewModel: LeaderboardViewModel = viewModel()
    val entries by leaderboardViewModel.entries.collectAsState()
    val isLoading by leaderboardViewModel.isLoading.collectAsState()
    val isDark = ThemeState.isDarkTheme

    LaunchedEffect(Unit) {
        leaderboardViewModel.loadLeaderboard()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .padding(bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = "🏆 Leaderboard",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = CyanPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Top jucători globali",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.5f)
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading) {
                CircularProgressIndicator(color = CyanPrimary)
            } else if (entries.isEmpty()) {
                Text(
                    text = "Nu există jucători încă.",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 14.sp
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(entries) { index, entry ->
                        LeaderboardRow(
                            position = index + 1,
                            username = entry.username,
                            xp = entry.xp_total,
                            streak = entry.streak_current
                        )
                    }
                }
            }
        }

        BottomNavBar(
            isDark = isDark,
            selectedTab = selectedTab,
            onTabClick = onTabClick,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun LeaderboardRow(
    position: Int,
    username: String,
    xp: Int,
    streak: Int
) {
    val medalEmoji = when (position) {
        1 -> "🥇"
        2 -> "🥈"
        3 -> "🥉"
        else -> "  $position."
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = when (position) {
                1 -> Color(0xFFFFD700).copy(alpha = 0.1f)
                2 -> Color(0xFFC0C0C0).copy(alpha = 0.1f)
                3 -> Color(0xFFCD7F32).copy(alpha = 0.1f)
                else -> Color.White.copy(alpha = 0.04f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = medalEmoji,
                    fontSize = 20.sp,
                    modifier = Modifier.width(40.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = username,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "🔥 $streak zile streak",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
            }
            Text(
                text = "$xp XP",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = CyanPrimary
            )
        }
    }
}