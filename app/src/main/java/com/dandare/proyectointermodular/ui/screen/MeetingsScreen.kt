package com.dandare.proyectointermodular.ui.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.dandare.proyectointermodular.data.model.Meeting
import com.dandare.proyectointermodular.data.model.MeetingStatus
import com.dandare.proyectointermodular.ui.viewmodel.MeetingsViewModel

/**
 * Pantalla que muestra la lista de todas las reuniones.
 *
 * Presenta las reuniones en una lista desplazable con indicación visual de su estado.
 * Permite crear una nueva reunión o acceder al detalle de una existente. Puede
 * mostrarse con o sin Scaffold según si está embebida en el paginador principal.
 *
 * @param onNavigateToHost Callback para navegar a la pantalla de creación de reunión.
 * @param onNavigateToDetail Callback para navegar al detalle de una reunión por su ID.
 * @param showScaffold Si `true`, envuelve la pantalla en un Scaffold con barra superior/inferior.
 * @param viewModel ViewModel que gestiona el estado de la pantalla de reuniones.
 *
 * @author Daniel González Molina
 */
@Composable
fun MeetingsScreen(
    onNavigateToHost: () -> Unit = {},
    onNavigateToDetail: (String) -> Unit = {},
    showScaffold: Boolean = true,
    viewModel: MeetingsViewModel = hiltViewModel()
) {
    val meetings by viewModel.meetings.collectAsState()
    val tealColor = MaterialTheme.colorScheme.primary
    val backgroundColor = MaterialTheme.colorScheme.background
    val surfaceContainer = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    val onSurface = MaterialTheme.colorScheme.onSurface

    if (showScaffold) {
        Scaffold(
            containerColor = backgroundColor,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = onNavigateToHost,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        Icons.Default.Add, 
                        contentDescription = "Host Meeting",
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        ) { innerPadding ->
            MeetingsContent(
                modifier = Modifier.padding(innerPadding),
                meetings = meetings,
                tealColor = tealColor,
                surfaceContainer = surfaceContainer,
                onSurface = onSurface,
                onNavigateToDetail = onNavigateToDetail
            )
        }
    } else {
        Box(modifier = Modifier.fillMaxSize().background(backgroundColor)) {
            MeetingsContent(
                meetings = meetings,
                tealColor = tealColor,
                surfaceContainer = surfaceContainer,
                onSurface = onSurface,
                onNavigateToDetail = onNavigateToDetail
            )
            
            FloatingActionButton(
                onClick = onNavigateToHost,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    Icons.Default.Add, 
                    contentDescription = "Host Meeting",
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@Composable
fun MeetingsContent(
    modifier: Modifier = Modifier,
    meetings: List<Meeting>,
    tealColor: Color,
    surfaceContainer: Color,
    onSurface: Color,
    onNavigateToDetail: (String) -> Unit
) {
    val sortedMeetings = remember(meetings) {
        meetings.sortedWith(
            compareBy<Meeting> {
                when (it.status) {
                    MeetingStatus.COMMENCED -> 0
                    MeetingStatus.SCHEDULED -> 1
                    MeetingStatus.CANCELLED -> 2
                    MeetingStatus.FINALIZED -> 3
                    MeetingStatus.DELETED -> 4
                }
            }.thenBy {
                if (it.status == MeetingStatus.COMMENCED) 0L else kotlin.math.abs(it.calculateEventTimestamp() - System.currentTimeMillis())
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        
        // Section Title
        Text(
            text = "Game Meetings",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Join a table or host your own session.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            if (sortedMeetings.isNotEmpty()) {
                val featured = sortedMeetings.first()
                item {
                    FeaturedMeetingCard(featured, tealColor) { onNavigateToDetail(featured.id) }
                }
                
                item {
                    Text(
                        text = "ALL SESSIONS",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        letterSpacing = 1.5.sp
                    )
                }
                
                items(sortedMeetings.drop(1)) { meeting ->
                    MeetingListItem(meeting, tealColor, surfaceContainer, onClick = { onNavigateToDetail(meeting.id) })
                }
            } else {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(top = 64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No meetings found. Host your own!", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

@Composable
fun FeaturedMeetingCard(meeting: Meeting, tealColor: Color, onClick: () -> Unit) {
    val isCancelled = meeting.status == MeetingStatus.CANCELLED
    val isFinalized = meeting.status == MeetingStatus.FINALIZED
    val isCommenced = meeting.status == MeetingStatus.COMMENCED

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clickable(onClick = onClick)
            .then(if (isFinalized || isCancelled) Modifier.alpha(0.8f) else Modifier),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = meeting.imageUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            
            // Gradient Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f)),
                            startY = 100f
                        )
                    )
            )
            
            // Badges
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .align(Alignment.TopStart),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = when(meeting.status) {
                        MeetingStatus.COMMENCED -> tealColor
                        MeetingStatus.CANCELLED -> MaterialTheme.colorScheme.error
                        MeetingStatus.FINALIZED -> MaterialTheme.colorScheme.outline
                        else -> tealColor
                    },
                    shape = CircleShape
                ) {
                    Text(
                        text = when(meeting.status) {
                            MeetingStatus.COMMENCED -> "LIVE"
                            MeetingStatus.CANCELLED -> "CANCELLED"
                            MeetingStatus.FINALIZED -> "FINALIZED"
                            else -> "NEXT UP"
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = if (meeting.status == MeetingStatus.CANCELLED) MaterialTheme.colorScheme.onError else Color.White
                    )
                }
                
                if (isCommenced) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, tealColor.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Sensors, contentDescription = null, tint = tealColor, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "ONGOING",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = tealColor
                            )
                        }
                    }
                }
            }
            
            // Bottom Info
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = meeting.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val dateFormatter = remember { java.text.SimpleDateFormat("MMM dd, HH:mm", java.util.Locale.getDefault()) }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(dateFormatter.format(java.util.Date(meeting.calculateEventTimestamp())), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Groups, contentDescription = null, tint = tealColor, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${meeting.participantUids.size}/${meeting.totalSlots} slots", style = MaterialTheme.typography.labelSmall, color = tealColor)
                    }
                }
            }
        }
    }
}

