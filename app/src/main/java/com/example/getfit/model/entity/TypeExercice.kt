package com.example.getfit.model.entity

import java.time.Duration

// Cette sealed class permet d'isoler les exercices qui se mesurent en reps et ceux qui se
// mesurent en temps
sealed class TypeExercice {
    data class Repetitions(val nombre: Int) : TypeExercice()
    data class Duree(val duree: Duration) : TypeExercice()
}