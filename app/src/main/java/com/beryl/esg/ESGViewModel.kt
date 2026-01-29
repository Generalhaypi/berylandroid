package com.beryl.esg

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.beryl.esg.api.ESGRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ESGViewModel : ViewModel() {

    private val engine = AOQESGEngine()
    private val repository = ESGRepository()

    private val _result = MutableStateFlow<ESGOutput?>(null)
    val result: StateFlow<ESGOutput?> = _result

    fun loadFromApi(ville: String, periode: String) {
        viewModelScope.launch {
            try {
                val apiData = repository.fetchImpact(ville, periode)

                val input = ESGInput(
                    kmVerts = apiData.kmVerts,
                    co2EviteKg = apiData.co2EviteKg,
                    trajets = apiData.trajets,
                    ville = apiData.ville,
                    periode = apiData.periode,
                    profil = apiData.profil
                )

                _result.value = engine.run(input)
            } catch (e: Exception) {
                _result.value = ESGOutput(
                    scoreEsg = 0.0,
                    classeImpact = ImpactClass.FAIBLE,
                    messageAoq = "Données ESG indisponibles.",
                    priorite = 0
                )
            }
        }
    }
}
