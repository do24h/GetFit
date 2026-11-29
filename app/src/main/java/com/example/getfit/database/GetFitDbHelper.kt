package com.example.getfit.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class GetFitDbHelper(context: Context) : SQLiteOpenHelper(
    context, DATABASE_NAME, null, DATABASE_VERSION
){
    companion object {
        private const val DATABASE_NAME = "getfit.db"
        private const val DATABASE_VERSION = 8
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE utilisateur (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL,
                date_naissance TEXT NOT NULL,
                sexe TEXT NOT NULL,
                taille REAL NOT NULL,
                poids REAL NOT NULL,
                niveau_activite TEXT NOT NULL
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE programme (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom TEXT NOT NULL,
                niveau TEXT NOT NULL,
                objectif TEXT NOT NULL,
                date_fin TEXT NOT NULL,
                date_creation TEXT NOT NULL,
                seances_par_semaine INTEGER NOT NULL,
                utilisateur_id INTEGER NOT NULL,
                FOREIGN KEY (utilisateur_id)
                    REFERENCES utilisateur(id)
                    ON DELETE CASCADE
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE seance (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                programme_id INTEGER NOT NULL,
                nom TEXT NOT NULL,
                date TEXT NOT NULL,
                niveau TEXT NOT NULL,
                duree_estimee INTEGER NOT NULL,
                type TEXT NOT NULL,
                complete INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY (programme_id)
                    REFERENCES programme(id)
                    ON DELETE CASCADE
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE exercice (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                seance_id INTEGER NOT NULL,
                nom TEXT NOT NULL,
                repetitions INTEGER,
                duree INTEGER,
                FOREIGN KEY (seance_id)
                    REFERENCES seance(id)
                    ON DELETE CASCADE
            )
        """.trimIndent())
    }

    // Version générique de recréation de la db puisqu'il n'y a pas
    // d'upgrade disponible donc pas de migration
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS exercice")
        db.execSQL("DROP TABLE IF EXISTS seance")
        db.execSQL("DROP TABLE IF EXISTS programme")
        db.execSQL("DROP TABLE IF EXISTS utilisateur")
        onCreate(db)
    }

    // Permet de laisser la responsabilité de gérer les cascades de FK
    // à SQLite plutôt que de devoir les implémenter dans les repos
    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        db.execSQL("PRAGMA foreign_keys = ON")
    }
}