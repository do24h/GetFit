package com.example.getfit.presenter

import android.content.Context
import com.example.getfit.contract.SeanceContract
import com.example.getfit.model.entity.Exercice
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.never
import org.mockito.kotlin.verify

/**
 * Tests unitaires pour SeancePresenter.
 *
 * Vérifie la logique de navigation entre exercices,
 * l'état des boutons, et la fin de séance.
 */
class SeancePresenterTest {

    // -------------------------------------------------------------------------
    // Mocks
    // -------------------------------------------------------------------------

    @Mock
    private lateinit var mockView: SeanceContract.View

    @Mock
    private lateinit var mockContext: Context

    private lateinit var presenter: SeancePresenter

    // -------------------------------------------------------------------------
    // Setup
    // -------------------------------------------------------------------------

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        presenter = SeancePresenter(mockView, mockContext)
    }

    // -------------------------------------------------------------------------
    // Tests : chargerSeance
    // -------------------------------------------------------------------------

    /**
     * Vérifie qu'au chargement, le premier exercice est affiché
     * avec le bon index (1) et le bon total (6).
     */
    @Test
    fun `chargerSeance affiche le premier exercice avec index 1 sur 6`() {
        presenter.chargerSeance(seanceId = 1L)

        verify(mockView).afficherExercice(
            exercice = any(),
            indexCourant = eq(1),
            total = eq(6)
        )
    }

    /**
     * Vérifie qu'au premier exercice, le bouton Précédent est désactivé.
     */
    @Test
    fun `chargerSeance desactive le bouton Precedent au premier exercice`() {
        presenter.chargerSeance(seanceId = 1L)

        verify(mockView).setPrecedentActif(false)
    }

    /**
     * Vérifie qu'au premier exercice, le bouton Suivant est actif
     * et le bouton Terminer est caché.
     */
    @Test
    fun `chargerSeance active Suivant et cache Terminer au premier exercice`() {
        presenter.chargerSeance(seanceId = 1L)

        verify(mockView).setSuivantActif(true)
        verify(mockView).afficherBoutonTerminer(false)
    }

    // -------------------------------------------------------------------------
    // Tests : onSuivantClique
    // -------------------------------------------------------------------------

    /**
     * Vérifie qu'après un clic sur Suivant depuis le premier exercice,
     * le deuxième exercice est affiché avec index 2.
     */
    @Test
    fun `onSuivantClique depuis le premier exercice affiche le deuxieme`() {
        presenter.chargerSeance(seanceId = 1L)

        presenter.onSuivantClique()

        verify(mockView).afficherExercice(
            exercice = any(),
            indexCourant = eq(2),
            total = eq(6)
        )
    }

    /**
     * Vérifie qu'arrivé au dernier exercice, le bouton Terminer
     * devient visible et Suivant disparaît.
     */
    @Test
    fun `onSuivantClique au dernier exercice affiche le bouton Terminer`() {
        presenter.chargerSeance(seanceId = 1L)

        // Naviguer jusqu'au dernier exercice (6 exercices → 5 clics)
        repeat(5) { presenter.onSuivantClique() }

        verify(mockView).afficherBoutonTerminer(true)
        verify(mockView).setSuivantActif(false)
    }

    /**
     * Vérifie qu'on ne peut pas aller au-delà du dernier exercice.
     */
    @Test
    fun `onSuivantClique au dernier exercice ne change pas l index`() {
        presenter.chargerSeance(seanceId = 1L)
        repeat(5) { presenter.onSuivantClique() } // Arriver au dernier

        presenter.onSuivantClique() // Clic de trop

        // L'index ne doit pas dépasser 6
        verify(mockView, never()).afficherExercice(any(), eq(7), any())
    }

    // -------------------------------------------------------------------------
    // Tests : onPrecedentClique
    // -------------------------------------------------------------------------

    /**
     * Vérifie que depuis le deuxième exercice, un clic sur Précédent
     * revient au premier.
     */
    @Test
    fun `onPrecedentClique depuis le deuxieme exercice revient au premier`() {
        presenter.chargerSeance(seanceId = 1L)
        presenter.onSuivantClique() // Aller au 2e

        presenter.onPrecedentClique()

        verify(mockView).afficherExercice(
            exercice = any(),
            indexCourant = eq(1),
            total = eq(6)
        )
    }

    /**
     * Vérifie qu'un clic sur Précédent au premier exercice n'a aucun effet.
     */
    @Test
    fun `onPrecedentClique au premier exercice ne fait rien`() {
        presenter.chargerSeance(seanceId = 1L)

        presenter.onPrecedentClique() // Ne doit rien faire

        // afficherExercice doit avoir été appelé une seule fois (au chargement)
        verify(mockView).afficherExercice(any(), eq(1), eq(6))
        verify(mockView, never()).afficherExercice(any(), eq(0), any())
    }

    // -------------------------------------------------------------------------
    // Tests : onTerminerClique
    // -------------------------------------------------------------------------

    /**
     * Vérifie que cliquer sur Terminer affiche la confirmation de fin.
     */
    @Test
    fun `onTerminerClique affiche la confirmation de fin de seance`() {
        presenter.chargerSeance(seanceId = 1L)

        presenter.onTerminerClique()

        verify(mockView).afficherConfirmationFin()
    }
}
