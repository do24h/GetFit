package com.example.getfit.contract

import com.example.getfit.model.entity.Exercice

interface SeanceContract {
    interface View {
        fun afficherNomSeance(nom: String)
        fun afficherListeExercices(exercices: List<Exercice>)
        fun afficherExercice(exercice: Exercice, indexCourant: Int, total: Int)
        fun setPrecedentActif(actif: Boolean)
        fun setSuivantActif(actif: Boolean)
        fun afficherBoutonTerminer(visible: Boolean)
        fun afficherConfirmationFin()
        fun quitterSeance()
        fun afficherErreur(message: String)
    }

    interface Presenter {
        fun chargerSeance(seanceId: Long)
        fun onSuivantClique()
        fun onPrecedentClique()
        fun onTerminerClique()
    }
}