package com.example.getfit.view

import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.getfit.R
import com.example.getfit.contract.ModifierProfilContract
import com.example.getfit.model.entity.Utilisateur
import com.example.getfit.model.enum.NiveauActivite
import com.example.getfit.model.enum.Sexe
import com.example.getfit.model.repository.UtilisateurRepository
import com.example.getfit.presenter.ModifierProfilPresenter

class ModifierProfilActivity :
    AppCompatActivity(),
    ModifierProfilContract.View
{
    private lateinit var presenter : ModifierProfilContract.Presenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.modifier_profile)
        val prefs = getSharedPreferences("unites_mesure_prefs", Context.MODE_PRIVATE)
        presenter = ModifierProfilPresenter(
            this,
            UtilisateurRepository(this),
            prefs
        )
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //Set les valeurs des spinners
        setSpinners()

        val utilisateurId = intent.getLongExtra("utilisateur_id", -1L)
        val utilisateur : Utilisateur? = presenter.chargerProfil(utilisateurId)
        if(utilisateur != null) {
            afficherProfil(utilisateur)
        }

        val btnSauvegarder = findViewById<Button>(R.id.btnSauvegarder)
        btnSauvegarder.setOnClickListener{

            val username = findViewById<EditText>(R.id.textInputUsername).text.toString()

            var date_naissance : String = findViewById<Button>(R.id.btnDatePicker).text.toString()

            val checkedSexeId = findViewById<RadioGroup>(R.id.sexeRadioGroup).checkedRadioButtonId
            val sexe = when (checkedSexeId) {
                R.id.radioBtnHomme -> Sexe.HOMME
                R.id.radioBtnFemme -> Sexe.FEMME
                R.id.radioBtnAutre -> Sexe.AUTRE
                else -> Sexe.HOMME
            }

            val taille = findViewById<EditText>(R.id.nbrInputTaille).text.toString()
            val uniteTaille = findViewById<Spinner>(R.id.spinnerTaille).selectedItem.toString()

            val poids = findViewById<EditText>(R.id.nbrInputPoids).text.toString()
            val unitePoids = findViewById<Spinner>(R.id.spinnerPoids).selectedItem.toString()

            var niveau_activite : NiveauActivite = findViewById<Spinner>(R.id.spinnerActivite).selectedItem as NiveauActivite

            presenter.onSauvegarderProfilClique(
                utilisateurId,
                username,
                date_naissance,
                sexe,
                taille,
                uniteTaille,
                poids,
                unitePoids,
                niveau_activite
            )
        }

        findViewById<Button>(R.id.btnRetour).setOnClickListener {
            finish()
        }
    }

    override fun afficherProfil(utilisateur: Utilisateur) {

        val prefs = getSharedPreferences("unites_mesure_prefs", Context.MODE_PRIVATE)

        val username = utilisateur.username
        findViewById<EditText>(R.id.textInputUsername).setText(username)

        val dateNaissance = utilisateur.dateNaissance
        findViewById<Button>(R.id.btnDatePicker).text = dateNaissance.toString()

        var sexe = utilisateur.sexe
        val radioGroupSexe = findViewById<RadioGroup>(R.id.sexeRadioGroup)
        when(sexe) {
            Sexe.HOMME -> radioGroupSexe.check(R.id.radioBtnHomme)
            Sexe.FEMME -> radioGroupSexe.check(R.id.radioBtnFemme)
            Sexe.AUTRE -> radioGroupSexe.check(R.id.radioBtnAutre)
        }
        radioGroupSexe.setOnCheckedChangeListener { _, checked ->
            sexe = when (checked) {
                R.id.radioBtnHomme -> Sexe.HOMME
                R.id.radioBtnFemme -> Sexe.FEMME
                R.id.radioBtnAutre -> Sexe.AUTRE
                else -> Sexe.HOMME
            }
        }

        val taille = utilisateur.taille
        findViewById<EditText>(R.id.nbrInputTaille).setText(taille.toString())
        val keyTailleUnites = "${utilisateur.id}_unites_taille"
        val tailleUnites = prefs.getString(keyTailleUnites, "cm")
        val spinnerTaille : Spinner = findViewById(R.id.spinnerTaille)
        when (tailleUnites) {
            "cm" -> spinnerTaille.setSelection(0)
            "in" -> spinnerTaille.setSelection(1)
        }

        val poids = utilisateur.poids
        findViewById<EditText>(R.id.nbrInputPoids).setText(poids.toString())
        val keyPoidsUnites = "${utilisateur.id}_unites_taille"
        val poidsUnites = prefs.getString(keyPoidsUnites, "kg")
        val spinnerPoids : Spinner = findViewById(R.id.spinnerPoids)
        when (poidsUnites) {
            "kg" -> spinnerPoids.setSelection(0)
            "lb" -> spinnerPoids.setSelection(1)
        }

        val niveauActivite = utilisateur.niveauActivite
        val spinnerNiveauActivite : Spinner = findViewById(R.id.spinnerActivite)
        when (niveauActivite) {
            NiveauActivite.SEDENTAIRE -> spinnerNiveauActivite.setSelection(0)
            NiveauActivite.LEGEREMENT_ACTIF -> spinnerNiveauActivite.setSelection(1)
            NiveauActivite.MODEREMENT_ACTIF -> spinnerNiveauActivite.setSelection(2)
            NiveauActivite.TRES_ACTIF -> spinnerNiveauActivite.setSelection(3)
        }
    }

    fun setSpinners() {
        //Spinner avec les unités de mesure de la taille
        val spinnerTaille : Spinner = findViewById(R.id.spinnerTaille)
        val unitesTaille = arrayOf("cm", "in")
        val adapterTaille = ArrayAdapter(this, android.R.layout.simple_spinner_item, unitesTaille)
        adapterTaille.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerTaille.adapter = adapterTaille

        //Spinner avec les unités de mesure du poids
        val spinnerPoids : Spinner = findViewById(R.id.spinnerPoids)
        val unitesPoids = arrayOf("kg", "lb")
        val adapterPoids = ArrayAdapter(this, android.R.layout.simple_spinner_item, unitesPoids)
        adapterPoids.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerPoids.adapter = adapterPoids

        //Spinner avec les niveaux d'activité
        val spinnerNiveauActivite : Spinner = findViewById(R.id.spinnerActivite)
        val adapterNiveauActivite = ArrayAdapter(this, android.R.layout.simple_spinner_item,
            NiveauActivite.entries.toTypedArray()
        )
        adapterNiveauActivite.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerNiveauActivite.adapter = adapterNiveauActivite
    }

    override fun afficherErreurChamp(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun afficherErreur(message: String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Erreur")
        builder.setMessage(message)
        builder.setNeutralButton("Retour à l'accueil") {dialog, _ ->
            // TODO: retour à la page d'accueil
        }
        val alertDialog : AlertDialog = builder.create()
        alertDialog.show()
    }

    override fun afficherSucces(message : String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Succès")
        builder.setMessage(message)
        builder.setNeutralButton("Retour à l'accueil") {dialog, _ ->
            // TODO: retour à la page d'accueil
        }
        val alertDialog : AlertDialog = builder.create()
        alertDialog.show()
    }
}