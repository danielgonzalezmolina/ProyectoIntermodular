package com.dandare.proyectointermodular.ui.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.dandare.proyectointermodular.ui.components.common.VaultTopAppBar
import com.dandare.proyectointermodular.ui.viewmodel.HostMeetingViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HostMeetingScreen(
    onNavigateBack: () -> Unit,
    viewModel: HostMeetingViewModel = hiltViewModel()
) {
    val title by viewModel.title.collectAsState()
    val date by viewModel.date.collectAsState()
    val time by viewModel.time.collectAsState()
    val location by viewModel.location.collectAsState()
    val selectedGameIds by viewModel.selectedGameIds.collectAsState()
    val availableGames by viewModel.availableGames.collectAsState()
    val isSaved by viewModel.isSaved.collectAsState()

    val tealColor = Color(0xFF2DD4BF)
    val backgroundColor = Color(0xFF0B1326)
    val surfaceContainer = Color(0xFF171F33)
    val surfaceContainerLowest = Color(0xFF060E20)
    val onSurface = Color(0xFFDAE2FD)
    val outlineVariant = Color(0xFF3C4A46)

    val grayscaleMatrix = remember {
        ColorMatrix().apply {
            setToSaturation(0f)
        }
    }

    LaunchedEffect(isSaved) {
        if (isSaved) {
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            VaultTopAppBar(
                title = "GAMEVAULT",
                showBackButton = true,
                onBackClick = onNavigateBack,
                showProfile = false
            )
        },
        containerColor = backgroundColor,
        bottomBar = {
            // Fixed Action Bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                color = backgroundColor.copy(alpha = 0.9f),
                tonalElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = onNavigateBack,
                        modifier = Modifier.weight(1f).height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("PREVIOUS", fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))
                    }
                    Button(
                        onClick = { viewModel.finalizeSetup() },
                        modifier = Modifier.weight(1.5f).height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = tealColor),
                        shape = RoundedCornerShape(12.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                        enabled = title.isNotBlank()
                    ) {
                        Text("FINALIZE SETUP", fontWeight = FontWeight.Bold, color = Color(0xFF003731))
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Header
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("STEP 2 OF 4", style = MaterialTheme.typography.labelMedium, color = tealColor, fontWeight = FontWeight.Bold)
                    LinearProgressIndicator(
                        progress = { 0.5f },
                        modifier = Modifier.width(48.dp).height(4.dp).clip(CircleShape),
                        color = tealColor,
                        trackColor = Color(0xFF1E293B),
                    )
                }
                Text("Host a Session", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = onSurface)
                Text("Configure your workshop environment and invite your crew.", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFBACAC5))
            }

            // Bento Form Grid
            // Event Identity & Time
            Surface(
                color = surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("EVENT IDENTIFIER", style = MaterialTheme.typography.labelSmall, color = tealColor, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = title,
                            onValueChange = { viewModel.onTitleChange(it) },
                            placeholder = { Text("e.g., Friday Night Frosthaven", color = Color(0xFF475569)) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = TextFieldDefaults.colors(
                                unfocusedContainerColor = surfaceContainerLowest,
                                focusedContainerColor = surfaceContainerLowest,
                                unfocusedIndicatorColor = outlineVariant,
                                focusedIndicatorColor = tealColor
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("DATE", style = MaterialTheme.typography.labelSmall, color = tealColor, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = date,
                                onValueChange = { viewModel.onDateChange(it) },
                                leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color(0xFF64748B)) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = TextFieldDefaults.colors(
                                    unfocusedContainerColor = surfaceContainerLowest,
                                    focusedContainerColor = surfaceContainerLowest,
                                    unfocusedIndicatorColor = outlineVariant
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("START TIME", style = MaterialTheme.typography.labelSmall, color = tealColor, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = time,
                                onValueChange = { viewModel.onTimeChange(it) },
                                leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null, tint = Color(0xFF64748B)) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = TextFieldDefaults.colors(
                                    unfocusedContainerColor = surfaceContainerLowest,
                                    focusedContainerColor = surfaceContainerLowest,
                                    unfocusedIndicatorColor = outlineVariant
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }
                }
            }

            // Location
            Surface(
                color = surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(modifier = Modifier.fillMaxWidth().height(140.dp)) {
                        AsyncImage(
                            model = "https://images.unsplash.com/photo-1526778548025-fa2f459cd5c1?q=80&w=2066&auto=format&fit=crop",
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            alpha = 0.4f,
                            colorFilter = ColorFilter.colorMatrix(grayscaleMatrix)
                        )
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(tealColor, CircleShape)
                                .align(Alignment.Center)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFF0F172A))
                        }
                    }
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("LOCATION", style = MaterialTheme.typography.labelSmall, color = tealColor, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = location,
                            onValueChange = { viewModel.onLocationChange(it) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = TextFieldDefaults.colors(
                                unfocusedContainerColor = surfaceContainerLowest,
                                focusedContainerColor = surfaceContainerLowest,
                                unfocusedIndicatorColor = outlineVariant
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }
            }

            // Game Picker
            Surface(
                color = surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("SELECT ARSENAL", style = MaterialTheme.typography.labelSmall, color = tealColor, fontWeight = FontWeight.Bold)
                        TextButton(onClick = {}) {
                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp), tint = tealColor)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("BROWSE VAULT", color = tealColor, style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        availableGames.forEach { game ->
                            GameSelectionCard(
                                name = game.name,
                                imageUrl = game.imageUrl,
                                isSelected = game.id in selectedGameIds,
                                tealColor = tealColor,
                                grayscaleMatrix = grayscaleMatrix,
                                onClick = { viewModel.toggleGameSelection(game.id) }
                            )
                        }
                        
                        // Placeholder if empty
                        if (availableGames.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(120.dp, 160.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Transparent)
                                    .border(2.dp, outlineVariant, RoundedCornerShape(12.dp))
                                    .clickable { },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.AddCircle, contentDescription = null, tint = Color(0xFF475569))
                                    Text("ADD GAME", style = MaterialTheme.typography.labelSmall, color = Color(0xFF475569), modifier = Modifier.padding(top = 4.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Summon Crew
            Surface(
                color = surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("SUMMON CREW", style = MaterialTheme.typography.labelSmall, color = tealColor, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(24.dp).background(Color(0xFF334155), CircleShape).border(1.dp, backgroundColor, CircleShape))
                            Box(modifier = Modifier.size(24.dp).offset(x = (-8).dp).background(Color(0xFF475569), CircleShape).border(1.dp, backgroundColor, CircleShape))
                            Text("+3", style = MaterialTheme.typography.labelSmall, color = tealColor, modifier = Modifier.offset(x = (-4).dp))
                        }
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CrewChip("Marcus_Aurelius", tealColor, outlineVariant)
                        CrewChip("TheBoardDiva", tealColor, outlineVariant)
                        
                        Button(
                            onClick = {},
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            border = BorderStroke(1.dp, tealColor.copy(alpha = 0.5f)),
                            shape = CircleShape
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(14.dp), tint = tealColor)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("INVITE FRIENDS", style = MaterialTheme.typography.labelSmall, color = tealColor)
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun GameSelectionCard(name: String, imageUrl: String, isSelected: Boolean, tealColor: Color, grayscaleMatrix: ColorMatrix, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(120.dp, 160.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(2.dp, if (isSelected) tealColor else Color.Transparent, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            modifier = Modifier.fillMaxSize().then(if (!isSelected) Modifier.alpha(0.5f) else Modifier),
            contentScale = ContentScale.Crop,
            colorFilter = if (!isSelected) ColorFilter.colorMatrix(grayscaleMatrix) else null
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color(0xFF0F172A).copy(alpha = 0.8f))
                .padding(8.dp)
        ) {
            Text(name, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
        }
        if (isSelected) {
            Box(
                modifier = Modifier
                    .padding(8.dp)
                    .size(20.dp)
                    .background(tealColor, CircleShape)
                    .align(Alignment.TopEnd),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFF0F172A))
            }
        }
    }
}

@Composable
fun CrewChip(name: String, tealColor: Color, outlineVariant: Color) {
    Surface(
        color = Color(0xFF222A3D),
        shape = CircleShape,
        border = BorderStroke(1.dp, outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(8.dp).background(tealColor, CircleShape))
            Spacer(modifier = Modifier.width(8.dp))
            Text(name, style = MaterialTheme.typography.labelSmall, color = Color(0xFFDAE2FD))
            Spacer(modifier = Modifier.width(4.dp))
            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFF64748B))
        }
    }
}
