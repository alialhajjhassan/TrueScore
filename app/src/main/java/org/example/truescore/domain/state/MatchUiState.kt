package org.example.truescore.domain.state


/**
 * Represents the UI state for match-related data loading operations.
 *
 * Used to express the different stages of data fetching: loading, success, and error.
 *
 * @param T The type of data expected in the success state.
 */
sealed class MatchUiState<out T> {


    /**
     * Represents a loading state, typically shown while data is being fetched.
     */
    object Loading : MatchUiState<Nothing>()

    /**
     * Represents a successful state with loaded data.
     *
     * @param data The successfully loaded data of type [T].
     */
    data class Success<T>(val data: T) : MatchUiState<T>()

    /**
     * Represents an error state with an associated message.
     *
     * @param message The error message to be displayed or logged.
     */
    data class Error(val message: String) : MatchUiState<Nothing>()
}