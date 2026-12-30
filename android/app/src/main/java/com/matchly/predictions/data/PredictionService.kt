package com.matchly.predictions.data

import com.matchly.predictions.data.model.PredictionResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface PredictionService {
    @GET("egezwert-ux/matchly/main/docs/predictions.json")
    suspend fun getPredictions(@Query("t") timestamp: Long): PredictionResponse
}
