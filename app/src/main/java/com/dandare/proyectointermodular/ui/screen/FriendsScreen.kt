package com.dandare.proyectointermodular.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.dandare.proyectointermodular.data.model.User
import com.dandare.proyectointermodular.ui.components.common.VaultTopAppBar
import com.dandare.proyectointermodular.ui.viewmodel.FriendsViewModel
import com.dandare.proyectointermodular.ui.viewmodel.MainViewModel

/**
 * Pantalla de gestión de amigos.
 *
 * Muestra la lista de amigos actuales, las solicitudes de amistad pendientes y un
 * buscador de usuarios. La búsqueda se activa automáticamente a partir de 3 caracteres.
 * Permite enviar, aceptar y rechazar solicitudes de amistad.
 *
 * @param onNavigateBack Callback para volver a la pantalla anterior.
 * @param viewModel ViewModel que gestiona el estado de amigos y solicitudes.
 * @param mainViewModel ViewModel compartido para obtener los datos del usuario actual.
 *
 * @author Daniel González Molina
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendsScreen(
    onNavigateBack: () -> Unit,
    viewModel: FriendsViewModel = hiltViewModel(),
    mainViewModel: MainViewModel = hiltViewModel()
) {
    val user = mainViewModel.userData

    LaunchedEffect(Unit) {
        mainViewModel.loadUserData()
    }

    Scaffold(
        topBar = {
            VaultTopAppBar(
                title = "FRIENDS",
                showBackButton = true,
                onBackClick = onNavigateBack,
                showProfile = false,
                photoUrl = user?.photoUrl
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Search / Add Friend
            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                label = { Text("Search by name or email") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (viewModel.isSearching) CircularProgressIndicator(modifier = Modifier.size(24.dp))
                },
                shape = RoundedCornerShape(12.dp)
            )
            
            viewModel.message?.let {
                Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Search Results Section
                if (viewModel.searchResults.isNotEmpty()) {
                    item {
                        Text("Search Results", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    items(viewModel.searchResults) { user ->
                        SearchResultItem(user, onAdd = { viewModel.sendRequest(user.uid) })
                    }
                    item { HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp)) }
                }

                // Pending Requests Section
                if (viewModel.pendingRequests.isNotEmpty()) {
                    item {
                        Text("Pending Requests", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                    }
                    items(viewModel.pendingRequests) { user ->
                        FriendRequestItem(user, 
                            onAccept = { viewModel.acceptRequest(user.uid) },
                            onDecline = { viewModel.declineRequest(user.uid) }
                        )
                    }
                    item { HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp)) }
                }

                // Current Friends Section
                item {
                    Text("My Friends", style = MaterialTheme.typography.titleMedium)
                }
                
                if (viewModel.isLoading && viewModel.friends.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                } else if (viewModel.friends.isEmpty()) {
                    item {
                        Text("No friends yet. Start searching to add some!", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    items(viewModel.friends) { friend ->
                        FriendItem(friend)
                    }
                }
            }
        }
    }
}

@Composable
fun SearchResultItem(user: User, onAdd: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UserAvatar(user.photoUrl)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(user.displayName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(onClick = onAdd, shape = RoundedCornerShape(8.dp)) {
                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("ADD")
            }
        }
    }
}

@Composable
fun FriendRequestItem(user: User, onAccept: () -> Unit, onDecline: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UserAvatar(user.photoUrl)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(user.displayName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text("Sent you a request", style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onAccept, colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.primary)) {
                Icon(Icons.Default.Check, contentDescription = "Accept")
            }
            IconButton(onClick = onDecline, colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                Icon(Icons.Default.Close, contentDescription = "Decline")
            }
        }
    }
}

@Composable
fun FriendItem(user: User) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UserAvatar(user.photoUrl)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(user.displayName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun UserAvatar(photoUrl: String) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        AsyncImage(
            model = photoUrl.ifEmpty { "https://www.gravatar.com/avatar/00000000000000000000000000000000?d=mp&f=y" },
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}
