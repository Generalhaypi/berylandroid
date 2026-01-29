package com.beryl.esg

enum class ImpactClass { FAIBLE, MOYEN, ELEVE }

data class ESGInput(
    val kmVerts: Double,
    val co2EviteKg: Double,
    val trajets: Int,
    val ville: String,
    val periode: String,
    val profil: String
)

data class ESGOutput(
    val scoreEsg: Double,
    val classeImpact: ImpactClass,
    val messageAoq: String,
    val priorite: Int
)
