package com.example.getfit.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.getfit.R
import com.example.getfit.model.entity.Seance
/*
*  affiche la liste des séances
* */
class SeanceAdapter(
    private var seances: List<Seance>,          // données à afficher
    private val onClick: (Long) -> Unit         // action quand on clique sur une séance
) : RecyclerView.Adapter<SeanceAdapter.ViewHolder>() {

    // ViewHolder : contient les éléments UI d'une ligne
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNomSeance: TextView = view.findViewById(R.id.tvNomSeance)
        val tvDate:   TextView = view.findViewById(R.id.tvDate)
        val tvStatut: TextView = view.findViewById(R.id.tvStatut)
    }
    // Crée une nouvelle vue (item_seance.xml)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_seance, parent, false)
        return ViewHolder(v)
    }
    // Remplit une ligne avec les données d'une séance
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val seance = seances[position]
        // Affiche le nom
        holder.tvNomSeance.text = seance.nom
        // Affiche la date
        holder.tvDate.text   = seance.date.toString()
        // Affiche le statut (terminée ou non)
        if (seance.complete) {
            holder.tvStatut.text = "TERMINÉ ✓"
            holder.tvStatut.setTextColor(holder.itemView.context.getColor(android.R.color.holo_green_dark))
            holder.tvStatut.setTypeface(null, android.graphics.Typeface.BOLD)
        } else {
            holder.tvStatut.text = "À FAIRE"
            holder.tvStatut.setTextColor(holder.itemView.context.getColor(android.R.color.darker_gray))
            holder.tvStatut.setTypeface(null, android.graphics.Typeface.NORMAL)
        }
        // Clique sur l’item → ouvre la séance
        holder.itemView.setOnClickListener { onClick(seance.id) }
    }
    // Nombre d’éléments dans la liste
    override fun getItemCount() = seances.size
    // Met à jour la liste des séances affichées
    fun updateSeances(liste: List<Seance>) {
        seances = liste
        notifyDataSetChanged()
    }
}