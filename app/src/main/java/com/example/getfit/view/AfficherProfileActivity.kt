package com.example.getfit.view

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.getfit.R
import com.example.getfit.contract.AfficherProfilContract
import com.example.getfit.model.entity.Utilisateur
import com.example.getfit.model.repository.UtilisateurRepository
import com.example.getfit.presenter.AfficherProfilePresenter
import com.example.getfit.presenter.ModifierProfilPresenter
import org.w3c.dom.Text

class AfficherProfileActivity : AppCompatActivity(), AfficherProfilContract.View {

    private lateinit var presenter : AfficherProfilContract.Presenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.page_profile)

        presenter = AfficherProfilePresenter(this, UtilisateurRepository(this))

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val utilisateurId = intent.getLongExtra("utilisateur_id", -1L)
        if (utilisateurId != -1L) {
            val utilisateur : Utilisateur? = presenter.chargerProfil(utilisateurId)
            if(utilisateur != null) {
                afficherProfil(utilisateur)
            }
        }

        //enregistrement des boutons
        val btnNouveauProfile = findViewById<Button>(R.id.btnNouveauProfile)
        btnNouveauProfile.setOnClickListener {
            val intent = Intent(this, NouveauProfileActivity::class.java)
            startActivity(intent)
        }

        val btnChangerProfile = findViewById<Button>(R.id.btnChangerProfile)
        btnChangerProfile.setOnClickListener {
            presenter.afficherListeProfiles()
        }

        val btnModifierProfile = findViewById<Button>(R.id.btnModifierProfile)
        btnModifierProfile.setOnClickListener {
            val intent = Intent(this, ModifierProfilActivity::class.java)
            intent.putExtra("utilisateur_id", utilisateurId)
            startActivity(intent)
        }
        
        val btnSupprimerProfile = findViewById<Button>(R.id.btnSupprimerProfile)
        btnSupprimerProfile.setOnClickListener {
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Confirmer la suppression")
            builder.setMessage("Êtes-vous sûre de vouloir supprimer ce profile ?")
            builder.setPositiveButton("Oui") { dialog, _ ->
                presenter.supprimerProfile(utilisateurId)
                finish()
            }
            builder.setNegativeButton("Non", null)
            builder.show()
        }
        
        val btnRetourAccueil = findViewById<Button>(R.id.btnRetour)
        btnRetourAccueil.setOnClickListener {
            finish()
        }
    }

    override fun afficherProfil(utilisateur: Utilisateur) {
        val prefs = getSharedPreferences("unites_mesure_prefs", Context.MODE_PRIVATE)
        val keyUniteTaille = "${utilisateur.id}_unites_taille"
        val keyUnitePoids = "${utilisateur.id}_unites_poids"

        val username = utilisateur.username
        findViewById<TextView>(R.id.textViewUsername).text = username

        val dateNaissance = utilisateur.dateNaissance
        findViewById<TextView>(R.id.textViewBirthday).text = dateNaissance.toString()

        val sexe = utilisateur.sexe
        findViewById<TextView>(R.id.textViewSexe).text = sexe.toString()

        val taille = utilisateur.taille
        val tailleUnite = prefs.getString(keyUniteTaille, "cm")
        val tailleUnitesString = "$taille $tailleUnite"
        findViewById<TextView>(R.id.textViewTaille).text = tailleUnitesString

        val poids = utilisateur.poids
        val poidsUnites = prefs.getString(keyUnitePoids, "kg")
        val poidsUnitesString = "$poids $poidsUnites"
        findViewById<TextView>(R.id.textViewPoids).text = poidsUnitesString

        val niveauActivite = utilisateur.niveauActivite
        findViewById<TextView>(R.id.textViewNiveauActivite).text = niveauActivite.toString()
    }

    override fun afficherErreur(message: String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Erreur")
        builder.setMessage(message)
        builder.setNeutralButton("Retour à l'accueil") {dialog, _ ->
            finish()
        }
        val alertDialog : AlertDialog = builder.create()
        alertDialog.show()
    }

    override fun afficherListeProfiles(listeProfiles : List<Utilisateur>) {
        val listeUsernames = listeProfiles.map { it.username }.toTypedArray()
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Choisissez un profile")
        builder.setItems(listeUsernames) { _, which ->
            presenter.changerProfile(listeProfiles[which])
        }
        builder.show()

    }
    
}