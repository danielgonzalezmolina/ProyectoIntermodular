package com.dandare.proyectointermodular.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dandare.proyectointermodular.data.model.User
import com.dandare.proyectointermodular.ui.components.common.VaultTopAppBar
import com.dandare.proyectointermodular.ui.viewmodel.FriendsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendsScreen(
    onNavigateBack: () -> Unit,
    viewModel: FriendsViewModel = hiltViewModel()
) {
    Scaffold(
        topBar = {
            VaultTopAppBar(
                title = "FRIENDS",
                showBackButton = true,
                onBackClick = onNavigateBack,
                showProfile = false
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Search / Add Friend
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                TextField(
                    value = viewModel.searchQuery,
                    onValueChange = { viewModel.searchQuery = it },
                    label = { Text("Friend's Email") },
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { viewModel.sendRequest() }) {
                    Icon(Icons.Default.Add, contentDescription = "Send Request")
                }
            }
            
            viewModel.message?.let {
                Text(it, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(vertical = 4.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (viewModel.pendingRequests.isNotEmpty()) {
                Text("Pending Requests", style = MaterialTheme.typography.titleMedium)
                LazyColumn {
                    items(viewModel.pendingRequests) { user ->
                        FriendRequestItem(user, 
                            onAccept = { viewModel.acceptRequest(user.uid) },
                            onDecline = { viewModel.declineRequest(user.uid) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Text("My Friends", style = MaterialTheme.typography.titleMedium)
            if (viewModel.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                LazyColumn {
                    items(viewModel.friends) { friend ->
                        FriendItem(friend)
                    }
                }
            }
        }
    }
}

@Composable
fun FriendRequestItem(user: User, onAccept: () -> Unit, onDecline: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Person, contentDescription = null)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(user.displayName, style = MaterialTheme.typography.bodyLarge)
                Text(user.email, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onAccept) {
                Icon(Icons.Default.Check, contentDescription = "Accept", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onDecline) {
                Icon(Icons.Default.Close, contentDescription = "Decline", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun FriendItem(user: User) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Person, contentDescription = null)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(user.displayName, style = MaterialTheme.typography.bodyLarge)
                Text(user.email, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
