package com.example.rotacionganado

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class RotacionActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var adapter: RotacionAdapter
    private var potreroId: Int = -1

    private lateinit var recyclerRotaciones: RecyclerView
    private lateinit var btnRegistrarRotacion: Button
    private lateinit var btnFecha: Button

    private lateinit var txtUltimaRotacion: TextView
    private lateinit var txtDias: TextView
    private lateinit var txtEstado: TextView

    private var fechaSeleccionada: Long = System.currentTimeMillis()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rotacion)

        db = DatabaseProvider.getDatabase(this)
        potreroId = intent.getIntExtra("potreroId", -1)

        recyclerRotaciones = findViewById(R.id.recyclerRotaciones)
        btnRegistrarRotacion = findViewById(R.id.btnRegistrarRotacion)
        btnFecha = findViewById(R.id.btnFecha)

        txtUltimaRotacion = findViewById(R.id.txtUltimaRotacion)
        txtDias = findViewById(R.id.txtDias)
        txtEstado = findViewById(R.id.txtEstado)

        adapter = RotacionAdapter(emptyList())
        recyclerRotaciones.layoutManager = LinearLayoutManager(this)
        recyclerRotaciones.adapter = adapter

        btnRegistrarRotacion.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Nueva rotación")
                .setMessage("¿Desea registrar entrada de ganado?")
                .setPositiveButton("Registrar") { _, _ ->
                    registrarRotacion()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

        btnFecha.setOnClickListener {
            val cal = Calendar.getInstance()

            DatePickerDialog(
                this,
                { _, year, month, day ->
                    cal.set(year, month, day)
                    fechaSeleccionada = cal.timeInMillis
                    refrescarUI()
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        refrescarUI()
    }

    // 🔥 AHORA BIEN HECHO
    private fun registrarRotacion() {
        if (potreroId == -1) return

        lifecycleScope.launch {

            val inicio = System.currentTimeMillis()
            val fin = inicio + (5L * 24 * 60 * 60 * 1000) // 5 días

            withContext(Dispatchers.IO) {
                db.rotacionDao().insertarRotacion(
                    Rotacion(
                        potreroId,
                        inicio,
                        fin
                    )
                )
            }

            refrescarUI()
        }
    }

    private fun cargarRotaciones() {
        lifecycleScope.launch {
            val lista = withContext(Dispatchers.IO) {
                db.rotacionDao().obtenerRotacionesPorPotrero(potreroId)
            }
            adapter.actualizarLista(lista)
        }
    }

    private fun actualizarResumen() {

        if (potreroId == -1) return

        lifecycleScope.launch {

            val ultima = withContext(Dispatchers.IO) {
                db.rotacionDao().obtenerUltimaRotacionPorPotrero(potreroId)
            }

            if (ultima != null) {

                val fechaInicioStr = SimpleDateFormat(
                    "dd/MM/yyyy HH:mm",
                    Locale.getDefault()
                ).format(Date(ultima.fechaInicioGanado))

                val fechaFinStr = if (ultima.fechaFinGanado != null) {
                    SimpleDateFormat(
                        "dd/MM/yyyy",
                        Locale.getDefault()
                    ).format(Date(ultima.fechaFinGanado))
                } else {
                    "En curso"
                }

                val dias = ((fechaSeleccionada - ultima.fechaInicioGanado)
                        / (1000 * 60 * 60 * 24)).toInt()

                val estado = obtenerEstado(dias)

                txtUltimaRotacion.text =
                    "Inicio: $fechaInicioStr\nFin: $fechaFinStr"

                txtDias.text = "Días: $dias"
                txtEstado.text = "Estado: $estado"

            } else {
                txtUltimaRotacion.text = "Sin rotaciones"
                txtDias.text = "-"
                txtEstado.text = "VERDE"
            }
        }
    }

    private fun obtenerEstado(dias: Int): String {
        return when {
            dias <= 5 -> "ROJO"
            dias <= 20 -> "NARANJA"
            else -> "VERDE"
        }
    }

    private fun refrescarUI() {
        cargarRotaciones()
        actualizarResumen()
    }
}