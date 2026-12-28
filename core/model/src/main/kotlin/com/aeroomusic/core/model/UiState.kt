package com.aeroomusic.core.model

/**
 * The four non-content screen states are first-class so every screen renders
 * them consistently: loading, empty, error, offline.
 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data object Empty : UiState<Nothing>
    data object Offline : UiState<Nothing>
    data class Error(val message: String, val retryable: Boolean = true) : UiState<Nothing>
    data class Content<T>(val data: T) : UiState<T>
}
