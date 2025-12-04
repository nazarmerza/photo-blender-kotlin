package com.nm.blenderapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nm.blenderapp.ui.theme.PhotoBlenderTheme

class BlendActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Temporarily hardcoded for test
        // You can replace with intent.getStringExtra() later
        val topImageResId = R.drawable.happy_couple
        val bottomImageResId = R.drawable.couplesunset

        enableEdgeToEdge()
        setContent {
            PhotoBlenderTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    BlendImagesScreen(
                        topImageResId = topImageResId,
                        bottomImageResId = bottomImageResId,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun BlendImagesScreen(
    topImageResId: Int,
    bottomImageResId: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Top Image (Zoomable)
        ZoomPanImage(
            imageResId = topImageResId,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 2. Bottom Image (Zoomable)
        ZoomPanImage(
            imageResId = bottomImageResId,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Blend Button (placeholder for now)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = {
                    // TODO: Add blend logic or navigate to next step
                },
                modifier = Modifier.fillMaxWidth(0.6f)
            ) {
                Text("Blend Photos")
            }
        }
    }
}

@Composable
fun ZoomPanImage(
    imageResId: Int,
    modifier: Modifier = Modifier
) {
    // States to track zoom scale and pan offset
    var scale by remember { mutableStateOf(1f) }
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    // Transformable gesture handler (for pinch zoom and pan)
    val transformableState = rememberTransformableState { zoomChange, offsetChange, _ ->
        scale = (scale * zoomChange).coerceIn(1f, 5f)
        offsetX += offsetChange.x
        offsetY += offsetChange.y
    }

    Image(
        painter = painterResource(id = imageResId),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale,
                translationX = offsetX,
                translationY = offsetY
            )
            .transformable(state = transformableState)
    )
}

@Preview(showBackground = true)
@Composable
fun BlendImagesScreenPreview() {
    PhotoBlenderTheme {
        BlendImagesScreen(
            topImageResId = R.drawable.happy_couple,
            bottomImageResId = R.drawable.couplesunset
        )
    }
}
