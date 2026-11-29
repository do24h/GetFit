package com.example.getfit.view

import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.getfit.R
import com.example.getfit.contract.NouveauProfilContract
import com.example.getfit.model.enum.NiveauActivite
import com.example.getfit.model.enum.Sexe
import com.example.getfit.model.repository.UtilisateurRepository
import com.example.getfit.presenter.NouveauProfilPresenter
import java.text.SimpleDateFormat
import java.time.LocalDate

class NouveauProfileActivity :
    AppCompatActivity(),
    NouveauProfilContract.View
{
    private lateinit var presenter : NouveauProfilContract.Presenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.nouveau_profile)
        val prefs = getSharedPreferences("unites_mesure_prefs", Context.MODE_PRIVATE)
        presenter = NouveauProfilPresenter(
            this,
            UtilisateurRepository(this),
            prefs
        )
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //Bouton pour sélectionner la date
        val btnDatePicker = findViewById<Button>(R.id.btnDatePicker)
        btnDatePicker.setOnClickListener {
            val newFragment = DatePickerFragment()
            newFragment.show(supportFragmentManager, "datePicker")
            supportFragmentManager.setFragmentResultListener("dateSelectionnee", this) { _, bundle ->
                val dateStr = bundle.getString("date_naissance") ?: ""
                btnDatePicker.tag = dateStr // Stocke la date brute "yyyy-MM-dd"
                
                // Formater l'affichage pour l'utilisateur
                val parts = dateStr.split("-")
                if (parts.size == 3) {
                    val displayDate = "${parts[2]}/${parts[1]}/${parts[0]}"
                    btnDatePicker.text = displayDate
                }
            }
        }

        //Changer la valeur du sexe selon l'option sélectionnée dans le radio group
        var sexe : Sexe = Sexe.HOMME
        val sexeRadioGroup = findViewById<RadioGroup>(R.id.sexeRadioGroup)
        sexeRadioGroup.setOnCheckedChangeListener { _, checked ->
            sexe = when (checked) {
                R.id.radioBtnHomme -> Sexe.HOMME
                R.id.radioBtnFemme -> Sexe.FEMME
                R.id.radioBtnAutre -> Sexe.AUTRE
                else -> Sexe.HOMME
            }
        }

        //Populer les spinners de taille, poids, et niveau d'activité
        setSpinners()

        val btnSauvegarder = findViewById<Button>(R.id.btnSauvegarder)
        btnSauvegarder.setOnClickListener{

            val username = findViewById<EditText>(R.id.textInputUsername).text.toString()

            val date_naissance : String = findViewById<Button>(R.id.btnDatePicker).tag?.toString() ?: ""

            val checkedSexeId = sexeRadioGroup.checkedRadioButtonId
            val finalSexe = when (checkedSexeId) {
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
                username,
                date_naissance,
                finalSexe,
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

    override fun afficherErreurChamp(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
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

    override fun afficherSucces(message : String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Succès")
        builder.setMessage(message)
        builder.setNeutralButton("Retour à l'accueil") {dialog, _ ->
            finish()
        }
        val alertDialog : AlertDialog = builder.create()
        alertDialog.show()
    }
}