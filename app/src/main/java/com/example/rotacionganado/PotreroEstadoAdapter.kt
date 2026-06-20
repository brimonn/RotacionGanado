package com.example.rotacionganado

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class PotreroEstadoAdapter(
    private var lista: List<Triple<Potrero, String, Int>>,
    private val onLongClick: (Triple<Potrero, String, Int>) -> Unit
) : RecyclerView.Adapter<PotreroEstadoAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val nombre: TextView = view.findViewById(R.id.txtNombre)
        val color: View = view.findViewById(R.id.viewColor)
        val card: CardView = view as CardView
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_potrero_estado, parent, false)
        return VH(view)
    }

    override fun getItemCount() = lista.size

    override fun onBindViewHolder(holder: VH, position: Int) {

        val (potrero, estado, dias) = lista[position]

        holder.nombre.text = potrero.nombre

        val color = when (estado) {
            "ROJO" -> Color.parseColor("#E53935")
            "NARANJA" -> Color.parseColor("#FB8C00")
            else -> Color.parseColor("#43A047")
        }

        holder.color.setBackgroundColor(color)

        holder.card.setOnLongClickListener {
            onLongClick(lista[position])
            true
        }
    }

    fun actualizar(nueva: List<Triple<Potrero, String, Int>>) {
        lista = nueva
        notifyDataSetChanged()
    }
}