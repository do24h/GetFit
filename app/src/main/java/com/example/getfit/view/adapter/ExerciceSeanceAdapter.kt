package com.example.getfit.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.getfit.R
import com.example.getfit.model.entity.Exercice
import com.example.getfit.model.entity.TypeExercice

class ExerciceSeanceAdapter(
    private var exercices: List<Exercice>
) : RecyclerView.Adapter<ExerciceSeanceAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNom: TextView = view.findViewById(R.id.tvNomExerciceItem)
        val tvMesure: TextView = view.findViewById(R.id.tvMesureExerciceItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_exercice_seance, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val exercice = exercices[position]
        holder.tvNom.text = exercice.nom
        
        holder.tvMesure.text = when (val mesure = exercice.mesureExercice) {
            is TypeExercice.Repetitions -> "${mesure.nombre} reps"
            is TypeExercice.Duree -> "${mesure.duree.seconds}s"
        }
    }

    override fun getItemCount() = exercices.size

    fun updateExercices(newList: List<Exercice>) {
        exercices = newList
        notifyDataSetChanged()
    }
}
