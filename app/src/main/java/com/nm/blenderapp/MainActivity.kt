package com.nm.blenderapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage // Import the Coil composable
import coil.compose.rememberAsyncImagePainter
import com.nm.blenderapp.ui.theme.PhotoBlenderTheme
import androidx.compose.ui.platform.LocalContext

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
@Composable
fun SelectImagesScreen(modifier: Modifier = Modifier) {

    val context = LocalContext.current

    // state
    var topImageUri by remember { mutableStateOf<Uri?>(null) }
    var bottomImageUri by remember { mutableStateOf<Uri?>(null)  }

    // Creates an image picker for the top image
    val topImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) {uri ->
        // this is the second argument for the function
        // rememberLauncherForActivityResult which is a function
        // this part is the body of the function that will be performed
        topImageUri = uri
    }

    val bottomImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        bottomImageUri = uri
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        // Top image
        Image(

            // if topImageUri is null, display the launcher
            painter = topImageUri?.let { rememberAsyncImagePainter(it) }
                ?: painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = "Top Image",
            contentScale = ContentScale.Fit, // keeps aspect ratio
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f) // takes half height
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Bottom image
        Image(
            painter = bottomImageUri?.let { rememberAsyncImagePainter(it) }
                ?: painterResource(id = R.drawable.ic_launcher_background),
            contentDescription = "Bottom Image",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )


        Spacer(modifier = Modifier.height(12.dp))

        // Button row (fixed height)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        ) {
            Button(
                onClick = {topImagePickerLauncher.launch("image/*")},
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 4.dp)
            ) {
                Text(text = "Top Pic")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {bottomImagePickerLauncher.launch("image/*")},
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
            ) {
                Text(text = "Bott Pic")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    if (topImageUri != null && bottomImageUri != null) {
                        val intent = Intent(context, BlendActivity::class.java).apply {
                            putExtra("topImageUri", topImageUri.toString())
                            putExtra("bottomImageUri", bottomImageUri.toString())
                        }
                        context.startActivity(intent)
                    } else {
                        Toast.makeText(context, "Please select both images", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 4.dp)
            ) {
                Text(text = "Next")
            }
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
