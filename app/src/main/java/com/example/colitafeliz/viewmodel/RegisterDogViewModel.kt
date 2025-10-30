package com.example.colitafeliz.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.colitafeliz.App
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class RegisterDogUiState(
    val name: String = "",
    val breed: String = "",
    val ageYears: String = "",
    val owner: String = "",
    val avatarUri: Uri? = null, // URI for the dog's photo
    val isLoading: Boolean = false,
    val error: String? = null,
    val done: Boolean = false
)

class RegisterDogViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as App).dogRepo
    private val _ui = MutableStateFlow(RegisterDogUiState())
    val ui: StateFlow<RegisterDogUiState> = _ui

    fun onChange(
        name: String? = null,
        breed: String? = null,
        ageYears: String? = null,
        owner: String? = null,
        avatarUri: Uri? = null
    ) {
        _ui.value = _ui.value.copy(
            name = name ?: _ui.value.name,
            breed = breed ?: _ui.value.breed,
            ageYears = ageYears ?: _ui.value.ageYears,
            owner = owner ?: _ui.value.owner,
            avatarUri = avatarUri ?: _ui.value.avatarUri,
            error = null
        )
    }

    fun submit() = viewModelScope.launch {
        val state = _ui.value
        val age = state.ageYears.toIntOrNull()
        if (state.name.isBlank() || state.breed.isBlank() || age == null || age < 0 || state.owner.isBlank() || state.avatarUri == null) {
            _ui.value = state.copy(error = "Completa todos los campos y toma una foto.")
            return@launch
        }
        _ui.value = state.copy(isLoading = true, error = null)
        repo.addDog(state.name, state.breed, age, state.owner, state.avatarUri.toString())
        _ui.value = _ui.value.copy(
            isLoading = false,
            done = true,
            name = "",
            breed = "",
            ageYears = "",
            owner = "",
            avatarUri = null // Reset photo
        )
    }

    fun acknowledgeDone() {
        _ui.value = _ui.value.copy(done = false)
    }
}
