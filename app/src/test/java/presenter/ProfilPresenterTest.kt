package com.example.getfit.presenter

import com.example.getfit.contract.ProfilContract
import com.example.getfit.model.entity.Utilisateur
import com.example.getfit.model.enum.NiveauActivite
import com.example.getfit.model.enum.Sexe
import com.example.getfit.model.repository.UtilisateurRepository
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.LocalDate

/**
 * Tests unitaires pour ProfilPresenter.
 *
 * Vérifie le chargement du profil, la validation des champs,
 * et la sauvegarde d'un utilisateur.
 */
class ProfilPresenterTest {

    // -------------------------------------------------------------------------
    // Mocks
    // -------------------------------------------------------------------------

    @Mock
    private lateinit var mockView: ProfilContract.View

    @Mock
    private lateinit var mockRepository: UtilisateurRepository

    private lateinit var presenter: ProfilPresenter

    // -------------------------------------------------------------------------
    // Données de test
    // -------------------------------------------------------------------------

    private val utilisateurFactice = Utilisateur(
        id            = 1L,
        nom           = "Jean Dupont",
        dateNaissance = LocalDate.of(1995, 6, 15),
        sexe          = Sexe.HOMME,
        taille        = 178.0,
        poids         = 75.0,
        niveauActivite = NiveauActivite.MODERE
    )

    // Données valides pour la sauvegarde
    private val nomValide           = "Jean Dupont"
    private val dateNaissanceValide = LocalDate.of(1995, 6, 15)
    private val sexeValide          = Sexe.HOMME
    private val tailleValide        = 178.0
    private val poidsValide         = 75.0
    private val niveauValide        = NiveauActivite.MODERE

    // -------------------------------------------------------------------------
    // Setup
    // -------------------------------------------------------------------------

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        presenter = ProfilPresenter(mockView, mockRepository)
    }

    // -------------------------------------------------------------------------
    // Tests : chargerProfil
    // -------------------------------------------------------------------------

    /**
     * Vérifie que si un utilisateurId est fourni et que le repository
     * retourne un utilisateur, la vue affiche ses données.
     */
    @Test
    fun `chargerProfil affiche le profil existant`() {
        whenever(mockRepository.getUtilisateurParId(1L))
            .thenReturn(utilisateurFactice)

        presenter.chargerProfil(utilisateurId = 1L)

        verify(mockView).afficherProfil(utilisateurFactice)
    }

    /**
     * Vérifie qu'au premier lancement (utilisateurId = null),
     * la vue affiche un profil vide (null).
     */
    @Test
    fun `chargerProfil affiche profil null au premier lancement`() {
        presenter.chargerProfil(utilisateurId = null)

        verify(mockView).afficherProfil(null)
    }

    /**
     * Vérifie que si le repository ne trouve pas l'utilisateur,
     * la vue affiche quand même un profil null sans erreur.
     */
    @Test
    fun `chargerProfil affiche null si utilisateur introuvable`() {
        whenever(mockRepository.getUtilisateurParId(99L))
            .thenReturn(null)

        presenter.chargerProfil(utilisateurId = 99L)

        verify(mockView).afficherProfil(null)
    }

    // -------------------------------------------------------------------------
    // Tests : onSauvegarderProfilClique — validation
    // -------------------------------------------------------------------------

    /**
     * Vérifie qu'un nom vide déclenche une erreur de champ
     * et empêche la sauvegarde.
     */
    @Test
    fun `sauvegarder avec nom vide affiche erreur champ et ne sauvegarde pas`() {
        presenter.onSauvegarderProfilClique(
            nom            = "",
            dateNaissance  = dateNaissanceValide,
            sexe           = sexeValide,
            taille         = tailleValide,
            poids          = poidsValide,
            niveauActivite = niveauValide
        )

        verify(mockView).afficherErreurChamp(any())
        verify(mockRepository, never()).sauvegarderUtilisateur(any())
    }

    /**
     * Vérifie qu'une taille invalide (≤ 0) déclenche une erreur de champ.
     */
    @Test
    fun `sauvegarder avec taille invalide affiche erreur champ`() {
        presenter.onSauvegarderProfilClique(
            nom            = nomValide,
            dateNaissance  = dateNaissanceValide,
            sexe           = sexeValide,
            taille         = 0.0,  // Invalide
            poids          = poidsValide,
            niveauActivite = niveauValide
        )

        verify(mockView).afficherErreurChamp(any())
        verify(mockRepository, never()).sauvegarderUtilisateur(any())
    }

    /**
     * Vérifie qu'un poids invalide (≤ 0) déclenche une erreur de champ.
     */
    @Test
    fun `sauvegarder avec poids invalide affiche erreur champ`() {
        presenter.onSauvegarderProfilClique(
            nom            = nomValide,
            dateNaissance  = dateNaissanceValide,
            sexe           = sexeValide,
            taille         = tailleValide,
            poids          = -5.0,  // Invalide
            niveauActivite = niveauValide
        )

        verify(mockView).afficherErreurChamp(any())
        verify(mockRepository, never()).sauvegarderUtilisateur(any())
    }

    // -------------------------------------------------------------------------
    // Tests : onSauvegarderProfilClique — succès
    // -------------------------------------------------------------------------

    /**
     * Vérifie qu'avec des données valides, le repository est appelé
     * et la vue navigue vers l'accueil.
     */
    @Test
    fun `sauvegarder avec donnees valides appelle le repository et navigue`() {
        whenever(mockRepository.sauvegarderUtilisateur(any()))
            .thenReturn(utilisateurFactice.id)

        presenter.onSauvegarderProfilClique(
            nom            = nomValide,
            dateNaissance  = dateNaissanceValide,
            sexe           = sexeValide,
            taille         = tailleValide,
            poids          = poidsValide,
            niveauActivite = niveauValide
        )

        verify(mockRepository).sauvegarderUtilisateur(any())
        verify(mockView).afficherAccueil(any())
    }

    /**
     * Vérifie que si le repository échoue lors de la sauvegarde,
     * la vue affiche un message d'erreur.
     */
    @Test
    fun `sauvegarder affiche erreur si le repository echoue`() {
        whenever(mockRepository.sauvegarderUtilisateur(any()))
            .thenThrow(RuntimeException("Erreur base de données"))

        presenter.onSauvegarderProfilClique(
            nom            = nomValide,
            dateNaissance  = dateNaissanceValide,
            sexe           = sexeValide,
            taille         = tailleValide,
            poids          = poidsValide,
            niveauActivite = niveauValide
        )

        verify(mockView).afficherErreur(any())
    }
}
