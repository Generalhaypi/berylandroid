package com.beryl.esg.api

import retrofit2.http.GET
import retrofit2.http.Query

interface ESGApiService {

    @GET("api/esg/impact")
    suspend fun getImpact(
        @Query("ville") ville: String,
        @Query("periode") periode: String
    ): ESGApiResponse
}
