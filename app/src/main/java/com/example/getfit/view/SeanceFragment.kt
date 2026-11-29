package com.example.getfit.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.getfit.R
import com.example.getfit.contract.SeanceContract
import com.example.getfit.model.entity.Exercice
import com.example.getfit.model.entity.TypeExercice
import com.example.getfit.presenter.SeancePresenter
import com.example.getfit.view.adapter.ExerciceSeanceAdapter
import com.google.android.material.button.MaterialButton
import java.util.Locale

class SeanceFragment : Fragment(), SeanceContract.View {

    // -------------------------------------------------------------------------
    // Vues
    // -------------------------------------------------------------------------
    private lateinit var rvListeExercices: RecyclerView
    private lateinit var tvTitreSeance: TextView
    private lateinit var tvProgressionTexte: TextView
    private lateinit var progressBarSeance: ProgressBar
    private lateinit var tvNomExercice: TextView
    private lateinit var tvRepetitions: TextView
    private lateinit var layoutMinuteur: LinearLayout
    private lateinit var tvMinuteur: TextView
    private lateinit var btnPauseReprendre: MaterialButton
    private lateinit var btnPrecedent: MaterialButton
    private lateinit var btnSuivant: MaterialButton
    private lateinit var btnTerminer: MaterialButton
    private lateinit var tvErreur: TextView

    private lateinit var exerciceAdapter: ExerciceSeanceAdapter

    // -------------------------------------------------------------------------
    // Presenter
    // -------------------------------------------------------------------------
    private lateinit var presenter: SeanceContract.Presenter

    // -------------------------------------------------------------------------
    // Minuteur
    // -------------------------------------------------------------------------
    private var countDownTimer: android.os.CountDownTimer? = null
    private var tempsRestantMs: Long = 0L
    private var minuteurEnPause: Boolean = false

    // -------------------------------------------------------------------------
    // Argument de navigation
    // -------------------------------------------------------------------------
    private var seanceId: Long = -1L

    // -------------------------------------------------------------------------
    // Cycle de vie
    // -------------------------------------------------------------------------

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_seance, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Récupération robuste : arguments ou Intent de l'activité parente
        seanceId = arguments?.getLong("seanceId", -1L) ?: -1L
        if (seanceId == -1L) {
            seanceId = requireActivity().intent.getLongExtra("seanceId", -1L)
        }

        if (seanceId == -1L) {
            android.util.Log.e("SeanceFragment", "ERREUR: Impossible de récupérer seanceId")
        }

        lierVues(view)
        configurerBoutons()

