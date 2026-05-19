package com.dandare.proyectointermodular.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dandare.proyectointermodular.data.model.CollectionItem
import com.dandare.proyectointermodular.ui.components.collection.*
import com.dandare.proyectointermodular.ui.components.common.VaultNavigationBar
import com.dandare.proyectointermodular.ui.components.common.VaultTopAppBar
import com.dandare.proyectointermodular.ui.viewmodel.CollectionViewModel

/**
 * Pantalla de la colección de juegos del usuario.
 *
 * Muestra la lista de elementos de nivel superior de la colección con soporte para
 * búsqueda de texto, filtrado por estado y etiquetas, y ordenación. Puede mostrarse
 * con o sin Scaffold según si está embebida en el paginador principal.
 *
 * @param onNavigateToRegister Callback para navegar al formulario de registro de nuevo elemento.
 * @param onNavigateToDetail Callback para navegar al detalle de un elemento por su ID.
 * @param onNavigateToEdit Callback para navegar al formulario de edición de un elemento.
 * @param onNavigateToProfile Callback para navegar al perfil del usuario.
 * @param onNavigate Callback genérico de navegación por ruta.
 * @param showScaffold Si `true`, envuelve la pantalla en un Scaffold con barra superior/inferior.
 * @param photoUrl URL de la foto de perfil usada en la barra superior.
 * @param viewModel ViewModel que gestiona el estado de la colección.
 *
 * @author Daniel González Molina
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionScreen(
    onNavigateToRegister: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToEdit: (Int) -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigate: (String) -> Unit,
    showScaffold: Boolean = true,
    photoUrl: String? = null,
    viewModel: CollectionViewModel = hiltViewModel()
) {
    if (showScaffold) {
        Scaffold(
            topBar = {
                VaultTopAppBar(
                    onProfileClick = onNavigateToProfile,
                    photoUrl = photoUrl
                )
            },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
                VaultNavigationBar(
                    currentRoute = "collection",
                    onNavigate = onNavigate
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = onNavigateToRegister,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.AddCircle, contentDescription = "Add Game", modifier = Modifier.size(32.dp))
                }
            }
        ) { innerPadding ->
            CollectionContent(
                modifier = Modifier.padding(innerPadding),
                onNavigateToRegister = onNavigateToRegister,
                onNavigateToDetail = onNavigateToDetail,
                onNavigateToEdit = onNavigateToEdit,
                viewModel = viewModel
            )
        }
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            CollectionContent(
                onNavigateToRegister = onNavigateToRegister,
                onNavigateToDetail = onNavigateToDetail,
                onNavigateToEdit = onNavigateToEdit,
                viewModel = viewModel
            )
            
            FloatingActionButton(
                onClick = onNavigateToRegister,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = CircleShape
            ) {
                Icon(Icons.Default.AddCircle, contentDescription = "Add Game", modifier = Modifier.size(32.dp))
            }
        }
    }
}

@Composable
fun CollectionContent(
    modifier: Modifier = Modifier,
    onNavigateToRegister: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToEdit: (Int) -> Unit,
    viewModel: CollectionViewModel
) {
    val items by viewModel.collectionItems.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val statusFilter by viewModel.statusFilter.collectAsState()
    val sortOption by viewModel.sortOption.collectAsState()
    val selectedTags by viewModel.tagFilter.collectAsState()
    val availableTags by viewModel.allAvailableTags.collectAsState()

    var showDeleteDialog by remember { mutableStateOf<Int?>(null) }
    var showActionMenu by remember { mutableStateOf<CollectionItem?>(null) }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            HeaderSection()
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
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
        }

        items(items) { item ->
            GameCard(
                item = item,
                onClick = { onNavigateToDetail(item.id) },
                onLongClick = { showActionMenu = item }
            )
        }

        if (items.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 64.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.SearchOff, 
                            contentDescription = null, 
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (searchQuery.isEmpty() && selectedTags.isEmpty()) "Your vault is empty" else "No games found matching your filters",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (searchQuery.isEmpty() && statusFilter == "All" && selectedTags.isEmpty()) {
                            Spacer(modifier = Modifier.height(24.dp))
                            Button(onClick = onNavigateToRegister) {
                                @Suppress("DEPRECATION")
                                Text("ADD YOUR FIRST GAME")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showActionMenu != null) {
        val item = showActionMenu!!
        AlertDialog(
            onDismissRequest = { showActionMenu = null },
            title = { Text(item.name) },
            text = { Text("What would you like to do with this game?") },
            confirmButton = {
                TextButton(onClick = { 
                    showActionMenu = null
                    onNavigateToEdit(item.id)
                }) {
                    @Suppress("DEPRECATION")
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
                    @Suppress("DEPRECATION")
                    Text("DELETE")
                }
            }
        )
    }

    if (showDeleteDialog != null) {
        val itemId = showDeleteDialog!!
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Delete Game") },
            text = { Text("Are you sure you want to remove this game from your vault? This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = { 
                        viewModel.deleteItem(itemId)
                        showDeleteDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    @Suppress("DEPRECATION")
                    Text("DELETE")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    @Suppress("DEPRECATION")
                    Text("CANCEL")
                }
            }
        )
    }
}
