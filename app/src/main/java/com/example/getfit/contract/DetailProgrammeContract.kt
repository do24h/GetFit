package com.example.getfit.contract

import com.example.getfit.model.entity.Programme
import com.example.getfit.model.entity.Seance
/**
 * Contrat pour l'écran détail d’un programme.
 * Définit le lien entre la View (UI) et le Presenter (logique).
 */

interface DetailProgrammeContract {
    /**
     * Partie UI (Activity / Fragment).
     */
    interface View {
        fun afficherDetailProgramme(programme: Programme) // afficher infos du programme
        fun afficherSeances(seances: List<Seance>) // afficher la liste des séances
        fun naviguerVersSeance(seanceId: Long) // ouvrir une séance
        fun afficherErreur(message: String) // afficher une erreur
    }
    /**
     * Logique métier (Presenter).
     */
    interface Presenter {
        fun chargerProgramme(programmeId: Long)// charger programme + séances
        fun onDemarrerSeanceCliquee() // bouton démarrer séance
        fun onSeanceCliquee(seanceId: Long) // clic sur une séance

    }
}