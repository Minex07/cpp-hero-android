package com.example.proiect_licenta_cpphero.ui.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import com.example.proiect_licenta_cpphero.viewmodel.ProgressViewModel

@Composable
fun ProgressScreen(
    selectedTab: String = "progress",
    onTabClick: (String) -> Unit = {}
) {
    val progressViewModel: ProgressViewModel = viewModel()
    val stats by progressViewModel.stats.collectAsState()
    val isLoading by progressViewModel.isLoading.collectAsState()
    val isDark = ThemeState.isDarkTheme

    LaunchedEffect(Unit) {
        progressViewModel.loadStats()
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
                text = "Progresul tău",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = CyanPrimary
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (isLoading) {
                CircularProgressIndicator(color = CyanPrimary)
            } else if (stats != null) {

                // Card XP
                StatCard(
                    icon = "⚡",
                    title = "XP Total",
                    value = "${stats!!.xp_total} XP",
                    isDark = isDark
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Card Streak curent
                StatCard(
                    icon = "🔥",
                    title = "Streak curent",
                    value = "${stats!!.streak_current} zile",
                    isDark = isDark
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Card Streak maxim
                StatCard(
                    icon = "🏅",
                    title = "Streak maxim",
                    value = "${stats!!.streak_max} zile",
                    isDark = isDark
                )

            } else {
                Text(
                    text = "Nu s-au putut încărca statisticile.",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 14.sp
                )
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
fun StatCard(
    icon: String,
    title: String,
    value: String,
    isDark: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.05f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = icon, fontSize = 28.sp)
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = title,
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = CyanPrimary
            )
        }
    }
}