@Composable
fun MeetingListItem(
    meeting: Meeting,
    tealColor: Color,
    surfaceContainer: Color,
    onClick: () -> Unit
) {
    val isFinalized = meeting.status == MeetingStatus.FINALIZED
    Surface(
        color = if (isFinalized) surfaceContainer.copy(alpha = 0.5f) else surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (isFinalized) MaterialTheme.colorScheme.outline.copy(alpha = 0.2f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp).then(if (isFinalized) Modifier.alpha(0.7f) else Modifier),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = meeting.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = meeting.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val isFull = meeting.participantUids.size >= meeting.totalSlots
                    val isCancelled = meeting.status == MeetingStatus.CANCELLED
                    val isFinalized = meeting.status == MeetingStatus.FINALIZED
                    val isCommenced = meeting.status == MeetingStatus.COMMENCED

                    val dateFormatter = remember { java.text.SimpleDateFormat("MMM dd", java.util.Locale.getDefault()) }
                    Surface(
                        color = when {
                            isCancelled -> MaterialTheme.colorScheme.errorContainer
                            isFinalized -> MaterialTheme.colorScheme.surfaceVariant
                            isCommenced -> MaterialTheme.colorScheme.primaryContainer
                            isFull -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.secondaryContainer
                        },
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, when {
                            isCancelled -> MaterialTheme.colorScheme.error
                            isFinalized -> MaterialTheme.colorScheme.outline
                            isCommenced -> MaterialTheme.colorScheme.primary
                            isFull -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                        })
                    ) {
                        Text(
                            text = when {
                                isCancelled -> "CANCELLED"
                                isFinalized -> "FINALIZED"
                                isCommenced -> "LIVE"
                                isFull -> "FULL"
                                else -> dateFormatter.format(java.util.Date(meeting.calculateEventTimestamp())).uppercase()
                            },
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isCancelled -> MaterialTheme.colorScheme.onErrorContainer
                                isFinalized -> MaterialTheme.colorScheme.onSurfaceVariant
                                isCommenced -> MaterialTheme.colorScheme.onPrimaryContainer
                                isFull -> MaterialTheme.colorScheme.onErrorContainer
                                else -> MaterialTheme.colorScheme.onSecondaryContainer
                            }
                        )
                    }
                }
                
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (meeting.isVirtual) Icons.Default.Videocam else Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = meeting.location,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${meeting.participantUids.size}/${meeting.totalSlots} filled",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val isFull = meeting.filledSlots >= meeting.totalSlots
                    Text(
                        text = if (isFull) "CLOSED" else "JOIN",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isFull) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
