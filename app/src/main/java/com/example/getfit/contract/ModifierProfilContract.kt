package com.example.getfit.contract

import com.example.getfit.model.entity.Utilisateur
import com.example.getfit.model.enum.NiveauActivite
import com.example.getfit.model.enum.Sexe

interface ModifierProfilContract {

    interface View {

        fun afficherProfil(utilisateur: Utilisateur)

        fun afficherErreurChamp(message: String)

        fun afficherErreur(message: String)
        fun afficherSucces(message : String)

    }

    interface Presenter {

        fun chargerProfil(utilisateurId: Long) : Utilisateur?
        fun onSauvegarderProfilClique(
            utilisateurId: Long,
            username: String,
            dateNaissanceString: String,
            sexe: Sexe,
            tailleString: String,
            unitesTaille : String,
            poidsString: String,
            unitesPoids : String,
            niveauActivite: NiveauActivite
        )
    }
}