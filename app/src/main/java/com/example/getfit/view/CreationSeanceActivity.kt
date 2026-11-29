package com.example.getfit.view

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.getfit.R
import com.example.getfit.model.entity.Seance
import com.example.getfit.model.enum.Niveau
import com.example.getfit.model.repository.SeanceRepository
import java.time.LocalDate

class CreationSeanceActivity : AppCompatActivity() {

    private var programmeId: Long = -1L
    private lateinit var seanceRepository: SeanceRepository
    
    private lateinit var etNomSeance: EditText
    private lateinit var btnDatePicker: Button
    private lateinit var spinnerNiveau: Spinner
    private lateinit var etDureeEstimee: EditText
    private lateinit var etTypeSeance: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_creation_seance)

        programmeId = intent.getLongExtra("programme_id", -1L)
        seanceRepository = SeanceRepository(this)
        
        etNomSeance = findViewById(R.id.etNomSeance)
        btnDatePicker = findViewById(R.id.btnDatePickerSeance)
        spinnerNiveau = findViewById(R.id.spinnerNiveauSeance)
        etDureeEstimee = findViewById(R.id.etDureeEstimee)
        etTypeSeance = findViewById(R.id.etTypeSeance)

        // Configurer le spinner de niveau
        spinnerNiveau.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            Niveau.values().map { it.name }
        )

        btnDatePicker.setOnClickListener {
            val newFragment = DatePickerFragment()
            newFragment.show(supportFragmentManager, "datePicker")
            supportFragmentManager.setFragmentResultListener("dateSelectionnee", this) { _, bundle ->
                val dateStr = bundle.getString("date_naissance") ?: ""
                btnDatePicker.tag = dateStr
                val parts = dateStr.split("-")
                if (parts.size == 3) {
                    btnDatePicker.text = "${parts[2]}/${parts[1]}/${parts[0]}"
                }
            }
        }

        findViewById<Button>(R.id.btnEnregistrerSeance).setOnClickListener {
            val nom = etNomSeance.text.toString()
            val dateStr = btnDatePicker.tag?.toString()
            val niveau = Niveau.values()[spinnerNiveau.selectedItemPosition]
            val dureeStr = etDureeEstimee.text.toString()
            val type = etTypeSeance.text.toString()

            if (nom.isBlank() || dateStr == null || dureeStr.isBlank() || type.isBlank()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                val date = LocalDate.parse(dateStr)
                val duree = dureeStr.toInt()
                
                val nouvelleSeance = Seance(
                    id = 0,
                    programmeId = programmeId,
                    nom = nom,
                    date = date,
                    niveau = niveau,
                    dureeEstimee = duree,
                    type = type,
                    complete = false
                )
                
                val id = seanceRepository.insertSeance(nouvelleSeance)
                if (id != -1L) {
                    Toast.makeText(this, "Séance ajoutée !", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Erreur lors de l'ajout", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Erreur dans les données", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnRetour).setOnClickListener {
            finish()
        }
    }
}
