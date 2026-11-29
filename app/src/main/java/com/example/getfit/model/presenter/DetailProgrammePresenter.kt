package com.example.getfit.model.presenter

import com.example.getfit.model.repository.SeanceRepository
import com.example.getfit.contract.DetailProgrammeContract
import com.example.getfit.model.entity.Seance
import com.example.getfit.model.repository.ProgrammeRepository
/**
 * Presenter de l’écran détail programme.
 * Gère l’affichage du programme et de ses séances.
 */
class DetailProgrammePresenter(
    private val view: DetailProgrammeContract.View,
    private val programmeRepo: ProgrammeRepository,
    private val seanceRepo: SeanceRepository
) : DetailProgrammeContract.Presenter {
    // Liste des séances chargées en mémoire

    private var seances: List<Seance> = emptyList()
    /**
     * Charge un programme et ses séances depuis la base de données.
     */
    override fun chargerProgramme(programmeId: Long) {

        val programme = programmeRepo.getById(programmeId)
        seances = seanceRepo.getByProgrammeId(programmeId)

        if (programme != null) {
            view.afficherDetailProgramme(programme)
            view.afficherSeances(seances)
        } else {
            view.afficherErreur("Programme introuvable")
        }
    }
    /**
     * Quand l’utilisateur clique sur une séance.
     */
    override fun onSeanceCliquee(seanceId: Long) {
        view.naviguerVersSeance(seanceId)
    }
    /**
     * Lance la prochaine séance non complétée.
     */
    override fun onDemarrerSeanceCliquee() {
        val next = seances.firstOrNull { !it.complete }

        if (next != null) {
            view.naviguerVersSeance(next.id)
        } else {
            view.afficherErreur("Aucune séance disponible")
        }
    }
}