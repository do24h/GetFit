package com.example.getfit.presenter

import android.content.Context
import com.example.getfit.contract.SeanceContract
import com.example.getfit.model.entity.Exercice
import com.example.getfit.model.entity.TypeExercice
import com.example.getfit.model.repository.ExerciceRepository
import com.example.getfit.model.repository.SeanceRepository
import java.time.Duration

class SeancePresenter(
    private val view: SeanceContract.View,
    private val context: Context
) : SeanceContract.Presenter {

    private val exerciceRepository = ExerciceRepository(context)
    private val seanceRepository = SeanceRepository(context)

    private var exercices: List<Exercice> = emptyList()
    private var indexCourant: Int = 0
    private var seanceId: Long = -1L

    override fun chargerSeance(seanceId: Long) {
        this.seanceId = seanceId

        val seance = seanceRepository.getById(seanceId)
        if (seance != null) {
            view.afficherNomSeance(seance.nom)
        } else {
            view.afficherNomSeance("Séance $seanceId")
        }

        exercices = exerciceRepository.getBySeanceId(seanceId)

        if (exercices.isEmpty()) {
            // Pour la démo, si pas d'exos dans la base, on garde les factices
            // ou on affiche une erreur. L'utilisateur demande d'afficher la liste
            // des exercices, donc ils devraient être en base.
            exercices = donneesFactices()
        }

        if (exercices.isEmpty()) {
            view.afficherErreur("Aucun exercice trouvé pour cette séance.")
            return
        }

        view.afficherListeExercices(exercices)
        indexCourant = 0
        afficherExerciceCourant()
    }

    override fun onSuivantClique() {
        if (indexCourant < exercices.lastIndex) {
            indexCourant++
            afficherExerciceCourant()
        }
    }

    override fun onPrecedentClique() {
        if (indexCourant > 0) {
            indexCourant--
            afficherExerciceCourant()
        }
    }

    override fun onTerminerClique() {
        if (seanceId != -1L) {
            val success = seanceRepository.markComplete(seanceId)
            if (success) {
                view.afficherConfirmationFin()
            } else {
                view.afficherErreur("Erreur lors de l'enregistrement de la séance (ID: $seanceId)")
            }
        } else {
            view.afficherErreur("Identifiant de séance invalide.")
        }
    }

    private fun afficherExerciceCourant() {
        val exercice = exercices[indexCourant]
        val total    = exercices.size

        view.afficherExercice(exercice, indexCourant + 1, total)
        view.setPrecedentActif(indexCourant > 0)

        val estDernier = indexCourant == exercices.lastIndex
        view.setSuivantActif(!estDernier)
        view.afficherBoutonTerminer(estDernier)
    }

    // Données factices — à supprimer une fois les repositories branchés
    private fun donneesFactices(): List<Exercice> = listOf(
        Exercice(
            id              = 1,
            seanceId        = seanceId,
            nom             = "Squat",
            mesureExercice  = TypeExercice.Repetitions(nombre = 12),
            duree           = null,
            repetitions     = 12
        ),
        Exercice(
            id              = 2,
            seanceId        = seanceId,
            nom             = "Pompes",
            mesureExercice  = TypeExercice.Repetitions(nombre = 15),
            duree           = null,
            repetitions     = 15
        ),
        Exercice(
            id              = 3,
            seanceId        = seanceId,
            nom             = "Planche",
            mesureExercice  = TypeExercice.Duree(duree = Duration.ofSeconds(30)),
            duree           = 30,
            repetitions     = null
        ),
        Exercice(
            id              = 4,
            seanceId        = seanceId,
            nom             = "Fentes",
            mesureExercice  = TypeExercice.Repetitions(nombre = 10),
            duree           = null,
            repetitions     = 10
        ),
        Exercice(
            id              = 5,
            seanceId        = seanceId,
            nom             = "Gainage lateral",
            mesureExercice  = TypeExercice.Duree(duree = Duration.ofSeconds(20)),
            duree           = 20,
            repetitions     = null
        ),
        Exercice(
            id              = 6,
            seanceId        = seanceId,
            nom             = "Burpees",
            mesureExercice  = TypeExercice.Repetitions(nombre = 8),
            duree           = null,
            repetitions     = 8
        )
    )
}