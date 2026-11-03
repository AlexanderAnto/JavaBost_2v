package com.example.javabost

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.jan.supabase.gotrue.auth
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(onSignOut: () -> Unit = {}) {
    var selectedMenu by remember { mutableStateOf("Inicio") }
    var menuExpanded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Obtener los datos reales del usuario autenticado en Supabase
    val currentUser = remember { SupabaseClient.client.auth.currentUserOrNull() }
    val userEmail = currentUser?.email ?: "usuario@email.com"

    // Prioridad: 1. Metadato 'username' (Registro por correo), 2. Metadato 'full_name' / 'name' (Google), 3. Prefijo del correo
    val userName = remember(currentUser) {
        val metaUsername = currentUser?.userMetadata?.get("username")?.toString()?.replace("\"", "")
        val metaFullName = currentUser?.userMetadata?.get("full_name")?.toString()?.replace("\"", "")
            ?: currentUser?.userMetadata?.get("name")?.toString()?.replace("\"", "")

        when {
            !metaUsername.isNullOrBlank() -> metaUsername
            !metaFullName.isNullOrBlank() -> metaFullName
            else -> userEmail.substringBefore("@")
        }
    }

    // Generar iniciales para el avatar del perfil
    val userInitials = remember(userName) {
        val parts = userName.trim().split(" ")
        if (parts.size >= 2) {
            "${parts[0].take(1)}${parts[1].take(1)}".uppercase()
        } else {
            userName.take(2).uppercase()
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070B14))
    ) {
        // Menú Lateral (Sidebar)
        Column(
            modifier = Modifier
                .width(110.dp)
                .fillMaxHeight()
                .background(Color(0xFF0A0F1D))
                .padding(vertical = 16.dp, horizontal = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Logo superior
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "☕", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "JavaBoost",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Opciones del menú
                SidebarItem(icon = Icons.Default.Home, label = "Inicio", isSelected = selectedMenu == "Inicio") { selectedMenu = "Inicio" }
                SidebarItem(icon = Icons.Default.Assignment, label = "Exámenes", isSelected = selectedMenu == "Exámenes") { selectedMenu = "Exámenes" }
                SidebarItem(icon = Icons.Default.EmojiEvents, label = "Logros", isSelected = selectedMenu == "Logros") { selectedMenu = "Logros" }
                SidebarItem(icon = Icons.Default.BarChart, label = "Estadísticas", isSelected = selectedMenu == "Estadísticas") { selectedMenu = "Estadísticas" }
                SidebarItem(icon = Icons.Default.Settings, label = "Configuración", isSelected = selectedMenu == "Configuración") { selectedMenu = "Configuración" }
            }

            // Tarjeta inferior del menú
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF10162B))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Code, contentDescription = null, tint = Color(0xFF6366F1), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "La práctica hace al maestro",
                        color = Color(0xFF94A3B8),
                        fontSize = 8.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "☕ Java", color = Color(0xFFEF4444), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Contenido Principal
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Barra superior (Notificaciones y Perfil con Menú Desplegable)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { }) {
                    Icon(Icons.Default.Notifications, contentDescription = "Notificaciones", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))

                // Contenedor del Perfil y Menú Desplegable
                Box(modifier = Modifier.wrapContentSize(Alignment.TopEnd)) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { menuExpanded = true }
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF6366F1)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = userInitials, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = userName, color = Color.White, fontSize = 12.sp)
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
                    }

                    // Menú desplegable para Cerrar Sesión
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = Color(0xFF10162B)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Cerrar sesión", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold) },
                            onClick = {
                                menuExpanded = false
                                scope.launch {
                                    try {
                                        SupabaseClient.client.auth.signOut()
                                        onSignOut() // Notifica a MainActivity para volver al login
                                    } catch (e: Exception) {
                                        // Manejo de errores
                                    }
                                }
                            },
                            leadingIcon = {
                                Icon(Icons.Default.ExitToApp, contentDescription = null, tint = Color(0xFFEF4444))
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Saludo y Banner superior con el nombre del usuario
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "¡Hola, $userName!",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Hoy es un gran día para seguir\naprendiendo Java.",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                }
                // Ilustración simulada
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E1B4B)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Computer, contentDescription = null, tint = Color(0xFF818CF8))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Tarjeta de Progreso General
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF10162B)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Tu progreso general", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Círculo de porcentaje
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .border(4.dp, Color(0xFF6366F1), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "35%", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                            Text(text = "Nivel 2", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(text = "Principiante", color = Color(0xFF94A3B8), fontSize = 11.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { 0.35f },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = Color(0xFF6366F1),
                                trackColor = Color(0xFF1E293B)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "3 de 8 módulos completados", color = Color(0xFF94A3B8), fontSize = 10.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Sección Módulos de Aprendizaje
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Módulos de aprendizaje", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "Ver todos →",
                    color = Color(0xFF818CF8),
                    fontSize = 11.sp,
                    modifier = Modifier.clickable { }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            ModuleCard(number = "1", title = "Introducción a Java", status = "Completado", statusColor = Color(0xFF10B981))
            ModuleCard(number = "2", title = "Sintaxis básica", status = "En progreso", statusColor = Color(0xFF818CF8))
            ModuleCard(number = "3", title = "Estructuras de control", status = "Bloqueado", statusColor = Color(0xFF64748B))
            ModuleCard(number = "4", title = "Funciones y métodos", status = "Bloqueado", statusColor = Color(0xFF64748B))

            Spacer(modifier = Modifier.height(24.dp))

            // Sección Exámenes Recientes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Exámenes recientes", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "Ver todos →",
                    color = Color(0xFF818CF8),
                    fontSize = 11.sp,
                    modifier = Modifier.clickable { }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            ExamCard(title = "Evaluación de Módulo 1", score = "Calificación: 100%")
            ExamCard(title = "Evaluación de Módulo 2", score = "Calificación: 80%")

            Spacer(modifier = Modifier.height(16.dp))

            // Tarjeta Motivacional Inferior
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF10162B)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "No te rindas, cada error te acerca a la solución.",
                            color = Color.White,
                            fontSize = 11.sp
                        )
                    }
                    Icon(Icons.Default.Code, contentDescription = null, tint = Color(0xFF6366F1))
                }
            }
        }
    }
}

@Composable
fun SidebarItem(icon: ImageVector, label: String, isSelected: Boolean, onClick: () -> Unit) {
    val backgroundColor = if (isSelected) Color(0xFF6366F1) else Color.Transparent
    val contentColor = if (isSelected) Color.White else Color(0xFF94A3B8)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = contentColor, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, color = contentColor, fontSize = 10.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun ModuleCard(number: String, title: String, status: String, statusColor: Color) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF10162B)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = number, color = statusColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(text = status, color = statusColor, fontSize = 10.sp)
                }
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF94A3B8))
        }
    }
}

@Composable
fun ExamCard(title: String, score: String) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF10162B)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF10B981).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(text = score, color = Color(0xFF94A3B8), fontSize = 10.sp)
                }
            }
            Icon(Icons.Default.CheckCircleOutline, contentDescription = null, tint = Color(0xFF10B981))
        }
    }
}