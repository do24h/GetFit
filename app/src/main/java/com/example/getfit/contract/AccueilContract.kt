package com.example.getfit.contract

import com.example.getfit.model.entity.Programme

interface AccueilContract {
    interface View {

        fun afficherProgrammes(programmes: List<Programme>)

        fun afficherEtatVide()

        fun naviguerVersCreationProgramme()

        fun naviguerVersDetailProgramme(programmeId: Long)

        fun afficherErreur(message: String)
    }

    interface Presenter {

        fun chargerProgrammes(utilisateurId: Long)

        fun onNouveauProgrammeClick()

        fun onProgrammeClick(programmeId: Long)

    }
}