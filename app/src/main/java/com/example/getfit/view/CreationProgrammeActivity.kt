package com.example.getfit.view

import com.example.getfit.model.presenter.CreationProgrammePresenter
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.getfit.R
import com.example.getfit.contract.CreationProgrammeContract
import com.example.getfit.model.enum.Niveau
import com.example.getfit.model.enum.Objectif
import com.example.getfit.model.repository.ProgrammeRepository
import com.example.getfit.model.repository.SeanceRepository
import com.example.getfit.model.repository.ExerciceRepository
import java.time.LocalDate
/**
 * Écran de création d’un programme.
 * Rôle :
 * - récupérer les données du formulaire
 * - appeler le Presenter
 * - afficher les erreurs / succès
 */
class CreationProgrammeActivity : AppCompatActivity(), CreationProgrammeContract.View {

    private lateinit var etNom: EditText
    private lateinit var spinnerNiveau: Spinner
    private lateinit var spinnerObjectif: Spinner
    private lateinit var etDateFin: EditText
    private lateinit var etSeances: EditText
    private lateinit var btnGenerer: Button
    private lateinit var progressBar: ProgressBar

    private lateinit var presenter: CreationProgrammeContract.Presenter
    private var utilisateurId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_creation_programme)
        // ID utilisateur envoyé depuis l’accueil
        utilisateurId = intent.getLongExtra("utilisateur_id", -1L)
        // Liaison UI
        etNom           = findViewById(R.id.etNom)
        spinnerNiveau   = findViewById(R.id.spinnerNiveau)
        spinnerObjectif = findViewById(R.id.spinnerObjectif)
        etDateFin       = findViewById(R.id.etDateFin)
        etSeances       = findViewById(R.id.etSeances)
        btnGenerer      = findViewById(R.id.btnGenerer)
        progressBar     = findViewById(R.id.progressBar)
        // Remplissage des spinners
        spinnerNiveau.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            Niveau.values().map { it.name }
        )
        spinnerObjectif.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            Objectif.values().map { it.name }
        )

        presenter = CreationProgrammePresenter(
            this,
            ProgrammeRepository(this),
            SeanceRepository(this),
            ExerciceRepository(this)
        )

        btnGenerer.setOnClickListener {

            val nom = etNom.text.toString()
            val niveau = Niveau.values()[spinnerNiveau.selectedItemPosition]
            val objectif = Objectif.values()[spinnerObjectif.selectedItemPosition]
            val dateFinStr = etDateFin.text.toString()
            val seancesStr = etSeances.text.toString()

            val dateFin = try {
                LocalDate.parse(dateFinStr)
            } catch (e: Exception) {
                etDateFin.error = "Format invalide YYYY-MM-DD"
                return@setOnClickListener
            }

            val seances = seancesStr.toIntOrNull()
            if (seances == null) {
                etSeances.error = "Nombre invalide"
                return@setOnClickListener
            }

            presenter.genererProgramme(
                nom,
                niveau,
                objectif,
                dateFin,
                seances,
                utilisateurId
            )
        }

        findViewById<Button>(R.id.btnRetour).setOnClickListener {
            finish()
        }
    }
//==== VIEW =====
    override fun afficherErreurChamp(champ: String, message: String) {
        when (champ) {
            "nom"     -> etNom.error = message
            "dateFin" -> etDateFin.error = message
            "seances" -> etSeances.error = message
        }
    }

    override fun afficherSucces(nomProgramme: String) {
        AlertDialog.Builder(this)
            .setTitle("Programme créé")
            .setMessage("Votre programme \"$nomProgramme\" a été généré avec succès !")
            .setPositiveButton("OK") { _, _ ->
                naviguerVersAccueil()
            }
            .setCancelable(false)
            .show()
    }

    override fun naviguerVersAccueil() {
        val intent = Intent(this, ListeProgrammesActivity::class.java)
        intent.putExtra("utilisateur_id", utilisateurId)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
        finish()
    }

    override fun afficherChargement(visible: Boolean) {
        progressBar.visibility = if (visible) View.VISIBLE else View.GONE
        btnGenerer.isEnabled   = !visible
    }

    override fun afficherErreur(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}