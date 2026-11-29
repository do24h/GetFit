package com.example.getfit.presenter

import com.example.getfit.contract.AccueilContract
import com.example.getfit.model.entity.Programme
import com.example.getfit.model.enum.Niveau
import com.example.getfit.model.enum.Objectif
import com.example.getfit.model.repository.ProgrammeRepository
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.LocalDate

/**
 * Tests unitaires pour AccueilPresenter.
 *
 * Vérifie le chargement des programmes, la gestion de la liste vide,
 * et la navigation depuis l'écran d'accueil.
 */
class AccueilPresenterTest {

    // -------------------------------------------------------------------------
    // Mocks
    // -------------------------------------------------------------------------

    @Mock
    private lateinit var mockView: AccueilContract.View

    @Mock
    private lateinit var mockRepository: ProgrammeRepository

    private lateinit var presenter: AccueilPresenter

    // -------------------------------------------------------------------------
    // Données de test
    // -------------------------------------------------------------------------

    private val programmesFactices = listOf(
        Programme(
            id = 1L,
            nom = "Programme Débutant",
            niveau = Niveau.DEBUTANT,
            objectif = Objectif.PERTE_DE_POIDS,
            dateFin = LocalDate.now().plusWeeks(4),
            dateCreation = LocalDate.now(),
            seancesParSemaine = 3,
            utilisateurId = 42L
        ),
        Programme(
            id = 2L,
            nom = "Programme Intermédiaire",
            niveau = Niveau.INTERMEDIAIRE,
            objectif = Objectif.PRISE_DE_MUSCLE,
            dateFin = LocalDate.now().plusWeeks(4),
            dateCreation = LocalDate.now(),
            seancesParSemaine = 3,
            utilisateurId = 42L
        )
    )

    // -------------------------------------------------------------------------
    // Setup
    // -------------------------------------------------------------------------

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        presenter = AccueilPresenter(mockView, mockRepository)
    }

    // -------------------------------------------------------------------------
    // Tests : chargerProgrammes
    // -------------------------------------------------------------------------

    /**
     * Vérifie que si le repository retourne une liste de programmes,
     * la vue affiche cette liste.
     */
    @Test
    fun `chargerProgrammes affiche la liste quand des programmes existent`() {
        whenever(mockRepository.getProgrammesParUtilisateur(42L))
            .thenReturn(programmesFactices)

        presenter.chargerProgrammes(utilisateurId = 42L)

        verify(mockView).afficherProgrammes(programmesFactices)
    }

    /**
     * Vérifie que si le repository retourne une liste vide,
     * la vue affiche l'état vide.
     */
    @Test
    fun `chargerProgrammes affiche etat vide quand aucun programme`() {
        whenever(mockRepository.getProgrammesParUtilisateur(42L))
            .thenReturn(emptyList())

        presenter.chargerProgrammes(utilisateurId = 42L)

        verify(mockView).afficherEtatVide()
    }

    /**
     * Vérifie que si le repository lance une exception,
     * la vue affiche un message d'erreur.
     */
    @Test
    fun `chargerProgrammes affiche erreur en cas d exception du repository`() {
        whenever(mockRepository.getProgrammesParUtilisateur(any()))
            .thenThrow(RuntimeException("Erreur base de données"))

        presenter.chargerProgrammes(utilisateurId = 42L)

        verify(mockView).afficherErreur(any())
    }

    /**
     * Vérifie que si la liste est vide, la vue n'appelle
     * jamais afficherProgrammes.
     */
    @Test
    fun `chargerProgrammes n appelle pas afficherProgrammes si liste vide`() {
        whenever(mockRepository.getProgrammesParUtilisateur(42L))
            .thenReturn(emptyList())

        presenter.chargerProgrammes(utilisateurId = 42L)

        verify(mockView, org.mockito.kotlin.never()).afficherProgrammes(any())
    }

    // -------------------------------------------------------------------------
    // Tests : navigation
    // -------------------------------------------------------------------------

    /**
     * Vérifie qu'un clic sur "Nouveau programme" déclenche
     * la navigation vers l'écran de création.
     */
    @Test
    fun `onNouveauProgrammeClick navigue vers la creation de programme`() {
        presenter.onNouveauProgrammeClick()

        verify(mockView).naviguerVersCreationProgramme()
    }

    /**
     * Vérifie qu'un clic sur un programme déclenche la navigation
     * vers le détail avec le bon ID.
     */
    @Test
    fun `onProgrammeClick navigue vers le detail avec le bon id`() {
        presenter.onProgrammeClick(programmeId = 3L)

        verify(mockView).naviguerVersDetailProgramme(3L)
    }
}
