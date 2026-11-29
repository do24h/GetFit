package com.example.getfit.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.getfit.R
import com.example.getfit.model.repository.ProgrammeRepository

class ListeProgrammesActivity : AppCompatActivity() {

    private lateinit var rvProgrammes: RecyclerView
    private lateinit var tvVide: TextView
    private lateinit var adapter: ProgrammeAdapter
    private lateinit var repository: ProgrammeRepository
    private var utilisateurId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_liste_programmes)

        utilisateurId = intent.getLongExtra("utilisateur_id", -1L)
        repository = ProgrammeRepository(this)

        rvProgrammes = findViewById(R.id.rvProgrammes)
        tvVide = findViewById(R.id.tvVide)

        rvProgrammes.layoutManager = LinearLayoutManager(this)
        
        adapter = ProgrammeAdapter(emptyList()) { programme ->
            val intent = Intent(this, DetailProgrammeActivity::class.java)
            intent.putExtra("programme_id", programme.id)
            startActivity(intent)
        }
        rvProgrammes.adapter = adapter

        findViewById<View>(R.id.fabAddProgramme).setOnClickListener {
            val intent = Intent(this, CreationProgrammeActivity::class.java)
            intent.putExtra("utilisateur_id", utilisateurId)
            startActivity(intent)
        }

        findViewById<View>(R.id.btnRetour).setOnClickListener {
            finish()
        }

        chargerProgrammes()
    }

    override fun onResume() {
        super.onResume()
        chargerProgrammes()
    }

    private fun chargerProgrammes() {
        val list = repository.getByUtilisateurId(utilisateurId)
        if (list.isEmpty()) {
            tvVide.visibility = View.VISIBLE
            rvProgrammes.visibility = View.GONE
        } else {
            tvVide.visibility = View.GONE
            rvProgrammes.visibility = View.VISIBLE
            adapter.updateList(list)
        }
    }
}