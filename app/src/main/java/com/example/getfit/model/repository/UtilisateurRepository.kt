package com.example.getfit.model.repository

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteException
import com.example.getfit.database.GetFitDbHelper
import com.example.getfit.model.entity.Utilisateur
import com.example.getfit.model.enum.NiveauActivite
import com.example.getfit.model.enum.Sexe
import java.time.LocalDate

class UtilisateurRepository(context: Context) {

    private val helper = GetFitDbHelper(context)

    fun insertUtilisateur(utilisateur: Utilisateur): Result<Long> {
        val db = helper.writableDatabase

        val valeurs = ContentValues().apply {
            put("username", utilisateur.username)
            put("date_naissance", utilisateur.dateNaissance.toString())
            put("sexe", utilisateur.sexe.name)
            put("taille", utilisateur.taille)
            put("poids", utilisateur.poids)
            put("niveau_activite", utilisateur.niveauActivite.name)
        }
        return try {
            val id = db.insert("utilisateur", null, valeurs)
            if (id == -1L) {
                Result.failure(Exception("La création du compte a échoué. Veuillez réessayer."))
            } else {
                Result.success(id)
            }
        } catch (e : SQLiteException) {
            Result.failure(e)
        }
    }

    fun getAllUtilisateurs(): List<Utilisateur> {
        val db = helper.readableDatabase
        val utilisateurs = mutableListOf<Utilisateur>()

        val cursor = db.query(
            "utilisateur",
            null,
            null,
            null,
            null,
            null,
            "id ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                utilisateurs.add(cursorToUtilisateur(it))
            }
        }
        return utilisateurs
    }

    fun findUtilisateurById(id: Long): Utilisateur? {
        val db = helper.readableDatabase
        val utilisateur: Utilisateur?
        val cursor = db.query(
            "utilisateur",
            null,
            "id = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )
        cursor.use {
            utilisateur = if (it.moveToFirst()) cursorToUtilisateur(it) else null
        }
        return utilisateur
    }

    fun updateUtilisateur(updatedUtilisateur: Utilisateur, utilisateurId : Long): Result<Int> {
        val db = helper.writableDatabase
        val valeurs = ContentValues().apply {
            put("username", updatedUtilisateur.username)
            put("date_naissance", updatedUtilisateur.dateNaissance.toString())
            put("sexe", updatedUtilisateur.sexe.name)
            put("taille", updatedUtilisateur.taille)
            put("poids", updatedUtilisateur.poids)
            put("niveau_activite", updatedUtilisateur.niveauActivite.name)
        }
        return try {
            val id = db.update(
                "utilisateur",
                valeurs,
                "id = ?",
                arrayOf(utilisateurId.toString())
            )
            if (id == -1) {
                Result.failure(Exception("La création du compte a échoué. Veuillez réessayer."))
            } else {
                Result.success(id)
            }
        } catch (e : SQLiteException) {
            Result.failure(e)
        }
    }

    fun deleteUtilisateurById(id: Long): Int {
        val db = helper.writableDatabase
        return db.delete(
            "utilisateur",
            "id = ?",
            arrayOf(id.toString())
        )
    }

    private fun cursorToUtilisateur(cursor: Cursor): Utilisateur {
        return Utilisateur(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
            username = cursor.getString(cursor.getColumnIndexOrThrow("username")),
            dateNaissance = LocalDate.parse(
                cursor.getString(cursor.getColumnIndexOrThrow("date_naissance"))
            ),
            sexe = Sexe.valueOf(
                cursor.getString((cursor.getColumnIndexOrThrow("sexe")))
            ),
            taille = cursor.getDouble(cursor.getColumnIndexOrThrow("taille")),
            poids = cursor.getDouble(cursor.getColumnIndexOrThrow("poids")),
            niveauActivite = NiveauActivite.valueOf(
                cursor.getString(cursor.getColumnIndexOrThrow("niveau_activite"))
            )
        )
    }
}
