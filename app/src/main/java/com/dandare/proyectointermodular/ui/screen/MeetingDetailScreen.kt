package com.dandare.proyectointermodular.ui.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.dandare.proyectointermodular.data.model.MeetingStatus
import com.dandare.proyectointermodular.ui.components.common.VaultTopAppBar
import com.dandare.proyectointermodular.ui.navigation.Screen
import com.dandare.proyectointermodular.ui.viewmodel.MeetingDetailViewModel

/**
 * Pantalla de detalle de una reunión.
 *
 * Muestra la información completa de la reunión: imagen de portada, título, fecha,
 * lugar, estado, lista de participantes y juegos en cola. Permite al usuario unirse
 * o abandonar la reunión y, si es el anfitrión, actualizar el estado o eliminarla.
 *
 * @param onNavigateBack Callback para volver a la pantalla anterior.
 * @param onNavigateToRoute Callback genérico de navegación por ruta.
 * @param viewModel ViewModel que gestiona el estado del detalle de la reunión.
 *
 * @author Daniel González Molina
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MeetingDetailScreen(
    onNavigateBack: () -> Unit,
    onNavigateToRoute: (String) -> Unit,
    viewModel: MeetingDetailViewModel = hiltViewModel()
) {
    val meeting by viewModel.meeting.collectAsState()
    val participants by viewModel.participants.collectAsState()
    val isJoining by viewModel.isJoining.collectAsState()
    val currentUserUid = viewModel.currentUserUid

    val tealColor = MaterialTheme.colorScheme.primary
    val backgroundColor = MaterialTheme.colorScheme.background
    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    val insetColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val onSurface = MaterialTheme.colorScheme.onSurface
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)

    Scaffold(
        topBar = {
            VaultTopAppBar(
                title = "GAMEVAULT",
                showBackButton = true,
                onBackClick = onNavigateBack,
                showProfile = false
            )
        },
        containerColor = backgroundColor
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            meeting?.let { item ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Event Header & Hero
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = surfaceColor,
                        border = BorderStroke(1.dp, borderColor)
                    ) {
                        Column {
                            Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                                AsyncImage(
                                    model = item.imageUrl,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop,
                                    alpha = 0.6f
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, MaterialTheme.colorScheme.background),
                                                startY = 100f
                                            )
                                        )
                                )
                            }
                            
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                val dateFormatter = remember { java.text.SimpleDateFormat("MMM dd, yyyy - HH:mm", java.util.Locale.getDefault()) }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val statusColor = when(item.status) {
                                        MeetingStatus.CANCELLED -> MaterialTheme.colorScheme.error
                                        MeetingStatus.COMMENCED -> MaterialTheme.colorScheme.primary
                                        MeetingStatus.FINALIZED -> MaterialTheme.colorScheme.outline
                                        else -> tealColor
                                    }
                                    Surface(
                                        color = statusColor,
                                        shape = CircleShape
                                    ) {
                                        Text(
                                            text = item.status.name.replace("_", " "),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (item.status == MeetingStatus.CANCELLED) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Schedule, contentDescription = null, tint = tealColor, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(dateFormatter.format(java.util.Date(item.calculateEventTimestamp())), style = MaterialTheme.typography.labelMedium, color = tealColor)
                                    }
                                }
                                
                                Text(
                                    item.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = onSurface
                                )
                                
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(item.location, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    item.description.ifEmpty { "Join us for an epic gaming session! Bring your strategy and character sheets." },
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                                
                                val isParticipant = item.participantUids.contains(currentUserUid)
                                val isHost = item.hostUid == currentUserUid
                                val isFinalized = item.status == MeetingStatus.FINALIZED

                                if (isHost) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (!isFinalized) {
                                            val isCancelled = item.status == MeetingStatus.CANCELLED
                                            
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                if (item.status == MeetingStatus.SCHEDULED) {
                                                    Button(
                                                        onClick = { viewModel.updateStatus(MeetingStatus.COMMENCED) },
                                                        modifier = Modifier.weight(1f),
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) { Text("COMMENCE EARLY") }
                                                } else if (item.status == MeetingStatus.COMMENCED) {
                                                    Button(
                                                        onClick = { viewModel.updateStatus(MeetingStatus.SCHEDULED) },
                                                        modifier = Modifier.weight(1f),
                                                        shape = RoundedCornerShape(8.dp),
                                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                                                    ) { Text("REVERT TO UPCOMING") }
                                                }

                                                if (!isCancelled) {
                                                    Button(
                                                        onClick = { viewModel.updateStatus(MeetingStatus.FINALIZED) },
                                                        modifier = Modifier.weight(1f),
                                                        shape = RoundedCornerShape(8.dp),
                                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                                                    ) { Text("FINALIZE") }
                                                }
                                            }

                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedButton(
                                                    onClick = { 
                                                        viewModel.updateStatus(
                                                            if (isCancelled) MeetingStatus.SCHEDULED else MeetingStatus.CANCELLED
                                                        ) 
                                                    },
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) { 
                                                    Text(if (isCancelled) "RESTORE MEETING" else "CANCEL MEETING") 
                                                }

                                                if (!isCancelled) {
                                                    Button(
                                                        onClick = { onNavigateToRoute(Screen.HostMeeting.createRoute(item.id)) },
                                                        modifier = Modifier.weight(1f),
                                                        shape = RoundedCornerShape(8.dp),
                                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                                                    ) {
                                                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("EDIT")
                                                    }
                                                }
                                            }
                                        }
                                        
                                        Button(
                                            onClick = { 
                                                viewModel.softDelete() 
                                                onNavigateBack()
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                        ) { 
                                            Text("DELETE MEETING")
                                        }
                                    }
                                } else {
                                    Button(
                                        onClick = { viewModel.toggleAttendance() },
                                        modifier = Modifier.fillMaxWidth().height(56.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isParticipant) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primary,
                                            contentColor = if (isParticipant) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimary
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        enabled = !isJoining && item.status != MeetingStatus.CANCELLED && item.status != MeetingStatus.FINALIZED
                                    ) {
                                        if (isJoining) {
                                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                                        } else {
                                            Text(
                                                text = if (isParticipant) "LEAVE MEETING" else if (item.status == MeetingStatus.CANCELLED) "MEETING CANCELLED" else if (item.status == MeetingStatus.FINALIZED) "MEETING FINALIZED" else "CONFIRM ATTENDANCE",
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        // Details (Mobile-optimized layout)
                        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            // Countdown (Only if not commenced)
                            if (item.status == MeetingStatus.SCHEDULED) {
                                Surface(
                                    color = surfaceColor,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, borderColor),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                            Text("COMMENCING IN", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Icon(Icons.Default.Timer, contentDescription = null, tint = tealColor, modifier = Modifier.size(16.dp))
                                        }
                                        
                                        val now = System.currentTimeMillis()
                                        val diff = item.calculateEventTimestamp() - now
                                        val days = (diff / (1000 * 60 * 60 * 24)).coerceAtLeast(0)
                                        val hours = ((diff / (1000 * 60 * 60)) % 24).coerceAtLeast(0)
                                        val mins = ((diff / (1000 * 60)) % 60).coerceAtLeast(0)

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                            CountdownBox(String.format(java.util.Locale.getDefault(), "%02d", days), "Days", tealColor, insetColor, Modifier.weight(1f))
                                            CountdownBox(String.format(java.util.Locale.getDefault(), "%02d", hours), "Hrs", tealColor, insetColor, Modifier.weight(1f))
                                            CountdownBox(String.format(java.util.Locale.getDefault(), "%02d", mins), "Min", tealColor, insetColor, Modifier.weight(1f))
                                        }
                                        
                                        Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(borderColor)) {
                                            Box(modifier = Modifier.fillMaxWidth(0.85f).fillMaxHeight().background(tealColor))
                                        }
                                    }
                                }
                            }

                            // Attendants List
                            Surface(
                                color = surfaceColor,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, borderColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Text("Attendants", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = onSurface)
                                        Text("${item.participantUids.size} Joined", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        participants.forEach { user ->
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                                AsyncImage(
                                                    model = user.photoUrl,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(32.dp).clip(CircleShape).border(1.dp, borderColor, CircleShape),
                                                    contentScale = ContentScale.Crop
                                                )
                                                Text(
                                                    text = user.displayName,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = onSurface
                                                )
                                                if (user.uid == item.hostUid) {
                                                    Surface(
                                                        color = tealColor.copy(alpha = 0.1f),
                                                        shape = RoundedCornerShape(4.dp)
                                                    ) {
                                                        Text(
                                                            "HOST",
                                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = tealColor,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        
                                        if (participants.isEmpty()) {
                                            Text("No one has joined yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    // Chat (WIP Marker)
                    Surface(
                        color = surfaceColor,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Chat", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = onSurface)
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = CircleShape
                                    ) {
                                        Text(
                                            "WIP",
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                                    Icon(Icons.Default.FilterList, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                                }
                            }
                            
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                MessageItem("Commander J", "2 hours ago", "Does anyone have the painted mini for the Jaws of the Lion crossover?", tealColor, insetColor)
                                MessageItem("Sarah Scribbles", "45 mins ago", "I'll bring mine! It's fully painted. Also, I can bring some snacks. Any preferences?", tealColor, insetColor)
                                
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), shape = CircleShape) {
                                        Text(
                                            "New Mission: Protocol established",
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            
                            Surface(
                                color = insetColor,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = { }) {
                                        Icon(Icons.Default.AddCircle, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                                    }
                                    Text(
                                        "Transmitting update...",
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    )
                                    IconButton(
                                        onClick = { },
                                        modifier = Modifier.background(tealColor, RoundedCornerShape(8.dp)),
                                        colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.onPrimary)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(100.dp))
                }
            } ?: run {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = tealColor)
            }
        }
    }
}

@Composable
fun CountdownBox(value: String, label: String, tealColor: Color, insetColor: Color, modifier: Modifier = Modifier) {
    Surface(
        color = insetColor,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = tealColor)
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 8.sp)
        }
    }
}

@Composable
fun MessageItem(author: String, time: String, content: String, tealColor: Color, insetColor: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(modifier = Modifier.size(36.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp)))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(author, style = MaterialTheme.typography.labelMedium, color = tealColor, fontWeight = FontWeight.Bold)
                Text(time, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(
                color = insetColor,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(content, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    Text("2", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("Reply", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
