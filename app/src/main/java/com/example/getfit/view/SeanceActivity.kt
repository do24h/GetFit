package com.example.getfit.view

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import com.example.getfit.R

class SeanceActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_seance)

        val seanceId = intent.getLongExtra("seanceId", -1L)
        
        if (seanceId == -1L) {
            android.util.Log.e("SeanceActivity", "ERREUR: seanceId manquant dans l'Intent")
        }

        // Récupérer le NavHostFragment
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        // Configurer les arguments pour le graphe de navigation
        val bundle = Bundle().apply {
            putLong("seanceId", seanceId)
        }
        
        // On définit le graphe explicitement avec les arguments de démarrage
        navController.setGraph(R.navigation.nav_graph, bundle)
    }
}
