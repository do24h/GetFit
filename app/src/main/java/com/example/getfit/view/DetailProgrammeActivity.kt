package com.example.getfit.view

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.getfit.R
import com.example.getfit.contract.DetailProgrammeContract
import com.example.getfit.model.entity.Programme
import com.example.getfit.model.entity.Seance
import com.example.getfit.model.presenter.DetailProgrammePresenter
import com.example.getfit.model.repository.ProgrammeRepository
import com.example.getfit.view.adapter.SeanceAdapter
import com.example.getfit.model.repository.SeanceRepository
/*
* écran de détail d'un programme (MVP View)
*  */
class DetailProgrammeActivity : AppCompatActivity(), DetailProgrammeContract.View {
    // UI components

    private lateinit var tvNomProgramme: TextView
    private lateinit var tvInfosProgramme: TextView
    private lateinit var tvProgression: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var recyclerSeances: RecyclerView
    private lateinit var btnDemarrer: Button

    // MVP
    private lateinit var presenter: DetailProgrammeContract.Presenter
    private lateinit var adapter: SeanceAdapter
    private var currentProgrammeId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_programme)
        // Récupération de l'id du programme envoyé par Intent

        currentProgrammeId = intent.getLongExtra("programme_id", -1L)

        tvNomProgramme   = findViewById(R.id.tvNomProgramme)
        tvInfosProgramme = findViewById(R.id.tvInfosProgramme)
        tvProgression    = findViewById(R.id.tvProgression)
        progressBar      = findViewById(R.id.progressBar)
        recyclerSeances  = findViewById(R.id.recyclerSeances)
        btnDemarrer      = findViewById(R.id.btnDemarrer)
        // Adapter RecyclerView (liste des séances)

        adapter = SeanceAdapter(emptyList()) { seanceId ->
            presenter.onSeanceCliquee(seanceId)
        }

        recyclerSeances.layoutManager = LinearLayoutManager(this)
        recyclerSeances.adapter = adapter
        // Initialisation du Presenter (MVP)

        presenter = DetailProgrammePresenter(
            this,
            ProgrammeRepository(this),
            SeanceRepository(this)
        )
        // Bouton pour lancer la prochaine séance

        btnDemarrer.setOnClickListener {
            presenter.onDemarrerSeanceCliquee()
        }

        findViewById<Button>(R.id.btnAjouterSeance).setOnClickListener {
            val intent = Intent(this, CreationSeanceActivity::class.java)
            intent.putExtra("programme_id", currentProgrammeId)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnRetour).setOnClickListener {
            finish()
        }
        // Chargement des données du programme

        presenter.chargerProgramme(currentProgrammeId)
    }

    override fun onResume() {
        super.onResume()
        // Rafraîchir les données quand on revient de la séance ou de la création
        if (currentProgrammeId != -1L) {
            presenter.chargerProgramme(currentProgrammeId)
        }
    }
    // Affiche les infos principales du programme
    override fun afficherDetailProgramme(programme: Programme) {
        tvNomProgramme.text = programme.nom
        tvInfosProgramme.text = programme.niveau.name +
                " " + programme.objectif.name +
                " " + programme.seancesParSemaine + "x/sem" +
                " " + programme.dureeEnSemaines() + " sem."
    }
    // Affiche la liste des séances + progression

    override fun afficherSeances(seances: List<Seance>) {
        // Mise à jour du RecyclerView
        adapter.updateSeances(seances)
        // Calcul progression
        val total     = seances.size
        val completes = seances.count { it.complete }
        val pct       = if (total > 0) (completes * 100) / total else 0
        // Mise à jour UI progression
        progressBar.progress = pct
        tvProgression.text = "Progression : $completes / $total ($pct%)"
    }
    // Navigation vers une séance spécifique
    override fun naviguerVersSeance(seanceId: Long) {
        val intent = Intent(this, SeanceActivity::class.java)
        intent.putExtra("seanceId", seanceId)
        startActivity(intent)
    }
    // Affichage d'erreur simple (Toast)
    override fun afficherErreur(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}