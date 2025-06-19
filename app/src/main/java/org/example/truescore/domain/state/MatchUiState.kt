package org.example.truescore.domain.state

sealed class MatchUiState<out T>  {

    object Loading : MatchUiState<Nothing>()
    data class Success<T>(val data: T) : MatchUiState<T>()
    data class Error(val message: String) : MatchUiState<Nothing>()
}