        presenter = SeancePresenter(this, requireContext())
        presenter.chargerSeance(seanceId)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        annulerMinuteur()
    }

    // -------------------------------------------------------------------------
    // Initialisation des vues
    // -------------------------------------------------------------------------

    private fun lierVues(view: View) {
        rvListeExercices   = view.findViewById(R.id.rvListeExercices)
        tvTitreSeance      = view.findViewById(R.id.tvTitreSeance)
        tvProgressionTexte = view.findViewById(R.id.tvProgressionTexte)
        progressBarSeance  = view.findViewById(R.id.progressBarSeance)
        tvNomExercice      = view.findViewById(R.id.tvNomExercice)
        tvRepetitions      = view.findViewById(R.id.tvRepetitions)
        layoutMinuteur     = view.findViewById(R.id.layoutMinuteur)
        tvMinuteur         = view.findViewById(R.id.tvMinuteur)
        btnPauseReprendre  = view.findViewById(R.id.btnPauseReprendre)
        btnPrecedent       = view.findViewById(R.id.btnPrecedent)
        btnSuivant         = view.findViewById(R.id.btnSuivant)
        btnTerminer        = view.findViewById(R.id.btnTerminer)
        tvErreur           = view.findViewById(R.id.tvErreur)

        rvListeExercices.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun configurerBoutons() {
        btnPrecedent.setOnClickListener      { presenter.onPrecedentClique() }
        btnSuivant.setOnClickListener        { presenter.onSuivantClique() }
        btnTerminer.setOnClickListener       { presenter.onTerminerClique() }
        btnPauseReprendre.setOnClickListener { basculerMinuteur() }
    }

    // -------------------------------------------------------------------------
    // SeanceContract.View
    // -------------------------------------------------------------------------

    override fun afficherNomSeance(nom: String) {
        tvTitreSeance.text = nom
    }

    override fun afficherListeExercices(exercices: List<Exercice>) {
        exerciceAdapter = ExerciceSeanceAdapter(exercices)
        rvListeExercices.adapter = exerciceAdapter
    }

    override fun afficherExercice(exercice: Exercice, indexCourant: Int, total: Int) {
        tvErreur.visibility = View.GONE

        // Progression
        tvProgressionTexte.text = getString(R.string.progression_exercice, indexCourant, total)
        progressBarSeance.progress = ((indexCourant.toFloat() / total) * 100).toInt()

        // Nom de l'exercice
        tvNomExercice.text = exercice.nom

        // Annuler le minuteur précédent avant d'afficher le nouvel exercice
        annulerMinuteur()

        // Affichage selon le type d'exercice — utilise la sealed class TypeExercice
        when (val mesure = exercice.mesureExercice) {
            is TypeExercice.Repetitions -> {
                layoutMinuteur.visibility = View.GONE
                tvRepetitions.visibility  = View.VISIBLE
                tvRepetitions.text = getString(R.string.label_repetitions, mesure.nombre)
            }
            is TypeExercice.Duree -> {
                tvRepetitions.visibility  = View.GONE
                layoutMinuteur.visibility = View.VISIBLE
                demarrerMinuteur(mesure.duree.toMillis())
            }
        }
    }

    override fun setPrecedentActif(actif: Boolean) {
        btnPrecedent.isEnabled = actif
    }

    override fun setSuivantActif(actif: Boolean) {
        btnSuivant.isEnabled = actif
    }

    override fun afficherBoutonTerminer(visible: Boolean) {
        btnTerminer.visibility = if (visible) View.VISIBLE else View.GONE
        btnSuivant.visibility  = if (visible) View.GONE    else View.VISIBLE
    }

    override fun afficherConfirmationFin() {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.titre_seance_terminee))
            .setMessage(getString(R.string.message_seance_terminee))
            .setPositiveButton(getString(R.string.btn_ok)) { _, _ -> quitterSeance() }
            .setCancelable(false)
            .show()
    }

    override fun quitterSeance() {
        requireActivity().finish()
    }

    override fun afficherErreur(message: String) {
        tvErreur.text       = message
        tvErreur.visibility = View.VISIBLE
    }

    // -------------------------------------------------------------------------
    // Minuteur
    // -------------------------------------------------------------------------

    private fun demarrerMinuteur(dureeMs: Long) {
        tempsRestantMs  = dureeMs
        minuteurEnPause = false
        btnPauseReprendre.text = getString(R.string.btn_pause)
        lancerDecompte(dureeMs)
    }

    private fun lancerDecompte(dureeMs: Long) {
        countDownTimer = object : android.os.CountDownTimer(dureeMs, 1000) {
            override fun onTick(millisRestants: Long) {
                tempsRestantMs  = millisRestants
                tvMinuteur.text = formaterTemps(millisRestants)
            }
            override fun onFinish() {
                tvMinuteur.text = getString(R.string.minuteur_zero)
                tempsRestantMs  = 0
            }
        }.start()
    }

    private fun basculerMinuteur() {
        if (minuteurEnPause) {
            minuteurEnPause        = false
            btnPauseReprendre.text = getString(R.string.btn_pause)
            lancerDecompte(tempsRestantMs)
        } else {
            minuteurEnPause        = true
            btnPauseReprendre.text = getString(R.string.btn_reprendre)
            annulerMinuteur(garderTempsRestant = true)
        }
    }

    private fun annulerMinuteur(garderTempsRestant: Boolean = false) {
        countDownTimer?.cancel()
        countDownTimer = null
        if (!garderTempsRestant) tempsRestantMs = 0
    }

    private fun formaterTemps(ms: Long): String {
        val totalSecondes = ms / 1000
        val minutes  = totalSecondes / 60
        val secondes = totalSecondes % 60
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, secondes)
    }
}