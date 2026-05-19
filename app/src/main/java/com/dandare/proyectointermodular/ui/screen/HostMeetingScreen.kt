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
import com.dandare.proyectointermodular.data.model.CollectionItem
import com.dandare.proyectointermodular.data.model.User
import com.dandare.proyectointermodular.ui.components.common.VaultTopAppBar
import com.dandare.proyectointermodular.ui.viewmodel.HostMeetingViewModel

/**
 * Pantalla de creación y edición de reuniones mediante un formulario multistep.
 *
 * Guía al usuario a través de cuatro pasos: información básica, fecha y lugar,
 * selección de juegos e invitación de amigos. Cuando el `meetingId` está presente
 * en el back stack, el formulario se precarga en modo edición.
 * Navega automáticamente atrás una vez guardada la reunión.
 *
 * @param onNavigateBack Callback para volver a la pantalla anterior.
 * @param viewModel ViewModel que gestiona el estado del formulario de reunión.
 *
 * @author Daniel González Molina
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HostMeetingScreen(
    onNavigateBack: () -> Unit,
    viewModel: HostMeetingViewModel = hiltViewModel()
) {
    val currentStep by viewModel.currentStep.collectAsState()
    val title by viewModel.title.collectAsState()
    val description by viewModel.description.collectAsState()
    val eventTimestamp by viewModel.eventTimestamp.collectAsState()
    val location by viewModel.location.collectAsState()
    val selectedGameIds by viewModel.selectedGameIds.collectAsState()
    val availableGames by viewModel.availableGames.collectAsState()
    val friends by viewModel.friends.collectAsState()
    val selectedFriendUids by viewModel.selectedFriendUids.collectAsState()
    val totalSlots by viewModel.totalSlots.collectAsState()
    val isSaved by viewModel.isSaved.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val tealColor = MaterialTheme.colorScheme.primary
    val backgroundColor = MaterialTheme.colorScheme.background
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)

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
                title = "HOST MEETING",
                showBackButton = true,
                onBackClick = { if (currentStep == 0) onNavigateBack() else viewModel.previousStep() },
                showProfile = false
            )
        },
        containerColor = backgroundColor,
        bottomBar = {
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
                    if (currentStep > 0) {
                        Button(
                            onClick = { viewModel.previousStep() },
                            modifier = Modifier.weight(1f).height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            @Suppress("DEPRECATION")
                            Text("PREVIOUS", fontWeight = FontWeight.Bold)
                        }
                    }
                    
                    Button(
                        onClick = { 
                            if (currentStep < 3) viewModel.nextStep() else viewModel.finalizeSetup() 
                        },
                        modifier = Modifier.weight(1.5f).height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                        enabled = when(currentStep) {
                            0 -> title.isNotBlank()
                            1 -> location.isNotBlank()
                            else -> true
                        } && !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                        } else {
                            @Suppress("DEPRECATION")
                            Text(if (currentStep < 3) "CONTINUE" else "FINALIZE SETUP", fontWeight = FontWeight.Bold)
                        }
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
            // Header Progress
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    @Suppress("DEPRECATION")
                    Text("STEP ${currentStep + 1} OF 4", style = MaterialTheme.typography.labelMedium, color = tealColor, fontWeight = FontWeight.Bold)
                    LinearProgressIndicator(
                        progress = { (currentStep + 1) / 4f },
                        modifier = Modifier.width(100.dp).height(4.dp).clip(CircleShape),
                        color = tealColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                }
                Text(
                    text = when(currentStep) {
                        0 -> "Event Details"
                        1 -> "Location"
                        2 -> "Arsenal Selection"
                        else -> "Summon Crew"
                    }, 
                    style = MaterialTheme.typography.headlineLarge, 
                    fontWeight = FontWeight.Bold, 
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            when (currentStep) {
                0 -> {
                    IdentityStep(
                        title = title,
                        onTitleChange = { viewModel.onTitleChange(it) },
                        description = description,
                        onDescriptionChange = { viewModel.onDescriptionChange(it) },
                        totalSlots = totalSlots,
                        onTotalSlotsChange = { viewModel.onTotalSlotsChange(it) },
                        eventTimestamp = eventTimestamp,
                        onTimestampChange = { viewModel.onEventTimestampChange(it) }
                    )
                }
                1 -> {
                    LocationStep(
                        location = location,
                        onLocationChange = { viewModel.onLocationChange(it) },
                        grayscaleMatrix = grayscaleMatrix
                    )
                }
                2 -> {
                    ArsenalStep(
                        availableGames = availableGames,
                        selectedGameIds = selectedGameIds,
                        onToggleGame = { viewModel.toggleGameSelection(it) },
                        grayscaleMatrix = grayscaleMatrix
                    )
                }
                3 -> {
                    CrewStep(
                        friends = friends,
                        selectedFriendUids = selectedFriendUids,
                        onToggleFriend = { viewModel.toggleFriendSelection(it) }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdentityStep(
    title: String,
    onTitleChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    totalSlots: Int,
    onTotalSlotsChange: (Int) -> Unit,
    eventTimestamp: Long,
    onTimestampChange: (Long) -> Unit
) {
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = eventTimestamp)
    var showDatePicker by remember { mutableStateOf(false) }
    
    val calendar = java.util.Calendar.getInstance().apply { timeInMillis = eventTimestamp }
    val timePickerState = rememberTimePickerState(
        initialHour = calendar.get(java.util.Calendar.HOUR_OF_DAY),
        initialMinute = calendar.get(java.util.Calendar.MINUTE)
    )
    var showTimePicker by remember { mutableStateOf(false) }

    val dateFormatter = remember { java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()) }
    val timeFormatter = remember { java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()) }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        val newCal = java.util.Calendar.getInstance().apply { 
                            timeInMillis = it 
                            set(java.util.Calendar.HOUR_OF_DAY, timePickerState.hour)
                            set(java.util.Calendar.MINUTE, timePickerState.minute)
                        }
                        onTimestampChange(newCal.timeInMillis)
                    }
                    showDatePicker = false
                }) { Text("OK") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val newCal = java.util.Calendar.getInstance().apply { 
                        timeInMillis = eventTimestamp
                        set(java.util.Calendar.HOUR_OF_DAY, timePickerState.hour)
                        set(java.util.Calendar.MINUTE, timePickerState.minute)
                    }
                    onTimestampChange(newCal.timeInMillis)
                    showTimePicker = false
                }) { Text("OK") }
            },
            text = { TimePicker(state = timePickerState) }
        )
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(
                value = title,
                onValueChange = onTitleChange,
                label = { Text("Event Title") },
                placeholder = { Text("e.g., Friday Night Frosthaven") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )

            OutlinedTextField(
                value = description,
                onValueChange = onDescriptionChange,
                label = { Text("Description (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                shape = RoundedCornerShape(8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = totalSlots.toString(),
                    onValueChange = { value ->
                        value.toIntOrNull()?.let { onTotalSlotsChange(it) }
                    },
                    label = { Text("Max Players") },
                    leadingIcon = { Icon(Icons.Default.Groups, null) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                    )
                )
                Spacer(modifier = Modifier.weight(1f))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = dateFormatter.format(java.util.Date(eventTimestamp)),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Date") },
                    leadingIcon = { IconButton(onClick = { showDatePicker = true }) { Icon(Icons.Default.CalendarToday, null) } },
                    modifier = Modifier.weight(1f).clickable { showDatePicker = true },
                    shape = RoundedCornerShape(8.dp),
                    enabled = false,
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                OutlinedTextField(
                    value = timeFormatter.format(java.util.Date(eventTimestamp)),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Time") },
                    leadingIcon = { IconButton(onClick = { showTimePicker = true }) { Icon(Icons.Default.Schedule, null) } },
                    modifier = Modifier.weight(1f).clickable { showTimePicker = true },
                    shape = RoundedCornerShape(8.dp),
                    enabled = false,
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

@Composable
fun LocationStep(
    location: String,
    onLocationChange: (String) -> Unit,
    grayscaleMatrix: ColorMatrix
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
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
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                        .align(Alignment.Center),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("LOCATION", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = location,
                    onValueChange = onLocationChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter street address or virtual link") },
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }
    }
}

@Composable
fun ArsenalStep(
    availableGames: List<CollectionItem>,
    selectedGameIds: Set<Int>,
    onToggleGame: (Int) -> Unit,
    grayscaleMatrix: ColorMatrix
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (availableGames.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().height(200.dp).border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("No games in your collection to host.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            val chunks = availableGames.chunked(2)
            chunks.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    rowItems.forEach { game ->
                        Box(modifier = Modifier.weight(1f)) {
                            GameSelectionCard(
                                name = game.name,
                                imageUrl = game.imageUrl,
                                isSelected = game.id in selectedGameIds,
                                tealColor = MaterialTheme.colorScheme.primary,
                                grayscaleMatrix = grayscaleMatrix,
                                onClick = { onToggleGame(game.id) }
                            )
                        }
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun CrewStep(
    friends: List<User>,
    selectedFriendUids: Set<String>,
    onToggleFriend: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (friends.isEmpty()) {
            Text(
                "You haven't added any friends yet. Go to Friends to find some!", 
                style = MaterialTheme.typography.bodyMedium, 
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            friends.forEach { friend: User ->
                FriendSelectionItem(
                    user = friend,
                    isSelected = friend.uid in selectedFriendUids,
                    onToggle = { onToggleFriend(friend.uid) }
                )
            }
        }
    }
}

@Composable
fun FriendSelectionItem(user: User, isSelected: Boolean, onToggle: () -> Unit) {
    Surface(
        onClick = onToggle,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
        border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                AsyncImage(
                    model = user.photoUrl.ifEmpty { "https://www.gravatar.com/avatar/00000000000000000000000000000000?d=mp&f=y" },
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(user.displayName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Checkbox(checked = isSelected, onCheckedChange = { onToggle() })
        }
    }
}

@Composable
fun GameSelectionCard(name: String, imageUrl: String, isSelected: Boolean, tealColor: Color, grayscaleMatrix: ColorMatrix, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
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
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                .padding(8.dp)
        ) {
            Text(name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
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
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}
