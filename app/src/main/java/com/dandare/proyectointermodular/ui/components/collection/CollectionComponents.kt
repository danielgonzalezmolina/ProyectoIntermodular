package com.dandare.proyectointermodular.ui.components.collection

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.dandare.proyectointermodular.data.model.CollectionItem
import com.dandare.proyectointermodular.ui.viewmodel.SortOption

/**
 * Encabezado decorativo de la pantalla de colección.
 *
 * Muestra el título "My Collection" y una descripción de la funcionalidad.
 *
 * @author Daniel González Molina
 */
@Composable
fun HeaderSection() {
    Column(modifier = Modifier.padding(vertical = 24.dp)) {
        Text(
            text = "My Collection",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Curate your digital tabletop library. Manage your owned physical copies and track the treasures on your radar.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Barra combinada de búsqueda y filtrado de la colección.
 *
 * Incluye un campo de texto para buscar por nombre o etiqueta, chips de filtro por
 * estado (All / Owned / Wishlist), un menú desplegable de ordenación y un modal de
 * selección de etiquetas de usuario. Los chips de etiquetas activas se muestran en
 * una fila horizontal deslizable bajo la barra.
 *
 * @param query Texto de búsqueda actual.
 * @param onQueryChange Callback invocado al cambiar el texto de búsqueda.
 * @param currentStatus Estado activo del filtro ("All", "Owned" o "Wishlist").
 * @param onStatusChange Callback invocado al cambiar el filtro de estado.
 * @param currentSort Criterio de ordenación activo.
 * @param onSortChange Callback invocado al cambiar el criterio de ordenación.
 * @param selectedTags Conjunto de etiquetas de usuario activas como filtro.
 * @param availableTags Conjunto de todas las etiquetas disponibles.
 * @param onTagToggle Callback invocado al activar o desactivar una etiqueta.
 * @param onClearTags Callback invocado para limpiar todos los filtros de etiquetas.
 *
 * @author Daniel González Molina
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchAndFilterBar(
    query: String,
    onQueryChange: (String) -> Unit,
    currentStatus: String,
    onStatusChange: (String) -> Unit,
    currentSort: SortOption,
    onSortChange: (SortOption) -> Unit,
    selectedTags: Set<String> = emptySet(),
    availableTags: Set<String> = emptySet(),
    onTagToggle: (String) -> Unit = {},
    onClearTags: () -> Unit = {}
) {
    var showSortMenu by remember { mutableStateOf(false) }
    var showTagModal by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search your vault...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search")
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                unfocusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant,
                focusedIndicatorColor = MaterialTheme.colorScheme.primary
            )
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status Chips
            val statuses = listOf("All", "Owned", "Wishlist")
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                statuses.forEach { status ->
                    FilterChip(
                        selected = currentStatus == status,
                        onClick = { onStatusChange(status) },
                        label = { Text(status) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            // Tag Filter Button
            IconButton(
                onClick = { showTagModal = true },
                modifier = Modifier.background(
                    if (selectedTags.isNotEmpty()) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    RoundedCornerShape(12.dp)
                )
            ) {
                BadgedBox(
                    badge = {
                        if (selectedTags.isNotEmpty()) {
                            Badge { Text(selectedTags.size.toString()) }
                        }
                    }
                ) {
                    Icon(
                        Icons.Default.LocalOffer, 
                        contentDescription = "Tags",
                        tint = if (selectedTags.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Sort Button
            Box {
                IconButton(
                    onClick = { showSortMenu = true },
                    modifier = Modifier.background(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        RoundedCornerShape(12.dp)
                    )
                ) {
                    Icon(
                        Icons.Default.Sort, 
                        contentDescription = "Sort",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                DropdownMenu(
                    expanded = showSortMenu,
                    onDismissRequest = { showSortMenu = false }
                ) {
                    SortOption.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { 
                                Text(when(option) {
                                    SortOption.NAME -> "Name"
                                    SortOption.RATING -> "Rating"
                                    SortOption.DATE -> "Date Added"
                                })
                            },
                            onClick = {
                                onSortChange(option)
                                showSortMenu = false
                            },
                            trailingIcon = {
                                if (currentSort == option) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            }
                        )
                    }
                }
            }
        }

        if (selectedTags.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(selectedTags.toList()) { tag ->
                    InputChip(
                        selected = true,
                        onClick = { onTagToggle(tag) },
                        label = { Text(tag) },
                        trailingIcon = { Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    )
                }
                item {
                    TextButton(onClick = onClearTags) {
                        Text("Clear All", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }

    if (showTagModal) {
        AlertDialog(
            onDismissRequest = { showTagModal = false },
            title = { Text("Filter by Tags") },
            text = {
                if (availableTags.isEmpty()) {
                    Text("No tags available to filter.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("Select tags to narrow down your results:", style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.height(16.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            availableTags.sorted().forEach { tag ->
                                FilterChip(
                                    selected = tag in selectedTags,
                                    onClick = { onTagToggle(tag) },
                                    label = { Text(tag) },
                                    leadingIcon = if (tag in selectedTags) {
                                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                    } else null
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showTagModal = false }) {
                    @Suppress("DEPRECATION")
                    Text("DONE")
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
/**
 * Tarjeta de elemento de la colección en cuadrícula.
 *
 * Muestra la imagen de portada, el nombre, la valoración y las etiquetas principales
 * del elemento. Responde a pulsación corta y pulsación larga.
 *
 * @param item Datos del elemento a mostrar.
 * @param onClick Callback invocado al pulsar la tarjeta.
 * @param onLongClick Callback invocado al mantener pulsada la tarjeta.
 *
 * @author Daniel González Molina
 */
@Composable
fun GameCard(item: CollectionItem, onClick: () -> Unit, onLongClick: () -> Unit) {
    val cardColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = BorderStroke(
            width = 1.dp, 
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column {
            Box(modifier = Modifier
                .height(200.dp)
                .fillMaxWidth()) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = item.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Modern Fade Gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.1f),
                                    Color.Black.copy(alpha = 0.8f)
                                ),
                                startY = 100f
                            )
                        )
                )
                
                // Status Badge
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .align(Alignment.TopStart),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = (if (item.status == "Owned") 
                            MaterialTheme.colorScheme.primary 
                        else 
                            MaterialTheme.colorScheme.secondary).copy(alpha = 0.8f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                    ) {
                        Text(
                            text = item.status.uppercase(),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            color = Color.White
                        )
                    }
                    
                    if (item.isCategory) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.8f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                Icons.Default.Category,
                                contentDescription = "Category",
                                modifier = Modifier.padding(6.dp).size(16.dp),
                                tint = Color.White
                            )
                        }
                    }
                }

                // Rating Overlay
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFC107),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = item.rating.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
            
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconText(icon = Icons.Default.Groups, text = "${item.minPlayers}-${item.maxPlayers}")
                    IconText(icon = Icons.Default.Schedule, text = "${item.durationMinutes}m")
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item.defaultTags.take(2).forEach { tag ->
                        TagChip(tag.displayName)
                    }
                }
            }
        }
    }
}

/**
 * Chip informativo de etiqueta con estilo de superficie.
 *
 * @param text Texto de la etiqueta a mostrar.
 *
 * @author Daniel González Molina
 */
@Composable
fun TagChip(text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

/**
 * Fila compacta que combina un icono y un texto descriptivo.
 *
 * @param icon Icono a mostrar junto al texto.
 * @param text Texto descriptivo.
 *
 * @author Daniel González Molina
 */
@Composable
fun IconText(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
