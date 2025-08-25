package com.example.fisherflanker

data class TaskResult(
    val aplicador: String,
    val tablet: String,
    val escuela: String,
    val participante: String,
    val grado: String,
    val grupo: String,
    val trialNumber: Int,
    val block: String,
    val flankerType: String, // "congruente", "incongruente", or "neutral"
    val targetDirection: String, // "izquierda" or "derecha"
    val flankerDirection: String, // "izquierda", "derecha", or "neutral"
    val fishLocation: String, // "arriba" or "abajo"
    val cueType: String, // "sin_pista", "pista_central", "pista_doble", "pista_espacial"
    val cueLocation: String, // "arriba", "abajo", or "na"
    val initialFixationTime: Int, // Duration in ms
    val buttonPressed: String, // "izquierda", "derecha", or "NA"
    val result: String, // "Correcto", "Incorrecto", or "Tiempo agotado"
    val responseTime: Long // Time from stimulus presentation to button press
)