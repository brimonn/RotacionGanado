package com.example.rotacionganado

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: PotreroAdapter
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = DatabaseProvider.getDatabase(this)

        val recycler = findViewById<RecyclerView>(R.id.recyclerPotreros)
        val fab = findViewById<FloatingActionButton>(R.id.fabAgregar)
        val btnEstado = findViewById<Button>(R.id.btnPantallaRotacion)

        adapter = PotreroAdapter(
            emptyList(),
            onClick = { potrero ->
                val intent = Intent(this, RotacionActivity::class.java)
                intent.putExtra("potreroId", potrero.id)
                startActivity(intent)
            },
            onEditar = { potrero ->
                val intent = Intent(this, FormPotreroActivity::class.java)
                intent.putExtra("potreroId", potrero.id)
                startActivity(intent)
            },
            onLongClick = { potrero ->
                confirmarEliminacion(potrero)
            }
        )

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        // 🔥 ESTE ES EL BOTÓN QUE TE FALTABA REALMENTE
        btnEstado.setOnClickListener {
            val intent = Intent(this, PantallaRotacionActivity::class.java)
            startActivity(intent)
        }

        fab.setOnClickListener {
            startActivity(Intent(this, FormPotreroActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        cargarPotreros()
    }

    private fun cargarPotreros() {
        lifecycleScope.launch(Dispatchers.IO) {
            val potreros = db.potreroDao().obtenerPotreros()

            withContext(Dispatchers.Main) {
                adapter.actualizarDatos(potreros)
            }
        }
    }

    private fun confirmarEliminacion(potrero: Potrero) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar potrero")
            .setMessage("¿Eliminar ${potrero.nombre}?")
            .setPositiveButton("Eliminar") { _, _ ->
                lifecycleScope.launch(Dispatchers.IO) {
                    db.potreroDao().eliminarPotrero(potrero)
                    withContext(Dispatchers.Main) {
                        cargarPotreros()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}