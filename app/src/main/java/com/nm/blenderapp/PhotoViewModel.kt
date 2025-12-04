package com.nm.blenderapp

import android.net.Uri
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Data class represents ALL the data the UI needs
data class PhotoBlenderUiState(
    val topImageUri: Uri? = null, // Use Uri?
    val bottomImageUri: Uri? = null, // Use Uri?
    val isReadyToBlend: Boolean = false
)

class PhotoViewModel : ViewModel() {
    // 1. MutableStateFlow: Handled internally, invisible to outside world:
    // Mutable (can be changed) version of the state
    private val _uiState = MutableStateFlow(PhotoBlenderUiState())

    // StateFlow: Exposed, read-only version of the state to be observed
    val uiState: StateFlow<PhotoBlenderUiState> = _uiState.asStateFlow()


    // State Modifier function
    fun setTopImageUri(uri: Uri?) {
        _uiState.update { currentState ->
            currentState.copy(
                topImageUri = uri,
                isReadyToBlend = uri != null && currentState.bottomImageUri != null
            )
        }
    }

    fun setBottomImageUri(uri: Uri?) {
        _uiState.update {
            currentState -> currentState.copy(
            bottomImageUri = uri,
            isReadyToBlend = uri != null && currentState.topImageUri != null
        )
        }
    }

}