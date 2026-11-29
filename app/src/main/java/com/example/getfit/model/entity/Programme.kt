package com.example.getfit.model.entity

import com.example.getfit.model.enum.Niveau
import com.example.getfit.model.enum.Objectif
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class Programme (
    val id: Long = 0,
    val nom: String,
    val niveau: Niveau,
    val objectif: Objectif,
    val dateFin: LocalDate,
    val dateCreation: LocalDate,
    val seancesParSemaine: Int,
    val utilisateurId: Long
) {
    fun dureeEnJours(): Long = ChronoUnit.DAYS.between(dateCreation, dateFin)
    fun dureeEnSemaines(): Long = ChronoUnit.WEEKS.between(dateCreation, dateFin)
}