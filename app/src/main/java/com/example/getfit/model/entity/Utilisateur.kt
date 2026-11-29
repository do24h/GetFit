package com.example.getfit.model.entity

import com.example.getfit.model.enum.NiveauActivite
import com.example.getfit.model.enum.Sexe
import java.time.LocalDate
import java.time.Period

data class Utilisateur (
    val id: Long = 0,
    val username : String,
    val dateNaissance: LocalDate,
    val sexe: Sexe,
    val taille: Double,
    val poids: Double,
    val niveauActivite: NiveauActivite
    ) {
    fun age(): Int {
        return Period.between(dateNaissance, LocalDate.now()).years
    }
}