package com.beryl.esg.api

data class ESGApiResponse(
    val kmVerts: Double,
    val co2EviteKg: Double,
    val trajets: Int,
    val ville: String,
    val periode: String,
    val profil: String
)
