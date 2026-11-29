package com.example.getfit.view

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.getfit.R
import com.example.getfit.model.entity.Programme
import com.example.getfit.model.repository.SeanceRepository
import java.time.format.DateTimeFormatter

class ProgrammeAdapter(
    private var programmes: List<Programme>,
    private val onClick: (Programme) -> Unit
) : RecyclerView.Adapter<ProgrammeAdapter.ProgrammeViewHolder>() {

    private val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private var seanceRepository: SeanceRepository? = null

    class ProgrammeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNom: TextView = view.findViewById(R.id.tvNomProgramme)
        val tvInfos: TextView = view.findViewById(R.id.tvInfos)
        val tvDates: TextView = view.findViewById(R.id.tvDates)
        val pbProgression: ProgressBar = view.findViewById(R.id.pbProgressionProgramme)
        val tvPct: TextView = view.findViewById(R.id.tvPctProgramme)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProgrammeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_programme, parent, false)
        return ProgrammeViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProgrammeViewHolder, position: Int) {
        val prog = programmes[position]
        holder.tvNom.text = prog.nom
        holder.tvInfos.text = "${prog.objectif} • ${prog.niveau} (${prog.seancesParSemaine} s/sem)"
        holder.tvDates.text = "Du ${prog.dateCreation.format(formatter)} au ${prog.dateFin.format(formatter)}"
        
        // Calcul et affichage de la progression
        if (seanceRepository == null) {
            seanceRepository = SeanceRepository(holder.itemView.context)
        }
        
        val (completes, total) = seanceRepository!!.getProgression(prog.id)
        val pct = if (total > 0) (completes * 100) / total else 0
        
        holder.pbProgression.progress = pct
        holder.tvPct.text = "$pct%"
        
        holder.itemView.setOnClickListener { onClick(prog) }
    }

    override fun getItemCount() = programmes.size

    fun updateList(newList: List<Programme>) {
        programmes = newList
        notifyDataSetChanged()
    }
}