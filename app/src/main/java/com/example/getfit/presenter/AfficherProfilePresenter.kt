package com.example.getfit.presenter

import com.example.getfit.contract.AfficherProfilContract
import com.example.getfit.model.entity.Utilisateur
import com.example.getfit.model.repository.UtilisateurRepository

class AfficherProfilePresenter(
    private var view : AfficherProfilContract.View?,
    private var utilisateurRepository: UtilisateurRepository
) : AfficherProfilContract.Presenter {

    override fun chargerProfil(utilisateurId: Long) : Utilisateur? {
        if(utilisateurId == -1L) {
            view?.afficherErreur("Erreur : ce profile n'existe pas")
            return null
        }
        else {
            return utilisateurRepository.findUtilisateurById(utilisateurId)
        }
    }

    override fun supprimerProfile(utilisateurId: Long) : Int {
        if(utilisateurId == -1L) {
            view?.afficherErreur("Erreur lors de la suppression du profile.")
            return -1
        }
        else {
            return utilisateurRepository.deleteUtilisateurById(utilisateurId)
        }
    }

    override fun afficherListeProfiles() {
        try {
            val listeProfiles = utilisateurRepository.getAllUtilisateurs()
            view?.afficherListeProfiles(listeProfiles)
        }
        catch (e : Exception) {
            view?.afficherErreur("Erreur lors du chargement de la liste de profiles")
        }
    }

    override fun changerProfile(utilisateur: Utilisateur) {
        view?.afficherProfil(utilisateur)
    }

}