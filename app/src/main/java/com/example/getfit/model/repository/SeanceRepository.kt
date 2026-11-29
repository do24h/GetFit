package com.example.getfit.model.repository

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.getfit.database.GetFitDbHelper
import com.example.getfit.model.entity.Seance
import com.example.getfit.model.enum.Niveau
import java.time.LocalDate
/**
 * Repository qui gère les opérations liées aux séances dans la base SQLite.
 */
class SeanceRepository(context: Context) {

    private val helper = GetFitDbHelper(context)
    /**
     * Insère une séance dans la base de données.
     */
    fun insertSeance(seance: Seance): Long {
        val db = helper.writableDatabase

        val values = ContentValues().apply {
            put("programme_id", seance.programmeId)
            put("nom", seance.nom)
            put("date", seance.date.toString())
            put("niveau", seance.niveau.name)
            put("duree_estimee", seance.dureeEstimee)
            put("type", seance.type)
            put("complete", if (seance.complete) 1 else 0)
        }

        return db.insert("seance", null, values)
    }
    /**
     * Récupère une séance par son ID.
     */
    fun getById(id: Long): Seance? {
        val db = helper.readableDatabase
        val cursor = db.query(
            "seance",
            null,
            "id = ?",
            arrayOf(id.toString()),
            null, null, null
        )

        cursor.use {
            return if (it.moveToFirst()) cursorToSeance(it) else null
        }
    }

    /**
     * Récupère toutes les séances d’un programme.
     */
    fun getByProgrammeId(programmeId: Long): List<Seance> {
        val db = helper.readableDatabase
        val list = mutableListOf<Seance>()

        val cursor = db.query(
            "seance",
            null,
            "programme_id = ?",
            arrayOf(programmeId.toString()),
            null,
            null,
            "date ASC"
        )

        cursor.use {
            while (it.moveToNext()) {
                list.add(cursorToSeance(it))
            }
        }

        return list
    }
    /**
     * Marque une séance comme complétée.
     */
    fun markComplete(seanceId: Long): Boolean {
        val db = helper.writableDatabase

        val values = ContentValues().apply {
            put("complete", 1)
        }

        val rows = db.update(
            "seance",
            values,
            "id = ?",
            arrayOf(seanceId.toString())
        )
        return rows > 0
    }
    /**
     * Récupère le nombre de séances complétées pour un programme.
     */
    fun getProgression(programmeId: Long): Pair<Int, Int> {
        val db = helper.readableDatabase
        var total = 0
        var completes = 0

        val cursor = db.query(
            "seance",
            arrayOf("complete"),
            "programme_id = ?",
            arrayOf(programmeId.toString()),
            null, null, null
        )

        cursor.use {
            total = it.count
            while (it.moveToNext()) {
                if (it.getInt(0) == 1) completes++
            }
        }
        return Pair(completes, total)
    }

    /**
     * Convertit une ligne SQLite en objet Seance.
     */
    private fun cursorToSeance(cursor: Cursor): Seance {
        return Seance(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
            programmeId = cursor.getLong(cursor.getColumnIndexOrThrow("programme_id")),
            nom = cursor.getString(cursor.getColumnIndexOrThrow("nom")),
            date = LocalDate.parse(cursor.getString(cursor.getColumnIndexOrThrow("date"))),
            niveau = Niveau.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("niveau"))),
            dureeEstimee = cursor.getInt(cursor.getColumnIndexOrThrow("duree_estimee")),
            type = cursor.getString(cursor.getColumnIndexOrThrow("type")),
            complete = cursor.getInt(cursor.getColumnIndexOrThrow("complete")) == 1
        )
    }
}