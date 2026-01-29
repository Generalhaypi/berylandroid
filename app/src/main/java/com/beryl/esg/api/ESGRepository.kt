package com.beryl.esg.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ESGRepository {

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://TON_BACKEND_URL/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api = retrofit.create(ESGApiService::class.java)

    suspend fun fetchImpact(ville: String, periode: String): ESGApiResponse {
        return api.getImpact(ville, periode)
    }
}
