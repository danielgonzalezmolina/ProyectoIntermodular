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
import com.dandare.proyectointermodular.ui.components.common.VaultTopAppBar
import com.dandare.proyectointermodular.ui.viewmodel.MeetingDetailViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MeetingDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: MeetingDetailViewModel = hiltViewModel()
) {
    val meeting by viewModel.meeting.collectAsState()
    val queuedGames by viewModel.queuedGames.collectAsState()

    val tealColor = Color(0xFF2DD4BF)
    val backgroundColor = Color(0xFF0B1326)
    val surfaceColor = Color(0xFF0F172A)
    val insetColor = Color(0xFF060E20)
    val onSurface = Color(0xFFDAE2FD)
    val borderColor = Color(0xFF1E293B)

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
                                                colors = listOf(Color.Transparent, Color(0xFF0F172A)),
                                                startY = 100f
                                            )
                                        )
                                )
                            }
                            
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        color = tealColor,
                                        shape = CircleShape
                                    ) {
                                        Text(
                                            text = "UPCOMING EVENT",
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF003731)
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = tealColor, modifier = Modifier.size(14.dp))
                                        Text(item.location, style = MaterialTheme.typography.labelMedium, color = tealColor)
                                    }
                                }
                                
                                Text(
                                    item.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = onSurface
                                )
                                
                                Text(
                                    item.description.ifEmpty { "Join us for an epic gaming session! Bring your strategy and character sheets." },
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color(0xFF94A3B8)
                                )
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                Button(
                                    onClick = { },
                                    modifier = Modifier.fillMaxWidth().height(56.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = tealColor),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("RESERVE SEAT", fontWeight = FontWeight.Bold, color = Color(0xFF003731))
                                }
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        // Countdown & Details (Mobile-optimized layout)
                        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            // Countdown
                            Surface(
                                color = surfaceColor,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, borderColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text("COMMENCING IN", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                                        Icon(Icons.Default.Timer, contentDescription = null, tint = tealColor, modifier = Modifier.size(16.dp))
                                    }
                                    
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        CountdownBox("02", "Days", tealColor, insetColor, Modifier.weight(1f))
                                        CountdownBox("14", "Hrs", tealColor, insetColor, Modifier.weight(1f))
                                        CountdownBox("55", "Min", tealColor, insetColor, Modifier.weight(1f))
                                    }
                                    
                                    Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(borderColor)) {
                                        Box(modifier = Modifier.fillMaxWidth(0.85f).fillMaxHeight().background(tealColor))
                                    }
                                }
                            }

                            // Game Queue
                            Surface(
                                color = surfaceColor,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, borderColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("Game Queue", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = onSurface)
                                    
                                    queuedGames.forEach { game ->
                                        QueueItem(game.name, "Host", "12", tealColor, insetColor, game.imageUrl)
                                    }
                                    
                                    if (queuedGames.isEmpty()) {
                                        Text("No games proposed yet.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
                                    }

                                    OutlinedButton(
                                        onClick = { },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, borderColor)
                                    ) {
                                        Text("ADD PROPOSAL", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                                    }
                                }
                            }
                            
                            // War Council
                            Surface(
                                color = surfaceColor,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, borderColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Text("War Council", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = onSurface)
                                        Text("${item.filledSlots} / ${item.totalSlots} Slots", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                                    }
                                    
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Box {
                                            Box(modifier = Modifier.size(40.dp).background(Color(0xFF334155), CircleShape).border(1.dp, borderColor, CircleShape))
                                            Box(modifier = Modifier.size(10.dp).background(tealColor, CircleShape).border(1.dp, surfaceColor, CircleShape).align(Alignment.BottomEnd))
                                        }
                                        Box(modifier = Modifier.size(40.dp).alpha(0.8f).background(Color(0xFF475569), CircleShape).border(1.dp, borderColor, CircleShape))
                                        Box(modifier = Modifier.size(40.dp).alpha(0.8f).background(Color(0xFF1E293B), CircleShape).border(1.dp, borderColor, CircleShape))
                                        Box(
                                            modifier = Modifier.size(40.dp).border(1.dp, borderColor, RoundedCornerShape(8.dp)).clickable { },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF475569), modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    // Discussion Board (Mission Log)
                    Surface(
                        color = surfaceColor,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text("Mission Log", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = onSurface)
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(20.dp))
                                    Icon(Icons.Default.FilterList, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(20.dp))
                                }
                            }
                            
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                MessageItem("Commander J", "2 hours ago", "Does anyone have the painted mini for the Jaws of the Lion crossover?", tealColor, insetColor)
                                MessageItem("Sarah Scribbles", "45 mins ago", "I'll bring mine! It's fully painted. Also, I can bring some snacks. Any preferences?", tealColor, insetColor)
                                
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(color = Color(0xFF1E293B).copy(alpha = 0.5f), shape = CircleShape) {
                                        Text(
                                            "New Mission: Protocol established",
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF64748B),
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
                                        Icon(Icons.Default.AddCircle, contentDescription = null, tint = Color(0xFF64748B))
                                    }
                                    Text(
                                        "Transmitting update...",
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF475569)
                                    )
                                    IconButton(
                                        onClick = { },
                                        modifier = Modifier.background(tealColor, RoundedCornerShape(8.dp))
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color(0xFF0F172A), modifier = Modifier.size(20.dp))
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
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B), fontSize = 8.sp)
        }
    }
}

@Composable
fun QueueItem(title: String, proposer: String, votes: String, tint: Color, insetColor: Color, imageUrl: String? = null) {
    Surface(
        color = insetColor,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (imageUrl != null) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(4.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(modifier = Modifier.size(40.dp).background(Color(0xFF1E293B), RoundedCornerShape(4.dp)))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelMedium, color = Color.White)
                Text("Proposed by $proposer", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
            }
            Column(horizontalAlignment = Alignment.End) {
                Icon(Icons.Default.KeyboardArrowUp, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                Text(votes, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = tint)
            }
        }
    }
}

@Composable
fun MessageItem(author: String, time: String, content: String, tealColor: Color, insetColor: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(modifier = Modifier.size(36.dp).background(Color(0xFF334155), RoundedCornerShape(8.dp)))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(author, style = MaterialTheme.typography.labelMedium, color = tealColor, fontWeight = FontWeight.Bold)
                Text(time, style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
            }
            Surface(
                color = insetColor,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(content, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium, color = Color.White)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.Favorite, contentDescription = null, tint = Color(0xFF64748B), modifier = Modifier.size(14.dp))
                    Text("2", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                }
                Text("Reply", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
            }
        }
    }
}
