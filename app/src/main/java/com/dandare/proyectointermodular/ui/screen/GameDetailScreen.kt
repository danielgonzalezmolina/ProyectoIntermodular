package com.dandare.proyectointermodular.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.dandare.proyectointermodular.data.model.CollectionItem
import com.dandare.proyectointermodular.ui.components.collection.GameCard
import com.dandare.proyectointermodular.ui.components.collection.SearchAndFilterBar
import com.dandare.proyectointermodular.ui.components.common.VaultTopAppBar
import com.dandare.proyectointermodular.ui.components.detail.*
import com.dandare.proyectointermodular.ui.navigation.Screen
import com.dandare.proyectointermodular.ui.viewmodel.GameDetailViewModel
import com.dandare.proyectointermodular.ui.viewmodel.MainViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Objects

/**
 * Pantalla de detalle de un elemento de la colección.
 *
 * Muestra la información completa del juego: imagen de portada, valoración, descripción,
 * estadísticas y galería de imágenes. También lista los subelementos asociados con
 * las mismas capacidades de filtrado y ordenación que la pantalla de colección.
 * Permite seleccionar imágenes adicionales para la galería con el selector del sistema.
 *
 * @param onNavigateBack Callback para volver a la pantalla anterior.
 * @param onNavigateToDetail Callback para navegar al detalle de un subelemento por su ID.
 * @param onNavigateToEdit Callback para navegar al formulario de edición por ID.
 * @param onNavigateToProfile Callback para navegar al perfil del usuario.
 * @param onNavigateToRegister Callback para registrar un subelemento bajo el ID indicado.
 * @param viewModel ViewModel que gestiona el estado del detalle del juego.
 * @param mainViewModel ViewModel compartido para obtener los datos del usuario.
 *
 * @author Daniel González Molina
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameDetailScreen(
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToEdit: (Int) -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToRegister: (Int) -> Unit,
    viewModel: GameDetailViewModel = hiltViewModel(),
    mainViewModel: MainViewModel = hiltViewModel()
) {
    val game by viewModel.game.collectAsState()
    val user = mainViewModel.userData
    val subItems by viewModel.subItems.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val statusFilter by viewModel.statusFilter.collectAsState()
    val sortOption by viewModel.sortOption.collectAsState()
    val availableTags by viewModel.allAvailableTags.collectAsState()
    val selectedTags by viewModel.tagFilter.collectAsState()
    
    val context = LocalContext.current

    var showImageSourceDialog by remember { mutableStateOf(false) }
    var fullScreenImageIndex by remember { mutableStateOf<Int?>(null) }
    var tempPhotoUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var showDeleteDialog by remember { mutableStateOf<Int?>(null) }
    var showActionMenu by remember { mutableStateOf<CollectionItem?>(null) }

    fun createTempPictureUri(): android.net.Uri {
        val tempFile = File.createTempFile("captured_gallery_", ".jpg", context.externalCacheDir).apply {
            createNewFile()
            deleteOnExit()
        }
        return FileProvider.getUriForFile(
            Objects.requireNonNull(context),
            "${context.packageName}.fileprovider",
            tempFile
        )
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.addGalleryImages(uris.map { it.toString() })
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempPhotoUri != null) {
            viewModel.addGalleryImages(listOf(tempPhotoUri.toString()))
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val uri = createTempPictureUri()
            tempPhotoUri = uri
            cameraLauncher.launch(uri)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            VaultTopAppBar(
                showBackButton = true,
                onBackClick = onNavigateBack,
                onProfileClick = onNavigateToProfile,
                photoUrl = user?.photoUrl
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { game?.id?.let { onNavigateToEdit(it) } },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Edit, contentDescription = "Edit Game")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            game?.let { item ->
                val allImages = remember(item) { listOf(item.imageUrl) + item.galleryImages }
                
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Hero Section
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(450.dp)
                    ) {
                        AsyncImage(
                            model = item.imageUrl,
                            contentDescription = item.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, MaterialTheme.colorScheme.background),
                                        startY = 400f
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(24.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val rating = item.rating
                                for (i in 1..5) {
                                    val starValue = i.toDouble() * 2
                                    val icon = when {
                                        rating >= starValue -> Icons.Filled.Star
                                        rating >= starValue - 1 -> Icons.AutoMirrored.Filled.StarHalf
                                        else -> Icons.Filled.StarOutline
                                    }
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                BadgeChip(
                                    text = if (item.rating > 0) "Rating ${item.rating}" else "Unrated",
                                    color = if (item.rating > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            
                            if (item.parentId != null) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.FolderOpen, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("SUB-ITEM", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            } else if (item.isCategory) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Category, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("CATEGORY", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Content Section
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 24.dp)
                            .offset(y = (-32).dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        // Quick Stats Bento
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            BentoStatCard(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Default.Groups,
                                label = "Players",
                                value = if (item.minPlayers == item.maxPlayers) "${item.minPlayers}" else "${item.minPlayers}-${item.maxPlayers}"
                            )
                            BentoStatCard(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Default.Schedule,
                                label = "Duration",
                                value = if (item.durationMinutes > 0) "${item.durationMinutes} min" else "Unknown",
                                isPlaceholder = item.durationMinutes <= 0
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            BentoStatCard(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Default.AttachMoney,
                                label = "Price",
                                value = if (item.purchasePrice > 0) String.format(Locale.getDefault(), "%.2f €", item.purchasePrice) else "Not Recorded",
                                isPlaceholder = item.purchasePrice <= 0
                            )
                            BentoStatCard(
                                modifier = Modifier.weight(1f),
                                icon = Icons.AutoMirrored.Filled.TrendingUp,
                                label = "Value",
                                value = if (item.currentValue > 0) String.format(Locale.getDefault(), "%.2f €", item.currentValue) else "Not Recorded",
                                isPlaceholder = item.currentValue <= 0
                            )
                        }

                        // Main Info Section
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
                        ) {
                            Column(modifier = Modifier.padding(24.dp)) {
                                // Description
                                Text(
                                    "About",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                val description = item.description.ifBlank { "No description provided." }
                                val isDescPlaceholder = item.description.isBlank()
                                Text(
                                    text = description,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (isDescPlaceholder) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontStyle = if (isDescPlaceholder) FontStyle.Italic else FontStyle.Normal,
                                    lineHeight = 26.sp
                                )
                                
                                if (item.defaultTags.isNotEmpty() || item.userTags.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(32.dp))
                                    
                                    Text(
                                        "Classification",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        item.defaultTags.forEach { tag ->
                                            MechanismChip(tag.displayName)
                                        }
                                        if (item.userTags.isNotEmpty()) {
                                            item.userTags.split(",").forEach { tag ->
                                                if (tag.trim().isNotEmpty()) {
                                                    MechanismChip(tag.trim())
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Gallery Section
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
                        ) {
                            Column(modifier = Modifier.padding(24.dp)) {
                                GameGallerySection(
                                    images = allImages,
                                    onAddImage = { showImageSourceDialog = true },
                                    onImageClick = { fullScreenImageIndex = it }
                                )
                            }
                        }

                        // Sub Items Section
                        if (item.isCategory) {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Sub Items",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    IconButton(
                                        onClick = { onNavigateToRegister(item.id) },
                                        colors = IconButtonDefaults.iconButtonColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Add Sub Item")
                                    }
                                }

                                SearchAndFilterBar(
                                    query = searchQuery,
                                    onQueryChange = { viewModel.onSearchQueryChange(it) },
                                    currentStatus = statusFilter,
                                    onStatusChange = { viewModel.onStatusFilterChange(it) },
                                    currentSort = sortOption,
                                    onSortChange = { viewModel.onSortOptionChange(it) },
                                    selectedTags = selectedTags,
                                    availableTags = availableTags,
                                    onTagToggle = { viewModel.toggleTagFilter(it) },
                                    onClearTags = { viewModel.clearTagFilters() }
                                )

                                if (subItems.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (searchQuery.isEmpty() && selectedTags.isEmpty()) "No sub-items added yet." else "No sub-items match filters.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                        )
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                        subItems.chunked(2).forEach { rowItems ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                                            ) {
                                                rowItems.forEach { subItem ->
                                                    Box(modifier = Modifier.weight(1f)) {
                                                        GameCard(
                                                            item = subItem,
                                                            onClick = { onNavigateToDetail(subItem.id) },
                                                            onLongClick = { showActionMenu = subItem }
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
                        }
                        
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            } ?: run {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }

    if (showActionMenu != null) {
        val item = showActionMenu!!
        AlertDialog(
            onDismissRequest = { showActionMenu = null },
            title = { Text(item.name) },
            text = { Text("What would you like to do with this item?") },
            confirmButton = {
                TextButton(onClick = { 
                    showActionMenu = null
                    onNavigateToEdit(item.id)
                }) {
                    Text("EDIT")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { 
                        showActionMenu = null
                        showDeleteDialog = item.id
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("DELETE")
                }
            }
        )
    }

    if (showDeleteDialog != null) {
        val itemId = showDeleteDialog!!
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Delete Item") },
            text = { Text("Are you sure you want to remove this item? This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = { 
                        viewModel.deleteItem(itemId)
                        showDeleteDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("DELETE")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("CANCEL")
                }
            }
        )
    }

    if (showImageSourceDialog) {
        AlertDialog(
            onDismissRequest = { showImageSourceDialog = false },
            title = { Text("Select Image Source") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ListItem(
                        headlineContent = { Text("Camera") },
                        leadingContent = { Icon(Icons.Default.CameraAlt, contentDescription = null) },
                        modifier = Modifier.clickable {
                            showImageSourceDialog = false
                            if (ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                            ) {
                                val uri = createTempPictureUri()
                                tempPhotoUri = uri
                                cameraLauncher.launch(uri)
                            } else {
                                permissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        }
                    )
                    ListItem(
                        headlineContent = { Text("Gallery") },
                        leadingContent = { Icon(Icons.Default.PhotoLibrary, contentDescription = null) },
                        modifier = Modifier.clickable {
                            showImageSourceDialog = false
                            galleryLauncher.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showImageSourceDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (fullScreenImageIndex != null && game != null) {
        val allImages = listOf(game!!.imageUrl) + game!!.galleryImages
        val pagerState = rememberPagerState(initialPage = fullScreenImageIndex!!) {
            allImages.size
        }

        Dialog(
            onDismissRequest = { fullScreenImageIndex = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    pageSpacing = 0.dp,
                    beyondViewportPageCount = 1,
                    userScrollEnabled = true
                ) { page ->
                    val imagePath = allImages.getOrNull(page) ?: ""
                    var scale by remember { mutableFloatStateOf(1f) }
                    var offset by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
                    var size by remember { mutableStateOf(IntSize.Zero) }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .onSizeChanged { size = it }
                    ) {
                        AsyncImage(
                            model = imagePath,
                            contentDescription = "Full Screen Image",
                            modifier = Modifier
                                .fillMaxSize()
                                .combinedClickable(
                                    onClick = { fullScreenImageIndex = null },
                                    onDoubleClick = {
                                        if (scale > 1f) {
                                            scale = 1f
                                            offset = androidx.compose.ui.geometry.Offset.Zero
                                        } else {
                                            scale = 3f
                                        }
                                    }
                                )
                                .pointerInput(scale) {
                                    if (scale > 1f) {
                                        detectTransformGestures { _, pan, zoom, _ ->
                                            scale = (scale * zoom).coerceIn(1f, 5f)
                                            val maxX = (size.width * (scale - 1)) / 2
                                            val maxY = (size.height * (scale - 1)) / 2
                                            val newOffset = offset + pan
                                            offset = androidx.compose.ui.geometry.Offset(
                                                x = newOffset.x.coerceIn(-maxX, maxX),
                                                y = newOffset.y.coerceIn(-maxY, maxY)
                                            )
                                        }
                                    } else {
                                        detectTransformGestures(panZoomLock = true) { _, _, zoom, _ ->
                                            scale = (scale * zoom).coerceIn(1f, 5f)
                                        }
                                    }
                                }
                                .graphicsLayer(
                                    scaleX = scale,
                                    scaleY = scale,
                                    translationX = offset.x,
                                    translationY = offset.y
                                ),
                            contentScale = ContentScale.Fit
                        )
                    }
                }

                // Close Button
                IconButton(
                    onClick = { fullScreenImageIndex = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }

                // Page Indicator
                if (allImages.size > 1) {
                    Text(
                        text = "${pagerState.currentPage + 1} / ${allImages.size}",
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 32.dp)
                            .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
