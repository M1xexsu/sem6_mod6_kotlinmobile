package github.m1xexsu.sem6_mod6_kotlinmobile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.model.NobelPrize
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.model.User
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.repository.AuthRepository
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase.FilterNobelPrizeUseCase
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase.AddFavouriteUseCase
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase.RemoveFavouriteUseCase
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase.GetProfileUseCase
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.usecase.ShowFavoriteUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}


class LaureateViewModel(
    val filterUseCase: FilterNobelPrizeUseCase,
    private val authRepository: AuthRepository,
    private val addFavouriteUseCase: AddFavouriteUseCase,
    private val removeFavouriteUseCase: RemoveFavouriteUseCase,
    private val getProfileUseCase: GetProfileUseCase,
    private val showFavoriteUseCase: ShowFavoriteUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<UiState<List<NobelPrize>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<NobelPrize>>> = _uiState

    private val _yearText = MutableStateFlow("")
    val yearText: StateFlow<String> = _yearText

    private val _selectedCategory = MutableStateFlow("")
    val selectedCategory: StateFlow<String> = _selectedCategory

    // User profile state
    private val _userProfile = MutableStateFlow<User?>(null)
    val userProfile: StateFlow<User?> = _userProfile

    // Stub for future persistence (DataStore/DB/API)
    private val _favourites = MutableStateFlow<List<NobelPrize>>(emptyList())
    val favourites: StateFlow<List<NobelPrize>> = _favourites

    val laureates: StateFlow<List<NobelPrize>> = uiState
        .map { state ->
            when (state) {
                is UiState.Success -> state.data
                else -> emptyList()
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        fetchLaureates()
    }

    fun onYearTextChanged(value: String) {
        _yearText.value = value.filter { it.isDigit() }
    }

    fun onCategoryChanged(value: String) {
        _selectedCategory.value = value
    }

    private fun fetchLaureates() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                val laureats = filterUseCase(null, null)
                _uiState.value = UiState.Success(laureats)
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Unknown Error")
            }
        }
    }

    fun retry() {
        fetchLaureates()
    }

    fun applyFilter() {
        val year = _yearText.value.toIntOrNull()
        val category = _selectedCategory.value.ifBlank { null }
        viewModelScope.launch {
            applyFilter(year, category)
        }
    }

    suspend fun applyFilter(nobelPrizeYear: Int?, nobelPrizeCategory: String?) {
        _uiState.value = UiState.Loading
        try {
            val list = filterUseCase(nobelPrizeYear, nobelPrizeCategory)
            _uiState.value = UiState.Success(list)
        } catch (e: Exception) {
            _uiState.value = UiState.Error(e.message ?: "Unknown Error")
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }

    fun loadProfile() {
        viewModelScope.launch {
            try {
                val profile = getProfileUseCase()
                _userProfile.value = profile
            } catch (_: Exception) {
                // Log error
            }
        }
    }

    fun refreshFavorites() {
        viewModelScope.launch {
            try {
                val favorites = showFavoriteUseCase()
                _favourites.value = favorites
            } catch (_: Exception) {
                // Log error
            }
        }
    }

    fun add_favourite(prize: NobelPrize) {
        viewModelScope.launch {
            try {
                val updatedUser = addFavouriteUseCase(prize)
                _userProfile.value = updatedUser
                refreshFavorites()
            } catch (_: Exception) {
                // Log error
            }
        }
    }

    fun delete_favourite(prize: NobelPrize) {
        viewModelScope.launch {
            try {
                val updatedUser = removeFavouriteUseCase(prize.id)
                _userProfile.value = updatedUser
                refreshFavorites()
            } catch (_: Exception) {
                // Log error
            }
        }
    }
}

