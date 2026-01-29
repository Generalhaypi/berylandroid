package com.beryl.esg

class AOQESGEngine {

    private val maxCO2 = 50.0
    private val maxKm = 100.0
    private val maxTrajets = 20.0

    private val wCO2 = 0.5
    private val wKm = 0.3
    private val wTrajets = 0.2

    fun computeScore(data: ESGInput): Double {
        val nCo2 = (data.co2EviteKg / maxCO2).coerceAtMost(1.0)
        val nKm = (data.kmVerts / maxKm).coerceAtMost(1.0)
        val nTrajets = (data.trajets / maxTrajets).coerceAtMost(1.0)

        val score = (nCo2 * wCO2 + nKm * wKm + nTrajets * wTrajets) * 100
        return String.format("%.2f", score).toDouble()
    }

    fun classify(score: Double): ImpactClass =
        when {
            score < 40 -> ImpactClass.FAIBLE
            score < 70 -> ImpactClass.MOYEN
            else -> ImpactClass.ELEVE
        }

    fun priorityLevel(impact: ImpactClass): Int =
        when (impact) {
            ImpactClass.FAIBLE -> 1
            ImpactClass.MOYEN -> 2
            ImpactClass.ELEVE -> 3
        }

    fun generateMessage(data: ESGInput, impact: ImpactClass): String {
        val base =
            "Dans la ville de ${data.ville}, votre activité a permis d’éviter ${data.co2EviteKg} kg de CO₂ sur la période ${data.periode}."

        return when (impact) {
            ImpactClass.ELEVE ->
                "$base Cet impact est significatif et contribue directement aux objectifs climatiques urbains."
            ImpactClass.MOYEN ->
                "$base Cet impact est positif et peut être amplifié par une augmentation des trajets verts."
            ImpactClass.FAIBLE ->
                "$base L’impact reste limité. Des actions supplémentaires sont recommandées pour renforcer la contribution environnementale."
        }
    }

    fun run(data: ESGInput): ESGOutput {
        val score = computeScore(data)
        val impact = classify(score)
        val priority = priorityLevel(impact)
        val message = generateMessage(data, impact)

        return ESGOutput(
            scoreEsg = score,
            classeImpact = impact,
            messageAoq = message,
            priorite = priority
        )
    }
}
