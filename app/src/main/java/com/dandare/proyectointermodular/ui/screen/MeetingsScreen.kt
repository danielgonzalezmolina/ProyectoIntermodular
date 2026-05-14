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
import com.dandare.proyectointermodular.ui.viewmodel.MeetingsViewModel

@Composable
fun MeetingsScreen(
    onNavigateToHost: () -> Unit = {},
    onNavigateToDetail: (Int) -> Unit = {},
    viewModel: MeetingsViewModel = hiltViewModel()
) {
    val meetings by viewModel.meetings.collectAsState()
    val tealColor = Color(0xFF2DD4BF)
    val backgroundColor = Color(0xFF0B1326)
    val surfaceContainer = Color(0xFF171F33)
    val onSurface = Color(0xFFDAE2FD)

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            // Section Title
            Text(
                text = "Game Meetings",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = onSurface
            )
            Text(
                text = "Join a table or host your own session.",
                style = MaterialTheme.typography.bodyMedium,
                color = onSurface.copy(alpha = 0.7f)
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MeetingFilterChip(label = "Upcoming", selected = true, tealColor = tealColor)
                MeetingFilterChip(label = "Past", selected = false, tealColor = tealColor)
                MeetingFilterChip(label = "Invites", selected = false, tealColor = tealColor, hasIndicator = true)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                if (meetings.isNotEmpty()) {
                    val featured = meetings.first()
                    item {
                        FeaturedMeetingCard(featured, tealColor, onClick = { onNavigateToDetail(featured.id) })
                    }
                    
                    item {
                        Text(
                            text = "AVAILABLE SESSIONS",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = onSurface.copy(alpha = 0.5f),
                            letterSpacing = 1.5.sp
                        )
                    }
                    
                    items(meetings.drop(1)) { meeting ->
                        MeetingListItem(meeting, tealColor, surfaceContainer, onSurface, onClick = { onNavigateToDetail(meeting.id) })
                    }
                } else {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(top = 64.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No meetings found. Host your own!", color = onSurface.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }

        // FAB
        FloatingActionButton(
            onClick = onNavigateToHost,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 24.dp, end = 16.dp),
            containerColor = tealColor,
            contentColor = Color(0xFF0F172A),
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

@Composable
fun MeetingFilterChip(
    label: String,
    selected: Boolean,
    tealColor: Color,
    hasIndicator: Boolean = false
) {
    Surface(
        color = if (selected) tealColor.copy(alpha = 0.2f) else Color(0xFF222A3D),
        shape = CircleShape,
        border = BorderStroke(1.dp, if (selected) tealColor.copy(alpha = 0.5f) else Color(0xFF3C4A46))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) tealColor else Color(0xFFBACAC5),
                fontWeight = FontWeight.SemiBold
            )
            if (hasIndicator) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(tealColor, CircleShape)
                )
            }
        }
    }
}

@Composable
fun FeaturedMeetingCard(meeting: Meeting, tealColor: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF334155))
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
                            colors = listOf(Color.Transparent, Color(0xFF020617).copy(alpha = 0.9f)),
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
                    color = tealColor,
                    shape = CircleShape
                ) {
                    Text(
                        text = "NEXT UP",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF003731)
                    )
                }
                Surface(
                    color = Color(0xFF0F172A).copy(alpha = 0.8f),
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
                            text = "LIVE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = tealColor
                        )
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color(0xFFBACAC5), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${meeting.date}, ${meeting.time}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFBACAC5))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Groups, contentDescription = null, tint = tealColor, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${meeting.filledSlots}/${meeting.totalSlots} slots", style = MaterialTheme.typography.labelSmall, color = tealColor)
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
    onSurface: Color,
    onClick: () -> Unit
) {
    Surface(
        color = surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF3C4A46).copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = meeting.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp)),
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
                        color = onSurface
                    )
                    val isFull = meeting.filledSlots >= meeting.totalSlots
                    Surface(
                        color = if (isFull) Color(0xFF441111) else Color(0xFF1E293B),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, if (isFull) Color(0xFF882222) else tealColor.copy(alpha = 0.2f))
                    ) {
                        Text(
                            text = if (isFull) "FULL" else meeting.date.take(3).uppercase(),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isFull) Color(0xFFFFB4AB) else tealColor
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
                        tint = Color(0xFFBACAC5),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = meeting.location,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFBACAC5)
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${meeting.filledSlots}/${meeting.totalSlots} filled",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFBACAC5)
                    )
                    val isFull = meeting.filledSlots >= meeting.totalSlots
                    Text(
                        text = if (isFull) "CLOSED" else "JOIN",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isFull) Color(0xFF64748B) else tealColor
                    )
                }
            }
        }
    }
}
