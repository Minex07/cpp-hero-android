package com.example.proiect_licenta_cpphero.ui.settings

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
import com.example.proiect_licenta_cpphero.viewmodel.AuthViewModel
import com.example.proiect_licenta_cpphero.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    authViewModel: AuthViewModel,
    onLogout: () -> Unit,
    selectedTab: String = "settings",
    onTabClick: (String) -> Unit = {}
) {
    val settingsViewModel: SettingsViewModel = viewModel()
    val isDark = ThemeState.isDarkTheme
    val username by authViewModel.username.collectAsState()

    val settingsState by settingsViewModel.settingsState.collectAsState()

    var newUsername by remember { mutableStateOf("") }
    var showChangeUsername by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var isSuccess by remember { mutableStateOf(false) }

    LaunchedEffect(settingsState) {
        when (settingsState) {
            is SettingsViewModel.SettingsState.Success -> {
                feedbackMessage = (settingsState as SettingsViewModel.SettingsState.Success).message
                isSuccess = true
                newUsername = ""
                showChangeUsername = false
                settingsViewModel.resetState()
            }
            is SettingsViewModel.SettingsState.Error -> {
                feedbackMessage = (settingsState as SettingsViewModel.SettingsState.Error).message
                isSuccess = false
                settingsViewModel.resetState()
            }
            else -> {}
        }
    }

    // Dialog confirmare logout
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text(
                    text = "Deconectare",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Ești sigur că vrei să te deconectezi?",
                    color = Color.White.copy(alpha = 0.7f)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    authViewModel.logout()
                    onLogout()
                }) {
                    Text("Da, deconectează-mă", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Anulează", color = CyanPrimary)
                }
            },
            containerColor = Color(0xFF1A2744)
        )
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
                text = "Setări",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = CyanPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Conectat ca: ${username ?: ""}",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.5f)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Mesaj feedback
            if (feedbackMessage != null) {
                Text(
                    text = feedbackMessage!!,
                    color = if (isSuccess) CyanPrimary else Color.Red.copy(alpha = 0.8f),
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Buton schimbare username
            SettingsButton(
                icon = "✏️",
                text = "Schimbă username-ul",
                onClick = { showChangeUsername = !showChangeUsername }
            )

            // Camp schimbare username (vizibil doar cand e deschis)
            if (showChangeUsername) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = newUsername,
                    onValueChange = { newUsername = it },
                    label = { Text("Username nou", color = Color.White.copy(alpha = 0.6f)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = CyanPrimary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (newUsername.isNotBlank()) {
                            settingsViewModel.changeUsername(newUsername)
                        } else {
                            feedbackMessage = "Username-ul nu poate fi gol"
                            isSuccess = false
                        }
                    },
                    enabled = settingsState !is SettingsViewModel.SettingsState.Loading,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary)
                ) {
                    if (settingsState is SettingsViewModel.SettingsState.Loading) {
                        CircularProgressIndicator(color = NavyDark, modifier = Modifier.size(20.dp))
                    } else {
                        Text("Salvează", color = NavyDark, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Buton logout
            SettingsButton(
                icon = "🚪",
                text = "Deconectează-te",
                textColor = Color.Red.copy(alpha = 0.8f),
                onClick = { showLogoutDialog = true }
            )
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
fun SettingsButton(
    icon: String,
    text: String,
    textColor: Color = Color.White,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.05f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = icon, fontSize = 22.sp)
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = text,
                fontSize = 15.sp,
                color = textColor,
                fontWeight = FontWeight.Medium
            )
        }
    }
}