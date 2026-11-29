package com.example.getfit.model.repository

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.getfit.database.GetFitDbHelper
import com.example.getfit.model.entity.Programme
import com.example.getfit.model.enum.Niveau
import com.example.getfit.model.enum.Objectif
import java.time.LocalDate

/**
 * Repository qui gère l'accès aux données "Programme" dans la base SQLite.
 */
class ProgrammeRepository(context: Context) {

    private val helper = GetFitDbHelper(context)

    /**
     * Insère un programme dans la base de données.
     * @return l'id du programme créé
     */
    fun insertProgramme(programme: Programme): Long {
        val db = helper.writableDatabase

        val values = ContentValues().apply {
            put("nom", programme.nom)
            put("niveau", programme.niveau.name)
            put("objectif", programme.objectif.name)
            put("date_fin", programme.dateFin.toString())
            put("date_creation", programme.dateCreation.toString())
            put("seances_par_semaine", programme.seancesParSemaine)
            put("utilisateur_id", programme.utilisateurId)
        }

        return db.insert("programme", null, values)
    }
    /**
     * Récupère tous les programmes d’un utilisateur.
     */

    fun getByUtilisateurId(userId: Long): List<Programme> {
        val db = helper.readableDatabase
        val list = mutableListOf<Programme>()

        val cursor = db.query(
            "programme",
            null,
            "utilisateur_id = ?",
            arrayOf(userId.toString()),
            null,
            null,
            "id DESC"
        )

        cursor.use {
            while (it.moveToNext()) {
                list.add(cursorToProgramme(it))
            }
        }

        return list
    }
    /**
     * Récupère un programme par son ID.
     */
    fun getById(id: Long): Programme? {
        val db = helper.readableDatabase

        val cursor = db.query(
            "programme",
            null,
            "id = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )

        cursor.use {
            return if (it.moveToFirst()) cursorToProgramme(it) else null
        }
    }
    /**
     * Convertit une ligne de la base de données en objet Programme.
     */
    private fun cursorToProgramme(cursor: Cursor): Programme {
        return Programme(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
            nom = cursor.getString(cursor.getColumnIndexOrThrow("nom")),
            niveau = Niveau.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("niveau"))),
            objectif = Objectif.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("objectif"))),
            dateFin = LocalDate.parse(cursor.getString(cursor.getColumnIndexOrThrow("date_fin"))),
            dateCreation = LocalDate.parse(cursor.getString(cursor.getColumnIndexOrThrow("date_creation"))),
            seancesParSemaine = cursor.getInt(cursor.getColumnIndexOrThrow("seances_par_semaine")),
            utilisateurId = cursor.getLong(cursor.getColumnIndexOrThrow("utilisateur_id"))
        )
    }
}
