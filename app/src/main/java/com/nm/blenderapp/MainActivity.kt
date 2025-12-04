package com.nm.blenderapp

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage // Import the Coil composable
import com.nm.blenderapp.ui.theme.PhotoBlenderTheme

private const val TAG = "SelectImagesScreen" // Log.i is still recommended over println!

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PhotoBlenderTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SelectImagesScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

// --- UPDATED IMAGE PLACEHOLDER COMPOSABLE ---
@Composable
fun ImagePlaceholder(
    label: String,
    imageUri: Uri?, // NEW: Pass the Uri here
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(150.dp)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        )
    ) {
        if (imageUri == null) {
            // DISPLAY PLACEHOLDER
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AddAPhoto,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Tap to select $label",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            // DISPLAY SELECTED IMAGE USING COIL
            AsyncImage(
                model = imageUri, // Coil loads the image from this Uri
                contentDescription = "Selected $label",
                contentScale = ContentScale.Crop, // Crop to fill the space professionally
                modifier = Modifier.fillMaxSize()
            )
            // Optional: Add a subtle overlay for better UX indicating it's still clickable
            Box(modifier = Modifier.fillMaxSize().clickable(onClick = onClick))
        }
    }
}
// ---------------------------------------------------------------------

@Composable
fun SelectImagesScreen(
    modifier: Modifier = Modifier,
    viewModel: PhotoViewModel = viewModel()
) {
    // 1. OBSERVE STATE: UI re-renders whenever the state changes
    val uiState by viewModel.uiState.collectAsState()

    // 2. DEFINE LAUNCHERS: Call ViewModel functions on result
    val topImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            viewModel.setTopImageUri(uri) // Pass URI directly to ViewModel
        }
    )

    val bottomImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            viewModel.setBottomImageUri(uri) // Pass URI directly to ViewModel
        }
    )

    // Using Scaffold here is unnecessary if we use the one in MainActivity,
    // but kept for quick preview testing or if we later add a TopAppBar here.
    Scaffold() { innerPadding ->
        Column(
            modifier = modifier
                .padding(innerPadding) // Apply padding from the outer Scaffold
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // 3. PASS STATE: Pass current Uri and Action down
            ImagePlaceholder(
                label = "Top Image",
                imageUri = uiState.topImageUri, // Pass the current state URI
                modifier = Modifier.weight(1f),
                onClick = { topImageLauncher.launch("image/*") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            ImagePlaceholder(
                label = "Bottom Image",
                imageUri = uiState.bottomImageUri, // Pass the current state URI
                modifier = Modifier.weight(1f),
                onClick = { bottomImagePickerLauncher.launch("image/*") }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // --- BUTTON ROW (Actions disabled as requested) ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = {}, modifier = Modifier.weight(1f)) {
                    Text(text = "Top Pic")
                }
                TextButton(onClick = {}, modifier = Modifier.weight(1f)) {
                    Text(text = "Bott Pic")
                }
                Button(onClick = {}, modifier = Modifier.weight(1f), enabled = uiState.isReadyToBlend) {
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(text = "Next")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SelectImagesScreenPreview() {
    PhotoBlenderTheme {
        // You'd typically need to mock the ViewModel for the preview if it had complex dependencies
        SelectImagesScreen()
    }
}
