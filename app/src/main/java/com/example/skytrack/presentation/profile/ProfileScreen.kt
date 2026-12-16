
package com.example.skytrack.presentation.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage
import com.example.skytrack.R

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onLogout: () -> Unit = {},
    onDeleteAccount: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var name by remember { mutableStateOf("") }
    var isEditing by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.user) {
        uiState.user?.let {
            name = it.name
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "My Profile",
            style = MaterialTheme.typography.headlineMedium
        )

        if (uiState.isLoading) {

            CircularProgressIndicator()

        } else if (uiState.user == null) {

            Text("Profile not found.")

        } else {

            val user = uiState.user!!

            if (isEditing) {

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your name") },
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        viewModel.updateProfile(
                            user.copy(name = name.trim())
                        )
                        isEditing = false
                    },
                    enabled = name.isNotBlank()
                ) {
                    Text("Save Profile")
                }

                OutlinedButton(
                    onClick = {
                        name = user.name
                        isEditing = false
                    }
                ) {
                    Text("Cancel")
                }

            } else {

                ProfilePhotoPicker(
                    photoUri = user.photoUri,
                    onPhotoSelected = { uri ->
                        viewModel.updateProfile(
                            user.copy(photoUri = uri)
                        )
                    }
                )

                Text(
                    text = user.name,
                    style = MaterialTheme.typography.headlineSmall
                )

                Text("Email: ${user.email}")
                Text("Role: ${user.role}")

                Button(
                    onClick = { isEditing = true }
                ) {
                    Text("Edit Profile")
                }

                OutlinedButton(
                    onClick = onDeleteAccount
                ) {
                    Text("Delete Profile")
                }

                OutlinedButton(
                    onClick = onLogout
                ) {
                    Text("Logout")
                }
            }
        }

        uiState.error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun ProfilePhotoPicker(
    photoUri: String?,
    onPhotoSelected: (String) -> Unit
) {

    val context = LocalContext.current

    val photoPickerLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->

            uri?.let {

                try {
                    context.contentResolver.takePersistableUriPermission(
                        it,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (e: SecurityException) {
                    // Provider may not support persistent permissions.
                }

                onPhotoSelected(it.toString())
            }
        }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        AsyncImage(
            model = photoUri,
            contentDescription = "Profile photo",
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop,
            placeholder = painterResource(R.drawable.default_profile),
            error = painterResource(R.drawable.default_profile)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                photoPickerLauncher.launch(
                    androidx.activity.result.PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageOnly
                    )
                )
            }
        ) {
            Text("Change profile photo")
        }
    }
}
