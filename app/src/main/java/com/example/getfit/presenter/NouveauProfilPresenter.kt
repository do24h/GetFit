package com.example.getfit.presenter

import android.content.Context
import android.content.SharedPreferences
import com.example.getfit.contract.NouveauProfilContract
import com.example.getfit.model.entity.Utilisateur
import com.example.getfit.model.enum.NiveauActivite
import com.example.getfit.model.enum.Sexe
import com.example.getfit.model.repository.UtilisateurRepository
import java.time.LocalDate

class NouveauProfilPresenter(
    private var view: NouveauProfilContract.View?,
    private var utilisateurRepository: UtilisateurRepository,
    private val sharedPreferences: SharedPreferences
) : NouveauProfilContract.Presenter {

    override fun onSauvegarderProfilClique(
        username: String,
        dateNaissanceString: String,
        sexe: Sexe,
        tailleString: String,
        uniteTaille : String,
        poidsString: String,
        unitePoids : String,
        niveauActivite: NiveauActivite)
    {
        if (username.isBlank()) {
            view?.afficherErreurChamp("Le nom d'utilisateur ne peut pas être vide.")
            return
        }

        if(dateNaissanceString.isBlank() || dateNaissanceString == "Choisir une date")  {
            view?.afficherErreurChamp("La date de naissance ne peut pas être vide.")
            return
        }
        val dateNaissance = try {
            LocalDate.parse(dateNaissanceString)
        } catch (e: Exception) {
            view?.afficherErreurChamp("Format de date invalide.")
            return
        }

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

        val utilisateur = Utilisateur(0, username, dateNaissance, sexe, taille, poids, niveauActivite)

        val resultat = utilisateurRepository.insertUtilisateur(utilisateur)

        resultat.onSuccess {
            val utilisateurId = resultat.getOrNull()
            val keyUniteTaille = "${utilisateurId}_unites_taille"
            val keyUnitePoids = "${utilisateurId}_unites_poids"
            val editor = sharedPreferences.edit()
            editor.putString(keyUniteTaille, uniteTaille)
            editor.putString(keyUnitePoids, unitePoids)
            editor.apply()

            view?.afficherSucces("Nouveau profile créé avec succès")
        }
        resultat.onFailure {
            view?.afficherErreur("La création du compte a échoué. Veuillez réessayer.")
        }
    }
}