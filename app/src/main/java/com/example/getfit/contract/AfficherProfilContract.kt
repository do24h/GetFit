package com.example.getfit.contract

import com.example.getfit.model.entity.Utilisateur

interface AfficherProfilContract {

    interface View {

        fun afficherProfil(utilisateur: Utilisateur)
        fun afficherErreur(message : String)
        fun afficherListeProfiles(listeProfiles : List<Utilisateur>)

    }

    interface Presenter {
        fun chargerProfil(utilisateurId: Long) : Utilisateur?
        fun supprimerProfile(utilisateurId: Long) : Int
        fun afficherListeProfiles()
        fun changerProfile(utilisateur : Utilisateur)
    }
}