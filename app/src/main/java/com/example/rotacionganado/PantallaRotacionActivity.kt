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

class PantallaRotacionActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var adapter: PotreroEstadoAdapter

    private lateinit var recycler: RecyclerView
    private lateinit var btnFecha: Button
    private lateinit var txtFecha: TextView

    private var fechaSeleccionada: Long = System.currentTimeMillis()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pantalla_rotacion)

        db = DatabaseProvider.getDatabase(this)

        recycler = findViewById(R.id.recyclerPotrerosEstado)
        btnFecha = findViewById(R.id.btnFechaGlobal)
        txtFecha = findViewById(R.id.txtFechaSeleccionada)

        adapter = PotreroEstadoAdapter(emptyList()) { item ->
            mostrarDetalle(item)
        }

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        btnFecha.setOnClickListener {
            val cal = Calendar.getInstance()

            DatePickerDialog(this, { _, y, m, d ->
                cal.set(y, m, d)
                fechaSeleccionada = cal.timeInMillis

                txtFecha.text = "Fecha: ${d}/${m + 1}/${y}"

                cargarPotreros()

            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        cargarPotreros()
    }

    private fun cargarPotreros() {

        lifecycleScope.launch {

            val data = withContext(Dispatchers.IO) {

                val potreros = db.potreroDao().obtenerPotreros()

                potreros.map { p ->

                    val rotaciones = db.rotacionDao()
                        .obtenerRotacionesPorPotrero(p.id)

                    val activa = obtenerRotacionValida(rotaciones)

                    val dias = activa?.let {
                        ((fechaSeleccionada - it.fechaInicioGanado)
                                / (1000 * 60 * 60 * 24)).toInt()
                    } ?: -1

                    val estado = calcularEstado(dias)

                    Triple(p, estado, dias)
                }
            }

            adapter.actualizar(data)
        }
    }

    private fun calcularEstado(dias: Int): String {
        return when {
            dias in 0..5 -> "ROJO"
            dias in 6..20 -> "NARANJA"
            else -> "VERDE"
        }
    }

    private fun obtenerRotacionValida(rotaciones: List<Rotacion>): Rotacion? {
        return rotaciones
            .filter { it.fechaInicioGanado <= fechaSeleccionada }
            .maxByOrNull { it.fechaInicioGanado }
    }

    private fun mostrarDetalle(item: Triple<Potrero, String, Int>) {

        lifecycleScope.launch {

            val (potrero, estado, dias) = item

            val rotacion = withContext(Dispatchers.IO) {
                obtenerRotacionValida(
                    db.rotacionDao().obtenerRotacionesPorPotrero(potrero.id)
                )
            }

            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

            val mensaje = if (rotacion == null) {
                "Sin rotación registrada\n\n" +
                        "Estado: $estado\n" +
                        "Días transcurridos: -"
            } else {
                val inicioStr = sdf.format(Date(rotacion.fechaInicioGanado))
                val finStr = rotacion.fechaFinGanado?.let { sdf.format(Date(it)) } ?: "En curso"
                val descripcion = when (estado) {
                    "ROJO" -> "Ganado presente"
                    "NARANJA" -> "En recuperación"
                    else -> "Disponible"
                }
                "Fecha inicio de rotación: $inicioStr\n" +
                        "Fecha fin de rotación: $finStr\n" +
                        "Estado: $estado\n" +
                        "Días transcurridos: $dias\n\n" +
                        descripcion
            }

            AlertDialog.Builder(this@PantallaRotacionActivity)
                .setTitle(potrero.nombre)
                .setMessage(mensaje)
                .setPositiveButton("OK", null)
                .show()
        }
    }
}