package com.example.lab1ex2

import retrofit2.Call
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface SentimentApi {
    @FormUrlEncoded
    @POST("predict")
    fun analyzeSentiment(
        @Field("text") message: String
    ): Call<SentimentResponse>
}

data class SentimentResponse(
    val sentiment: String,
    val confidence: Double
)