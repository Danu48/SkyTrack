
package com.example.skytrack.data.remote

import android.os.SystemClock
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class OpenSkyTokenManager(
    private val authApi: OpenSkyAuthApi,
    private val clientId: String,
    private val clientSecret: String
) {

    private val mutex = Mutex()

    private var cachedToken: String? = null
    private var expirationTime: Long = 0L


    suspend fun getAccessToken(): String = mutex.withLock {
        android.util.Log.d(
            "SKYTRACK_AUTH",
            "Client ID present: ${clientId.isNotBlank()}, " +
                    "Secret present: ${clientSecret.isNotBlank()}"
        )

        val currentTime = SystemClock.elapsedRealtime()

        // Reuse the token if it has more than 60 seconds remaining.
        if (
            cachedToken != null &&
            currentTime < expirationTime - 60_000L
        ) {
            return@withLock cachedToken!!
        }

        // Request a new OAuth2 token.
        val response = authApi.getToken(
            clientId = clientId,
            clientSecret = clientSecret
        )

        cachedToken = response.accessToken

        expirationTime = currentTime +
                (response.expiresIn * 1000L)

        response.accessToken
    }

    suspend fun invalidateToken() = mutex.withLock {
        cachedToken = null
        expirationTime = 0L
    }
}
