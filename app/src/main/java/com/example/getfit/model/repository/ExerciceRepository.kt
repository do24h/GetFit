package com.example.getfit.model.repository

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.getfit.database.GetFitDbHelper
import com.example.getfit.model.entity.Exercice
import com.example.getfit.model.entity.TypeExercice
import java.time.Duration

class ExerciceRepository(context: Context) {

    private val helper = GetFitDbHelper(context)

    fun insertExercice(exercice: Exercice): Long {
        val db = helper.writableDatabase
        val values = ContentValues().apply {
            put("seance_id", exercice.seanceId)
            put("nom", exercice.nom)
            put("repetitions", exercice.repetitions)
            put("duree", exercice.duree)
        }
        return db.insert("exercice", null, values)
    }

    fun getBySeanceId(seanceId: Long): List<Exercice> {
        val db = helper.readableDatabase
        val list = mutableListOf<Exercice>()

        val cursor = db.query(
            "exercice",
            null,
            "seance_id = ?",
            arrayOf(seanceId.toString()),
            null,
            null,
            "id ASC"
        )

        cursor.use {
            while (it.moveToNext()) {
                list.add(cursorToExercice(it))
            }
        }
        return list
    }

    private fun cursorToExercice(cursor: Cursor): Exercice {
        val id = cursor.getLong(cursor.getColumnIndexOrThrow("id"))
        val seanceId = cursor.getLong(cursor.getColumnIndexOrThrow("seance_id"))
        val nom = cursor.getString(cursor.getColumnIndexOrThrow("nom"))
        val repetitions = if (cursor.isNull(cursor.getColumnIndexOrThrow("repetitions"))) null else cursor.getInt(cursor.getColumnIndexOrThrow("repetitions"))
        val duree = if (cursor.isNull(cursor.getColumnIndexOrThrow("duree"))) null else cursor.getInt(cursor.getColumnIndexOrThrow("duree"))

        val mesureExercice = if (repetitions != null) {
            TypeExercice.Repetitions(repetitions)
        } else {
            TypeExercice.Duree(Duration.ofSeconds((duree ?: 0).toLong()))
        }

        return Exercice(
            id = id,
            seanceId = seanceId,
            nom = nom,
            mesureExercice = mesureExercice,
            duree = duree,
            repetitions = repetitions
        )
    }
}
