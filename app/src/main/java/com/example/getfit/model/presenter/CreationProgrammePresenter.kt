package com.example.getfit.model.presenter

import com.example.getfit.contract.CreationProgrammeContract
import com.example.getfit.model.entity.Programme
import com.example.getfit.model.entity.Seance
import com.example.getfit.model.entity.Exercice
import com.example.getfit.model.entity.TypeExercice
import com.example.getfit.model.enum.Niveau
import com.example.getfit.model.enum.Objectif
import com.example.getfit.model.repository.ProgrammeRepository
import com.example.getfit.model.repository.SeanceRepository
import com.example.getfit.model.repository.ExerciceRepository
import java.time.LocalDate
import java.time.Duration
/**
 * Presenter responsable de la création d’un programme.
 * Il gère :
 * - la validation des données
 * - la création du programme
 * - la génération des séances
 */
class CreationProgrammePresenter(
    private val view: CreationProgrammeContract.View,
    private val programmeRepo: ProgrammeRepository,
    private val seanceRepo: SeanceRepository,
    private val exerciceRepo: ExerciceRepository
) : CreationProgrammeContract.Presenter {

    /**
     * Vérifie si un champ est vide.
     */
    override fun validerChamp(champ: String, valeur: String): Boolean {
        return if (valeur.isBlank()) {
            view.afficherErreurChamp(champ, "Champ obligatoire")
            false
        } else {
            true
        }
    }

    /**
     * Crée un programme et génère ses séances automatiquement.
     */
    override fun genererProgramme(
        nom: String,
        niveau: Niveau,
        objectif: Objectif,
        dateFin: LocalDate,
        seancesParSemaine: Int,
        utilisateurId: Long
    ) {
        val joursDisponibles = listOf(0L, 2L, 4L, 6L) // lun, mer, ven, dim

        // validation champs
        if (nom.isBlank()) {
            view.afficherErreurChamp("nom", "Champ obligatoire")
            return
        }

        if (seancesParSemaine <= 0) {
            view.afficherErreur("Séances invalide")
            return
        }

        if (seancesParSemaine > joursDisponibles.size) {
            view.afficherErreur("Maximum ${joursDisponibles.size} séances par semaine")
            return
        }
        view.afficherChargement(true)

        try {
            // 1. créer programme
            val programme = Programme(
                nom = nom,
                niveau = niveau,
                objectif = objectif,
                dateFin = dateFin,
                dateCreation = LocalDate.now(),
                seancesParSemaine = seancesParSemaine,
                utilisateurId = utilisateurId
            )

            val programmeId = programmeRepo.insertProgramme(programme)

            // 2. générer séances
            var semaines = programme.dureeEnSemaines()
            if (semaines <= 0) semaines = 1 // Au moins une semaine si date de fin trop proche

            val joursSelectionnes = joursDisponibles
                .take(seancesParSemaine)
                .sorted()

            var seanceCount = 1
            for (s in 0 until semaines) {
                for (jour in joursSelectionnes) {

                    val date = LocalDate.now()
                        .plusWeeks(s)
                        .plusDays(jour)

                    val seance = Seance(
                        programmeId = programmeId,
                        nom = "Séance $seanceCount",
                        date = date,
                        niveau = niveau,
                        dureeEstimee = 60,
                        type = objectif.name,
                        complete = false
                    )

                    val seanceIdLocal = seanceRepo.insertSeance(seance)
                    
                    // 3. générer exercices adaptés à l'objectif pour chaque séance
                    genererExercicesPourSeance(seanceIdLocal, objectif)
                    
                    seanceCount++
                }
            }
            // 4. Succès
            view.afficherChargement(false)
            view.afficherSucces(nom)

        } catch (e: Exception) {
            // Gestion erreur
            view.afficherChargement(false)
            view.afficherErreur("Erreur création programme")
        }
    }

    private fun genererExercicesPourSeance(seanceId: Long, objectif: Objectif) {
        val exercices = when (objectif) {
            Objectif.PRISE_DE_MUSCLE -> listOf(
                Exercice(seanceId = seanceId, nom = "Développé couché", mesureExercice = TypeExercice.Repetitions(10), repetitions = 10, duree = null),
                Exercice(seanceId = seanceId, nom = "Squat barre", mesureExercice = TypeExercice.Repetitions(8), repetitions = 8, duree = null),
                Exercice(seanceId = seanceId, nom = "Tractions", mesureExercice = TypeExercice.Repetitions(8), repetitions = 8, duree = null),
                Exercice(seanceId = seanceId, nom = "Curl Biceps", mesureExercice = TypeExercice.Repetitions(12), repetitions = 12, duree = null)
            )
            Objectif.PERTE_DE_POIDS -> listOf(
                Exercice(seanceId = seanceId, nom = "Burpees", mesureExercice = TypeExercice.Repetitions(15), repetitions = 15, duree = null),
                Exercice(seanceId = seanceId, nom = "Jumping Jacks", mesureExercice = TypeExercice.Duree(Duration.ofSeconds(60)), repetitions = null, duree = 60),
                Exercice(seanceId = seanceId, nom = "Mountain Climbers", mesureExercice = TypeExercice.Duree(Duration.ofSeconds(45)), repetitions = null, duree = 45),
                Exercice(seanceId = seanceId, nom = "Corde à sauter", mesureExercice = TypeExercice.Duree(Duration.ofSeconds(120)), repetitions = null, duree = 120)
            )
            Objectif.ENDURANCE_MUSCULAIRE -> listOf(
                Exercice(seanceId = seanceId, nom = "Pompes", mesureExercice = TypeExercice.Repetitions(20), repetitions = 20, duree = null),
                Exercice(seanceId = seanceId, nom = "Fentes sautées", mesureExercice = TypeExercice.Repetitions(15), repetitions = 15, duree = null),
                Exercice(seanceId = seanceId, nom = "Gainage", mesureExercice = TypeExercice.Duree(Duration.ofSeconds(60)), repetitions = null, duree = 60),
                Exercice(seanceId = seanceId, nom = "Squat sauté", mesureExercice = TypeExercice.Repetitions(15), repetitions = 15, duree = null)
            )
            Objectif.FORCE -> listOf(
                Exercice(seanceId = seanceId, nom = "Soulevé de terre", mesureExercice = TypeExercice.Repetitions(5), repetitions = 5, duree = null),
                Exercice(seanceId = seanceId, nom = "Squat lourd", mesureExercice = TypeExercice.Repetitions(5), repetitions = 5, duree = null),
                Exercice(seanceId = seanceId, nom = "Développé militaire", mesureExercice = TypeExercice.Repetitions(5), repetitions = 5, duree = null)
            )
        }
        exercices.forEach { exerciceRepo.insertExercice(it) }
    }
}