package com.example.rotacionganado

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class RotacionAdapter(
    private var lista: List<Rotacion>
) : RecyclerView.Adapter<RotacionAdapter.RotacionViewHolder>() {

    class RotacionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtFechaRotacion: TextView = itemView.findViewById(R.id.txtFechaRotacion)
        val viewColor: View = itemView.findViewById(R.id.viewColor)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RotacionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_rotacion, parent, false)
        return RotacionViewHolder(view)
    }

    override fun getItemCount(): Int = lista.size

    override fun onBindViewHolder(holder: RotacionViewHolder, position: Int) {

        val rotacion = lista[position]

        val fecha = SimpleDateFormat(
            "dd/MM/yyyy HH:mm",
            Locale.getDefault()
        ).format(Date(rotacion.fechaInicioGanado))

        val dias = ((System.currentTimeMillis() - rotacion.fechaInicioGanado)
                / (1000 * 60 * 60 * 24)).toInt()

        holder.txtFechaRotacion.text = "Entrada: $fecha"


        val color = when {
            dias <= 10 -> Color.GREEN
            dias <= 25 -> Color.YELLOW
            else -> Color.RED
        }

        holder.viewColor.setBackgroundColor(color)
    }

    fun actualizarLista(nuevaLista: List<Rotacion>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }
}