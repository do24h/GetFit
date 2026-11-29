package com.example.getfit.model.service

import java.time.Duration

// Fonction d'extension de la classe Duration afin d'avoir accès à un affichage uniforme
fun Duration.formatAffichage(): String {
    val totalSecondes = seconds
    val heures = totalSecondes / 3600
    val minutes = (totalSecondes % 3600) / 60
    val secondes = totalSecondes % 60

    return when {
        heures > 0 && minutes > 0  -> "${heures}h ${minutes}min"
        heures > 0                 -> "${heures}h"
        minutes > 0 && secondes > 0 -> "${minutes}min ${secondes}s"
        minutes > 0                -> "${minutes}min"
        else                       -> "${secondes}s"
    }
}