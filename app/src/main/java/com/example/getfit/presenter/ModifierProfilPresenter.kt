package com.example.getfit.presenter

import android.content.SharedPreferences
import com.example.getfit.contract.ModifierProfilContract
import com.example.getfit.model.entity.Utilisateur
import com.example.getfit.model.enum.NiveauActivite
import com.example.getfit.model.enum.Sexe
import com.example.getfit.model.repository.UtilisateurRepository
import java.time.LocalDate
import kotlin.onFailure
import kotlin.onSuccess

class ModifierProfilPresenter(
    private var view: ModifierProfilContract.View?,
    private var utilisateurRepository: UtilisateurRepository,
    private val sharedPreferences: SharedPreferences
) : ModifierProfilContract.Presenter {

    override fun chargerProfil(utilisateurId: Long) : Utilisateur? {
        if(utilisateurId == -1L) {
            view?.afficherErreur("Erreur : ce profile n'existe pas")
            return null
        }
        else {
            return utilisateurRepository.findUtilisateurById(utilisateurId)
        }
    }

    override fun onSauvegarderProfilClique(
        utilisateurId: Long,
        username: String,
        dateNaissanceString: String,
        sexe: Sexe,
        tailleString: String,
        unitesTaille : String,
        poidsString: String,
        unitesPoids : String,
        niveauActivite: NiveauActivite
    ) {

        if (username.isBlank()) {
            view?.afficherErreurChamp("Le nom d'utilisateur ne peut pas être vide.")
            return
        }

        val dateNaissance = LocalDate.parse(dateNaissanceString)

        if(tailleString.isBlank()) {
            view?.afficherErreurChamp("La taille ne peut pas être vide.")
            return
        }
        val taille = tailleString.toDouble()

        if(poidsString.isBlank()) {
            view?.afficherErreurChamp("Le poids ne peut pas être vide.")
            return
        }
        val poids = poidsString.toDouble()

        val updatedUtilisateur = Utilisateur(0, username, dateNaissance, sexe, taille, poids, niveauActivite)

        val keyUniteTaille = "${utilisateurId}_unites_taille"
        val keyUnitePoids = "${utilisateurId}_unites_poids"
        val editor = sharedPreferences.edit()
        editor.putString(keyUniteTaille, unitesTaille)
        editor.putString(keyUnitePoids, unitesPoids)
        editor.apply()

        val resultat = utilisateurRepository.updateUtilisateur(updatedUtilisateur, utilisateurId)

        resultat.onSuccess {
            view?.afficherSucces("Profile modifié avec succès.")
        }
        resultat.onFailure {
            view?.afficherErreur("La création du compte a échoué. Veuillez réessayer.")
        }

    }

}