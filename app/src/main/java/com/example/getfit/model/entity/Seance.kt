package com.example.getfit.model.entity

import com.example.getfit.model.enum.Niveau
import java.time.LocalDate

data class Seance (
    val id: Long = 0,
    val programmeId: Long,
    val nom: String,
    val date: LocalDate,
    val niveau: Niveau,
    val dureeEstimee: Int, // en minutes
    val type: String,
    val complete: Boolean = false
)