package com.example.getfit.model.presenter

import com.example.getfit.contract.CreationProgrammeContract
import com.example.getfit.model.enum.Niveau
import com.example.getfit.model.enum.Objectif
import com.example.getfit.model.repository.ProgrammeRepository
import com.example.getfit.model.repository.SeanceRepository
import com.example.getfit.model.repository.ExerciceRepository
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.*
import java.time.LocalDate

class CreationProgrammePresenterTest {

    private lateinit var view: CreationProgrammeContract.View
    private lateinit var programmeRepo: ProgrammeRepository
    private lateinit var seanceRepo: SeanceRepository
    private lateinit var exerciceRepo: ExerciceRepository
    private lateinit var presenter: CreationProgrammePresenter

    @Before
    fun setup() {
        view = mock()
        programmeRepo = mock()
        seanceRepo = mock()
        exerciceRepo = mock()

        presenter = CreationProgrammePresenter(
            view,
            programmeRepo,
            seanceRepo,
            exerciceRepo
        )
    }

    @Test
    fun validerChamp_retourne_false_si_vide() {
        val result = presenter.validerChamp("nom", "")

        assert(!result)
        verify(view).afficherErreurChamp("nom", "Champ obligatoire")
    }

    @Test
    fun validerChamp_retourne_true_si_non_vide() {
        val result = presenter.validerChamp("nom", "Mon programme")

        assert(result)
        verify(view, never()).afficherErreurChamp(any(), any())
    }

    @Test
    fun genererProgramme_erreur_nom_vide() {
        presenter.genererProgramme(
            nom = "",
            niveau = Niveau.DEBUTANT,
            objectif = Objectif.ENDURANCE_MUSCULAIRE,
            dateFin = LocalDate.now().plusWeeks(4),
            seancesParSemaine = 3,
            utilisateurId = 1L
        )

        verify(view).afficherErreurChamp("nom", "Champ obligatoire")
        verify(programmeRepo, never()).insertProgramme(any())
    }

    @Test
    fun genererProgramme_erreur_seances_0() {
        presenter.genererProgramme(
            nom = "Test",
            niveau = Niveau.DEBUTANT,
            objectif = Objectif.FORCE,
            dateFin = LocalDate.now().plusWeeks(4),
            seancesParSemaine = 0,
            utilisateurId = 1L
        )

        verify(view).afficherErreur("Séances invalide")
        verify(programmeRepo, never()).insertProgramme(any())
    }

    @Test
    fun genererProgramme_erreur_max_seances() {
        presenter.genererProgramme(
            nom = "Test",
            niveau = Niveau.DEBUTANT,
            objectif = Objectif.FORCE,
            dateFin = LocalDate.now().plusWeeks(4),
            seancesParSemaine = 5,
            utilisateurId = 1L
        )

        verify(view).afficherErreur("Maximum 4 séances par semaine")
        verify(programmeRepo, never()).insertProgramme(any())
    }

    @Test
    fun genererProgramme_success() {
        whenever(programmeRepo.insertProgramme(any())).thenReturn(42L)

        presenter.genererProgramme(
            nom = "Full Body",
            niveau = Niveau.INTERMEDIAIRE,
            objectif = Objectif.PRISE_DE_MUSCLE,
            dateFin = LocalDate.now().plusWeeks(4),
            seancesParSemaine = 3,
            utilisateurId = 1L
        )

        verify(programmeRepo).insertProgramme(any())
        verify(seanceRepo, times(12)).insertSeance(any())

        verify(view).afficherSucces("Full Body")
        verify(view).naviguerVersAccueil()
    }

    @Test
    fun genererProgramme_exception_repo() {
        whenever(programmeRepo.insertProgramme(any()))
            .thenThrow(RuntimeException("DB error"))

        presenter.genererProgramme(
            nom = "Test",
            niveau = Niveau.AVANCE,
            objectif = Objectif.PERTE_DE_POIDS,
            dateFin = LocalDate.now().plusWeeks(2),
            seancesParSemaine = 2,
            utilisateurId = 1L
        )

        verify(view).afficherErreur("Erreur création programme")
        verify(view, never()).naviguerVersAccueil()
    }
}