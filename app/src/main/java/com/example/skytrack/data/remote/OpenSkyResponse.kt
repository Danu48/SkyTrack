package com.example.skytrack.data.remote

import com.google.gson.JsonElement

data class OpenSkyResponse(
    val time: Long?,
    val states: List<List<JsonElement?>>?
)
