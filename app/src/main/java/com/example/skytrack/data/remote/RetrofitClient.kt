
package com.example.skytrack.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val AIRLABS_BASE_URL =
        "https://airlabs.co/api/v9/"

    //private const val AVIATIONSTACK_BASE_URL =
    //    "https://api.aviationstack.com/v1/"

    private const val OPENSKY_BASE_URL =
        "https://opensky-network.org/api/"

    private const val OPENSKY_AUTH_BASE_URL =
        "https://auth.opensky-network.org/auth/realms/opensky-network/"

    private fun createRetrofit(baseUrl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val airLabsRetrofit =
        createRetrofit(AIRLABS_BASE_URL)

    //private val aviationstackRetrofit =
    //    createRetrofit(AVIATIONSTACK_BASE_URL)

    private val openSkyRetrofit =
        createRetrofit(OPENSKY_BASE_URL)

    private val openSkyAuthRetrofit =
        createRetrofit(OPENSKY_AUTH_BASE_URL)

    //val aviationstackApi: AviationstackApi by lazy {
    //    aviationstackRetrofit.create(AviationstackApi::class.java)
    //}

    val airLabsApi: AirLabsApi by lazy {
        airLabsRetrofit.create(AirLabsApi::class.java)
    }
    val openSkyApi: OpenSkyApi by lazy {
        openSkyRetrofit.create(OpenSkyApi::class.java)
    }

    val openSkyAuthApi: OpenSkyAuthApi by lazy {
        openSkyAuthRetrofit.create(OpenSkyAuthApi::class.java)
    }

    val openSkyTokenManager: OpenSkyTokenManager by lazy {
        OpenSkyTokenManager(
            authApi = openSkyAuthApi,
            clientId = com.example.skytrack.BuildConfig.OPENSKY_CLIENT_ID,
            clientSecret = com.example.skytrack.BuildConfig.OPENSKY_CLIENT_SECRET
        )
    }
}
