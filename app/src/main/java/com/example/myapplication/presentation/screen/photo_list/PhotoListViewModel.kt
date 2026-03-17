package com.example.myapplication.presentation.screen.photo_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.entity.Photo
import com.example.myapplication.domain.usecase.GetPhotosUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PhotoListViewModel(
    private val getPhotosUseCase: GetPhotosUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<PhotosUiState>(PhotosUiState.Loading)
    val uiState: StateFlow<PhotosUiState> = _uiState.asStateFlow()

    init {
        loadPhotos()
    }

    fun loadPhotos() {
        viewModelScope.launch {
            _uiState.value = PhotosUiState.Loading
            getPhotosUseCase().fold(
                onSuccess = { photos ->
                    _uiState.value = PhotosUiState.Success(photos)
                },
                onFailure = { e ->
                    _uiState.value = PhotosUiState.Error(e.message ?: "Ошибка загрузки")
                }
            )
        }
    }
}

sealed class PhotosUiState {
    data object Loading : PhotosUiState()
    data class Success(val photos: List<Photo>) : PhotosUiState()
    data class Error(val message: String) : PhotosUiState()
}

class PhotoListViewModelFactory(
    private val getPhotosUseCase: GetPhotosUseCase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PhotoListViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PhotoListViewModel(getPhotosUseCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}