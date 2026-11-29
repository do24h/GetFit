package com.example.getfit.contract

import com.example.getfit.model.enum.Niveau
import com.example.getfit.model.enum.Objectif
import java.time.LocalDate
/**
 * Contrat pour l'écran de création de programme.
 * Définit la communication entre la View (UI) et le Presenter (logique).
 */
interface CreationProgrammeContract {

    interface View {

        /**
         * Méthodes utilisées par l'interface utilisateur (Activity).
         */
        fun afficherErreurChamp(champ: String, message: String)

        fun afficherSucces(nomProgramme: String)

        fun naviguerVersAccueil()

        fun afficherChargement(visible: Boolean)

        fun afficherErreur(message: String)
    }
    /**
     * Logique métier (Presenter).
     */

    interface Presenter {

        fun genererProgramme(
            nom: String,
            niveau: Niveau,
            objectif: Objectif,
            dateFin: LocalDate,
            seancesParSemaine: Int,
            utilisateurId: Long
        )

        fun validerChamp(champ: String, valeur: String): Boolean // validation simple
    }
}