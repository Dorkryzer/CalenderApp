package com.example.calenderapp.api

import retrofit2.http.GET

interface HebcalApi {
    @GET("hebcal")
    suspend fun fetchDays() : ItemResponse
}