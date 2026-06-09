package com.bookreader.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.bookreader.app.ui.theme.AppTheme
import com.bookreader.app.ui.theme.LocalAppTheme
import com.bookreader.app.ui.theme.Primary
import com.bookreader.app.ui.viewmodel.AuthViewModel
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
class SettingsScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val authViewModel: AuthViewModel = koinInject()
        val currentTheme = LocalAppTheme.current
        var showLogoutDialog by remember { mutableStateOf(false) }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Settings", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)) },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0f)
                    )
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(Modifier.height(8.dp))

                // Theme selection
                Text(
                    "Appearance",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Primary, fontWeight = FontWeight.SemiBold
                    )
                )
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column {
                        ThemeOptionRow("🌑  Dark Mode", currentTheme == AppTheme.DARK) { }
                        HorizontalDivider(color = MaterialTheme.colorScheme.background.copy(alpha = 0.3f))
                        ThemeOptionRow("☀️  Light Mode", currentTheme == AppTheme.LIGHT) { }
                        HorizontalDivider(color = MaterialTheme.colorScheme.background.copy(alpha = 0.3f))
                        ThemeOptionRow("📱  Follow System", currentTheme == AppTheme.SYSTEM) { }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Account section
                Text(
                    "Account",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Primary, fontWeight = FontWeight.SemiBold
                    )
                )
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    ListItem(
                        headlineContent = { Text("Sign Out") },
                        supportingContent = { Text("Clears all cached books and tokens") },
                        trailingContent = {
                            TextButton(
                                onClick = { showLogoutDialog = true },
                                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                            ) { Text("Sign Out") }
                        },
                        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    )
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    "About",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Primary, fontWeight = FontWeight.SemiBold
                    )
                )
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    ListItem(
                        headlineContent = { Text("BookReader") },
                        supportingContent = { Text("v1.0.0 — Kotlin Multiplatform") },
                        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    )
                }
            }
        }

        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                title = { Text("Sign Out?") },
                text = { Text("This will clear all cached book files and your login session.") },
                confirmButton = {
                    Button(
                        onClick = {
                            authViewModel.logout()
                            navigator.popUntilRoot()
                            showLogoutDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) { Text("Sign Out") }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
                }
            )
        }
    }
}

@Composable
private fun ThemeOptionRow(label: String, selected: Boolean, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(label) },
        trailingContent = {
            RadioButton(selected = selected, onClick = onClick, colors = RadioButtonDefaults.colors(selectedColor = Primary))
        },
        modifier = Modifier.padding(vertical = 2.dp)
    )
}
