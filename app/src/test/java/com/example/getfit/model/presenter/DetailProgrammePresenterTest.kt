package com.example.getfit.model.presenter

import com.example.getfit.contract.DetailProgrammeContract
import com.example.getfit.model.entity.Programme
import com.example.getfit.model.entity.Seance
import com.example.getfit.model.enum.Niveau
import com.example.getfit.model.enum.Objectif
import com.example.getfit.model.repository.ProgrammeRepository
import com.example.getfit.model.repository.SeanceRepository
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.LocalDate

class DetailProgrammePresenterTest {

    private lateinit var view: DetailProgrammeContract.View
    private lateinit var programmeRepo: ProgrammeRepository
    private lateinit var seanceRepo: SeanceRepository
    private lateinit var presenter: DetailProgrammePresenter

    private val programmeMock = Programme(
        id = 1L,
        nom = "Full Body",
        niveau = Niveau.DEBUTANT,
        objectif = Objectif.ENDURANCE_MUSCULAIRE,
        dateFin = LocalDate.now().plusWeeks(4),
        dateCreation = LocalDate.now(),
        seancesParSemaine = 3,
        utilisateurId = 1L
    )

    private val seancesMock = listOf(
        Seance(id = 10L, programmeId = 1L, nom = "S1", date = LocalDate.now(), niveau = Niveau.DEBUTANT, dureeEstimee = 60, type = "Cardio", complete = true),
        Seance(id = 11L, programmeId = 1L, nom = "S2", date = LocalDate.now().plusDays(2), niveau = Niveau.DEBUTANT, dureeEstimee = 60, type = "Cardio", complete = false),
        Seance(id = 12L, programmeId = 1L, nom = "S3", date = LocalDate.now().plusDays(4), niveau = Niveau.DEBUTANT, dureeEstimee = 60, type = "Cardio", complete = false),
    )

    @Before
    fun setup() {
        view         = mock()
        programmeRepo = mock()
        seanceRepo   = mock()
        presenter    = DetailProgrammePresenter(view, programmeRepo, seanceRepo)
    }

    // ===== chargerProgramme =====

    @Test
    fun `chargerProgramme affiche programme et seances si trouve`() {
        whenever(programmeRepo.getById(1L)).thenReturn(programmeMock)
        whenever(seanceRepo.getByProgrammeId(1L)).thenReturn(seancesMock)

        presenter.chargerProgramme(1L)

        verify(view).afficherDetailProgramme(programmeMock)
        verify(view).afficherSeances(seancesMock)
    }

    @Test
    fun `chargerProgramme affiche erreur si programme null`() {
        whenever(programmeRepo.getById(99L)).thenReturn(null)
        whenever(seanceRepo.getByProgrammeId(99L)).thenReturn(emptyList())

        presenter.chargerProgramme(99L)

        verify(view).afficherErreur(any())
        verify(view, never()).afficherDetailProgramme(any())
    }

    // ===== onSeanceCliquee =====

    @Test
    fun `onSeanceCliquee navigue vers la seance`() {
        whenever(programmeRepo.getById(1L)).thenReturn(programmeMock)
        whenever(seanceRepo.getByProgrammeId(1L)).thenReturn(seancesMock)
        presenter.chargerProgramme(1L)

        presenter.onSeanceCliquee(11L)

        verify(view).naviguerVersSeance(11L)
    }

    // ===== onDemarrerSeanceCliquee =====

    @Test
    fun `onDemarrerSeance lance la premiere seance incomplete`() {
        whenever(programmeRepo.getById(1L)).thenReturn(programmeMock)
        whenever(seanceRepo.getByProgrammeId(1L)).thenReturn(seancesMock)
        presenter.chargerProgramme(1L)

        presenter.onDemarrerSeanceCliquee()

        // id 11 est la 1ère séance non complétée
        verify(view).naviguerVersSeance(11L)
    }

    @Test
    fun `onDemarrerSeance affiche erreur si toutes les seances sont completes`() {
        val toutesCompletes = seancesMock.map { it.copy(complete = true) }
        whenever(programmeRepo.getById(1L)).thenReturn(programmeMock)
        whenever(seanceRepo.getByProgrammeId(1L)).thenReturn(toutesCompletes)
        presenter.chargerProgramme(1L)

        presenter.onDemarrerSeanceCliquee()

        verify(view).afficherErreur(any())
        verify(view, never()).naviguerVersSeance(any())
    }
}