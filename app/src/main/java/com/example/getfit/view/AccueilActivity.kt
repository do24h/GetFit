package com.example.getfit.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.getfit.R
import com.example.getfit.model.repository.UtilisateurRepository

class AccueilActivity : AppCompatActivity() {
    
    private lateinit var repository: UtilisateurRepository
    private var currentUserId: Long = -1L

    private lateinit var btnMesProgrammes: Button
    private lateinit var btnCreerProgramme: Button
    private lateinit var btnMonProfil: Button
    private lateinit var btnCreerProfil: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_accueil)
        
        repository = UtilisateurRepository(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnMesProgrammes = findViewById(R.id.btnMesProgrammes)
        btnCreerProgramme = findViewById(R.id.btnCreerProgramme)
        btnMonProfil = findViewById(R.id.btnMonProfil)
        btnCreerProfil = findViewById(R.id.btnCreerProfil)

        btnMesProgrammes.setOnClickListener {
            val intent = Intent(this, ListeProgrammesActivity::class.java)
            intent.putExtra("utilisateur_id", currentUserId)
            startActivity(intent)
        }

        btnCreerProgramme.setOnClickListener {
            val intent = Intent(this, CreationProgrammeActivity::class.java)
            intent.putExtra("utilisateur_id", currentUserId)
            startActivity(intent)
        }

        btnMonProfil.setOnClickListener {
            val intent = Intent(this, AfficherProfileActivity::class.java)
            intent.putExtra("utilisateur_id", currentUserId)
            startActivity(intent)
        }

        btnCreerProfil.setOnClickListener {
            val intent = Intent(this, NouveauProfileActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        verifierProfil()
    }

    private fun verifierProfil() {
        val utilisateurs = repository.getAllUtilisateurs()
        if (utilisateurs.isEmpty()) {
            // Pas de profil : afficher uniquement le bouton de création
            btnMesProgrammes.visibility = View.GONE
            btnCreerProgramme.visibility = View.GONE
            btnMonProfil.visibility = View.GONE
            btnCreerProfil.visibility = View.VISIBLE
            currentUserId = -1L
        } else {
            // Profil existant : afficher les autres boutons
            btnMesProgrammes.visibility = View.VISIBLE
            btnCreerProgramme.visibility = View.VISIBLE
            btnMonProfil.visibility = View.VISIBLE
            btnCreerProfil.visibility = View.GONE
            
            // On prend le premier utilisateur par défaut pour l'instant
            currentUserId = utilisateurs.first().id
        }
    }
}
