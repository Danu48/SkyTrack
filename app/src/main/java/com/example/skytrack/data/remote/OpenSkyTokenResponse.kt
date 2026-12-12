package com.example.skytrack.data.remote

import com.google.gson.annotations.SerializedName

data class OpenSkyTokenResponse(

    @SerializedName("access_token")
    val accessToken: String,

    @SerializedName("token_type")
    val tokenType: String,

    @SerializedName("expires_in")
    val expiresIn: Long
)