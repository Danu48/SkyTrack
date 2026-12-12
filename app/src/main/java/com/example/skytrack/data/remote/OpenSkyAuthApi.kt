package com.example.skytrack.data.remote

import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface OpenSkyAuthApi {

    @FormUrlEncoded
    @POST("protocol/openid-connect/token")
    suspend fun getToken(
        @Field("grant_type")
        grantType: String = "client_credentials",

        @Field("client_id")
        clientId: String,

        @Field("client_secret")
        clientSecret: String
    ): OpenSkyTokenResponse
}