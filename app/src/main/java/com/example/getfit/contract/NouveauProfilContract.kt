package com.example.getfit.contract

import com.example.getfit.model.entity.Utilisateur
import com.example.getfit.model.enum.NiveauActivite
import com.example.getfit.model.enum.Sexe

interface NouveauProfilContract {

    interface View {
        fun afficherErreurChamp(message: String)

        fun afficherErreur(message: String)
        fun afficherSucces(message : String)
    }

    interface Presenter {

        fun onSauvegarderProfilClique(
            username: String,
            dateNaissanceString: String,
            sexe: Sexe,
            tailleString: String,
            uniteTaille : String,
            poidsString: String,
            unitePoids : String,
            niveauActivite: NiveauActivite
        )
    }
}