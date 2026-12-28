package com.aeroomusic.core.model

/**
 * Provider-neutral failure surface. UI code maps [userMessage] into error panels
 * and never sees OkHttp/InnerTube/Spotify SDK exceptions directly.
 */
sealed class ProviderError(val userMessage: String) {
    data object NotInstalled : ProviderError("Spotify is not installed on this phone.")
    data object NotPremium : ProviderError("Spotify Premium is required to play from the Spotify app.")
    data object NotAuthenticated : ProviderError("Sign in with Spotify to continue.")
    data object AuthExpired : ProviderError("Your Spotify session expired. Sign in again.")
    data object Forbidden : ProviderError("This Spotify app is not allowed to read that content (403).")
    data class RateLimited(val retryAfterSeconds: Long? = null) : ProviderError(
        if (retryAfterSeconds != null && retryAfterSeconds > 0) {
            "Rate limited. Try again in ${retryAfterSeconds}s."
        } else {
            "Rate limited by the service. Try again shortly."
        },
    )
    data object Network : ProviderError("No connection to the music service.")
    data object Timeout : ProviderError("The music service did not answer in time.")
    data object Unavailable : ProviderError("The music service is unavailable right now.")
    data object Parse : ProviderError("The music service returned something unexpected.")
    data object StreamUnavailable : ProviderError("This track has no playable audio stream right now.")
    data class Unknown(val detail: String? = null) : ProviderError(
        detail?.takeIf { it.isNotBlank() }?.let { "Something went wrong: $it" } ?: "Something went wrong.",
    )
}

class ProviderException(
    val error: ProviderError,
    cause: Throwable? = null,
) : Exception(error.userMessage, cause)
