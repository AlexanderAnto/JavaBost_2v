package com.example.javabost

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import io.github.jan.supabase.gotrue.auth
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    isDarkMode: Boolean,
    localizationManager: LocalizationManager,
    onThemeChanged: (Boolean) -> Unit,
    onLanguageChanged: (String) -> Unit,
    onNavigateToResetPassword: () -> Unit,
    onAccountDeletedOrSignedOut: () -> Unit,
    onNavigateToEditProfile: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val bgColor = if (isDarkMode) Color(0xFF070B14) else Color(0xFFF8FAFC)
    val cardColor = if (isDarkMode) Color(0xFF10162B) else Color(0xFFFFFFFF)
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val secondaryTextColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
    val borderColor = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFE2E8F0)
    val dividerColor = borderColor

    val currentUser = remember { SupabaseClient.client.auth.currentUserOrNull() }
    val userEmail = currentUser?.email ?: "usuario@gmail.com"
    val userName = remember(currentUser) {
        val metaUsername = currentUser?.userMetadata?.get("username")?.toString()?.replace("\"", "")
        val metaFullName = currentUser?.userMetadata?.get("full_name")?.toString()?.replace("\"", "")
        when {
            !metaUsername.isNullOrBlank() -> metaUsername
            !metaFullName.isNullOrBlank() -> metaFullName
            else -> userEmail.substringBefore("@")
        }
    }

    val userInitials = remember(userName) {
        val parts = userName.trim().split(" ")
        if (parts.size >= 2) "${parts[0].take(1)}${parts[1].take(1)}".uppercase()
        else userName.take(2).uppercase()
    }

    var notificationsEnabled by remember {
        mutableStateOf(PracticeReminderScheduler.isNotificationsEnabled(context))
    }
    var soundEnabled by remember {
        mutableStateOf(PracticeReminderScheduler.isSoundEnabled(context))
    }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            PracticeReminderScheduler.setNotificationsEnabled(context, true)
            notificationsEnabled = true
            Toast.makeText(
                context,
                if (localizationManager.currentLang == "en") "Daily reminders enabled" else "Recordatorios diarios activados",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            PracticeReminderScheduler.setNotificationsEnabled(context, false)
            notificationsEnabled = false
            Toast.makeText(
                context,
                if (localizationManager.currentLang == "en") "Notification permission denied" else "Permiso de notificación denegado",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = localizationManager.getString("settings_title"),
            color = textColor,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = localizationManager.getString("settings_subtitle"),
            color = secondaryTextColor,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Tarjeta: Perfil de usuario
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = localizationManager.getString("user_profile"),
                    color = textColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Avatar, Nombre y Correo alineados horizontalmente
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF3B82F6)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = userInitials,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = userName, color = textColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(text = userEmail, color = secondaryTextColor, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Botón de editar perfil reubicado debajo
                OutlinedButton(
                    onClick = { onNavigateToEditProfile() },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF3B82F6)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1D4ED8)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = localizationManager.getString("edit_profile"), fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Sección de Preferencias
        Text(
            text = localizationManager.getString("preferences"),
            color = textColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                // Tema
                SettingRowClickable(
                    icon = Icons.Default.DarkMode,
                    title = localizationManager.getString("theme"),
                    textColor = textColor,
                    secondaryColor = secondaryTextColor,
                    trailingText = if (isDarkMode) localizationManager.getString("dark_mode") else localizationManager.getString("light_mode")
                ) {
                    onThemeChanged(!isDarkMode)
                }
                HorizontalDivider(color = dividerColor, thickness = 0.5.dp)

                // Idioma (Alterna entre es y en)
                SettingRowClickable(
                    icon = Icons.Default.Language,
                    title = localizationManager.getString("language"),
                    textColor = textColor,
                    secondaryColor = secondaryTextColor,
                    trailingText = if (localizationManager.currentLang == "es") localizationManager.getString("spanish") else localizationManager.getString("english")
                ) {
                    val newLang = if (localizationManager.currentLang == "es") "en" else "es"
                    onLanguageChanged(newLang)
                }
                HorizontalDivider(color = dividerColor, thickness = 0.5.dp)

                // Recordatorios diarios tipo Duolingo
                SettingRowSwitch(
                    icon = Icons.Default.Notifications,
                    title = localizationManager.getString("notifications"),
                    textColor = textColor,
                    checked = notificationsEnabled
                ) { enabled ->
                    if (enabled) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                PracticeReminderScheduler.setNotificationsEnabled(context, true)
                                notificationsEnabled = true
                            } else {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        } else {
                            PracticeReminderScheduler.setNotificationsEnabled(context, true)
                            notificationsEnabled = true
                        }
                    } else {
                        PracticeReminderScheduler.setNotificationsEnabled(context, false)
                        notificationsEnabled = false
                    }
                }
                HorizontalDivider(color = dividerColor, thickness = 0.5.dp)

                // Sonido de recordatorios
                SettingRowSwitch(
                    icon = Icons.Default.VolumeUp,
                    title = localizationManager.getString("sound_notifications"),
                    textColor = textColor,
                    checked = soundEnabled
                ) { enabled ->
                    PracticeReminderScheduler.setSoundEnabled(context, enabled)
                    soundEnabled = enabled
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Sección Cuenta
        Text(
            text = localizationManager.getString("account"),
            color = textColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                SettingRowClickable(
                    icon = Icons.Default.LockReset,
                    title = localizationManager.getString("change_password"),
                    textColor = textColor
                ) {
                    onNavigateToResetPassword()
                }
                HorizontalDivider(color = dividerColor, thickness = 0.5.dp)
                SettingRowClickable(
                    icon = Icons.Default.ExitToApp,
                    title = localizationManager.getString("sign_out"),
                    textColor = textColor
                ) {
                    scope.launch {
                        try {
                            SupabaseClient.client.auth.signOut()
                        } catch (_: Exception) {
                        }
                        onAccountDeletedOrSignedOut()
                    }
                }
                HorizontalDivider(color = dividerColor, thickness = 0.5.dp)
                SettingRowClickable(
                    icon = Icons.Default.DeleteForever,
                    title = localizationManager.getString("delete_account"),
                    textColor = Color(0xFFEF4444)
                ) {
                    showDeleteDialog = true
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { if (!isDeleting) showDeleteDialog = false },
            containerColor = cardColor,
            title = {
                Text(
                    text = localizationManager.getString("delete_dialog_title"),
                    color = textColor,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = localizationManager.getString("delete_dialog_desc"),
                    color = secondaryTextColor,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            isDeleting = true
                            try {
                                SupabaseClient.client.auth.signOut()
                                Toast.makeText(context, "Cuenta eliminada correctamente", Toast.LENGTH_LONG).show()
                                showDeleteDialog = false
                                onAccountDeletedOrSignedOut()
                            } catch (e: Exception) {
                                Toast.makeText(context, "Error al eliminar: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                            } finally {
                                isDeleting = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    enabled = !isDeleting
                ) {
                    if (isDeleting) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp))
                    } else {
                        Text(localizationManager.getString("delete_confirm"), color = Color.White)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = false },
                    enabled = !isDeleting
                ) {
                    Text(localizationManager.getString("delete_cancel"), color = textColor)
                }
            }
        )
    }
}

@Composable
fun SettingRowSwitch(
    icon: ImageVector,
    title: String,
    textColor: Color,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(title, color = textColor, fontSize = 13.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF3B82F6)
            )
        )
    }
}

@Composable
fun SettingRowClickable(
    icon: ImageVector,
    title: String,
    textColor: Color = Color.White,
    secondaryColor: Color = Color(0xFF94A3B8),
    trailingText: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(title, color = textColor, fontSize = 13.sp)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (trailingText != null) {
                Text(trailingText, color = secondaryColor, fontSize = 12.sp)
                Spacer(modifier = Modifier.width(4.dp))
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = secondaryColor,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}