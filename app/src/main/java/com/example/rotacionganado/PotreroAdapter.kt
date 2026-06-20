package com.example.rotacionganado

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PotreroAdapter(
    private var lista: List<Potrero>,
    private val onClick: (Potrero) -> Unit,
    private val onEditar: (Potrero) -> Unit,
    private val onLongClick: (Potrero) -> Unit
) : RecyclerView.Adapter<PotreroAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nombre: TextView = view.findViewById(R.id.txtNombrePotrero)
        val btnEditar: Button = view.findViewById(R.id.btnEditarPotrero)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_potrero, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = lista.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val potrero = lista[position]

        holder.nombre.text = potrero.nombre

        holder.itemView.setOnClickListener {
            onClick(potrero)
        }

        holder.btnEditar.setOnClickListener {
            onEditar(potrero)
        }

        holder.itemView.setOnLongClickListener {
            onLongClick(potrero)
            true
        }
    }

    fun actualizarDatos(nuevaLista: List<Potrero>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }
}