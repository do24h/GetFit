package com.example.getfit.model.entity

import java.time.Duration

data class Exercice(
    val id: Long = 0,
    val seanceId: Long,
    val nom: String,
    // null si exercice basé sur la durée
    val mesureExercice: TypeExercice,
    val duree: Int?,
    val repetitions: Int?
)
