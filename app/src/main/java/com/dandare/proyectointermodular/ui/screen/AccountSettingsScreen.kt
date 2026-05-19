package com.dandare.proyectointermodular.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.dandare.proyectointermodular.ui.components.common.VaultTopAppBar
import com.dandare.proyectointermodular.ui.viewmodel.AccountSettingsViewModel
import java.io.File
import java.util.Objects

/**
 * Pantalla de configuración de cuenta del usuario.
 *
 * Permite actualizar el nombre de pantalla, la biografía, el género, la foto de perfil
 * (desde cámara o galería) y la contraseña. Muestra mensajes de confirmación o error
 * para cada operación.
 *
 * @param onNavigateBack Callback para volver a la pantalla anterior.
 * @param viewModel ViewModel que gestiona el estado de la configuración de cuenta.
 *
 * @author Daniel González Molina
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: AccountSettingsViewModel = hiltViewModel()
) {
    val user = viewModel.userData
    
    LaunchedEffect(Unit) {
        viewModel.loadUserData()
    }
    var showNameDialog by remember { mutableStateOf(false) }
    var showBioDialog by remember { mutableStateOf(false) }
    var showGenderDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showImageSourceDialog by remember { mutableStateOf(false) }
    var tempPhotoUri by remember { mutableStateOf<android.net.Uri?>(null) }

    val context = LocalContext.current

    fun createTempPictureUri(): android.net.Uri {
        val tempFile = File.createTempFile("profile_picture_", ".jpg", context.externalCacheDir).apply {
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
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.uploadPhoto(it) }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempPhotoUri != null) {
            viewModel.uploadPhoto(tempPhotoUri!!)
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
        topBar = {
            VaultTopAppBar(
                title = "ACCOUNT SETTINGS",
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Picture Section
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { showImageSourceDialog = true }
            ) {
                AsyncImage(
                    model = user?.photoUrl?.ifEmpty { null } ?: "https://www.gravatar.com/avatar/00000000000000000000000000000000?d=mp&f=y",
                    contentDescription = "Profile Picture",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White)
                }
            }
            
            TextButton(onClick = { showImageSourceDialog = true }) {
                Text("Change Profile Picture")
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Information Section
            AccountSectionHeader("Personal Information")
            AccountInfoItem(
                label = "Display Name",
                value = user?.displayName ?: "Set name",
                onClick = { showNameDialog = true }
            )
            AccountInfoItem(
                label = "Bio",
                value = user?.bio.takeIf { it?.isNotEmpty() == true } ?: "Add a bio about yourself",
                onClick = { showBioDialog = true }
            )
            AccountInfoItem(
                label = "Gender",
                value = user?.gender.takeIf { it?.isNotEmpty() == true } ?: "Not specified",
                onClick = { showGenderDialog = true }
            )
            AccountInfoItem(
                label = "Email",
                value = user?.email ?: "",
                onClick = { },
                enabled = false
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Security Section
            AccountSectionHeader("Security")
            AccountInfoItem(
                label = "Password",
                value = "••••••••",
                onClick = { showPasswordDialog = true }
            )

            if (viewModel.isLoading) {
                CircularProgressIndicator(modifier = Modifier.padding(16.dp))
            }

            viewModel.message?.let {
                Spacer(modifier = Modifier.height(16.dp))
                Text(it, color = MaterialTheme.colorScheme.primary)
            }
        }
    }

    // Dialogs
    if (showNameDialog) {
        var name by remember { mutableStateOf(user?.displayName ?: "") }
        EditDialog(
            title = "Update Name",
            value = name,
            onValueChange = { name = it },
            onDismiss = { showNameDialog = false },
            onConfirm = {
                viewModel.updateName(name)
                showNameDialog = false
            }
        )
    }

    if (showBioDialog) {
        var bio by remember { mutableStateOf(user?.bio ?: "") }
        EditDialog(
            title = "Update Bio",
            value = bio,
            onValueChange = { bio = it },
            onDismiss = { showBioDialog = false },
            onConfirm = {
                viewModel.updateBio(bio)
                showBioDialog = false
            }
        )
    }

    if (showGenderDialog) {
        var gender by remember { mutableStateOf(user?.gender ?: "") }
        EditDialog(
            title = "Update Gender",
            value = gender,
            onValueChange = { gender = it },
            onDismiss = { showGenderDialog = false },
            onConfirm = {
                viewModel.updateGender(gender)
                showGenderDialog = false
            }
        )
    }

    if (showPasswordDialog) {
        var pass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPasswordDialog = false },
            title = { Text("Update Password") },
            text = {
                TextField(
                    value = pass,
                    onValueChange = { pass = it },
                    label = { Text("New Password") },
                    visualTransformation = PasswordVisualTransformation()
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updatePassword(pass)
                    showPasswordDialog = false
                }) { Text("Update") }
            },
            dismissButton = {
                TextButton(onClick = { showPasswordDialog = false }) { Text("Cancel") }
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
                            galleryLauncher.launch("image/*")
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showImageSourceDialog = false }) {
                    @Suppress("DEPRECATION")
                    Text("CANCEL")
                }
            }
        )
    }
}

@Composable
fun AccountSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 8.dp).fillMaxWidth()
    )
}

@Composable
fun AccountInfoItem(label: String, value: String, onClick: () -> Unit, enabled: Boolean = true) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text(value, style = MaterialTheme.typography.bodyLarge)
            }
            if (enabled) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun EditDialog(title: String, value: String, onValueChange: (String) -> Unit, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            TextField(value = value, onValueChange = onValueChange, singleLine = true)
        },
        confirmButton = {
            Button(onClick = onConfirm) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
