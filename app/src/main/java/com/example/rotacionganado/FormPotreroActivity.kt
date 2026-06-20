package com.example.rotacionganado

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.VideoView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FormPotreroActivity : AppCompatActivity() {

    private lateinit var imgFoto: ImageView
    private lateinit var videoPotrero: VideoView
    private lateinit var db: AppDatabase

    private var potreroId: Int = -1
    private var fechaCreacionActual: Long = System.currentTimeMillis()

    private var fotoUri: String? = null
    private var videoUri: String? = null

    private lateinit var txtFoto: TextView
    private lateinit var txtVideo: TextView

    private val seleccionarFoto =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                fotoUri = uri.toString()
                txtFoto.text = "Foto seleccionada"

                imgFoto.setImageURI(uri)
                imgFoto.visibility = View.VISIBLE
            }
        }

    private val seleccionarVideo =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                videoUri = uri.toString()
                txtVideo.text = "Video seleccionado"

                videoPotrero.setVideoURI(uri)
                videoPotrero.visibility = View.VISIBLE
                videoPotrero.start()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_form_potrero)

        db = DatabaseProvider.getDatabase(this)

        val edtNombre = findViewById<EditText>(R.id.edtNombre)
        val edtMetros = findViewById<EditText>(R.id.edtMetros)
        val edtFecha = findViewById<EditText>(R.id.edtFecha)
        val btnFoto = findViewById<Button>(R.id.btnFoto)
        val btnVideo = findViewById<Button>(R.id.btnVideo)
        val btnGuardar = findViewById<Button>(R.id.btnGuardar)

        txtFoto = findViewById(R.id.txtFoto)
        txtVideo = findViewById(R.id.txtVideo)
        imgFoto = findViewById(R.id.imgFoto)
        videoPotrero = findViewById(R.id.videoPotrero)

        potreroId = intent.getIntExtra("potreroId", -1)

        btnFoto.setOnClickListener {
            seleccionarFoto.launch("image/*")
        }

        btnVideo.setOnClickListener {
            seleccionarVideo.launch("video/*")
        }

        if (potreroId != -1) {
            lifecycleScope.launch(Dispatchers.IO) {
                val potrero = db.potreroDao().obtenerPotreroPorId(potreroId)

                withContext(Dispatchers.Main) {
                    if (potrero != null) {
                        edtNombre.setText(potrero.nombre)
                        edtMetros.setText(potrero.metrosCuadrados.toString())

                        fechaCreacionActual = potrero.fechaCreacion
                        edtFecha.setText(formatearFecha(fechaCreacionActual))

                        fotoUri = potrero.fotoUri
                        videoUri = potrero.videoUri

                        txtFoto.text =
                            if (fotoUri != null) "Foto seleccionada" else "Foto no seleccionada"

                        txtVideo.text =
                            if (videoUri != null) "Video seleccionado" else "Video no seleccionado"

                        btnGuardar.text = "Actualizar potrero"
                    }
                }
            }
        } else {
            edtFecha.setText(formatearFecha(fechaCreacionActual))
        }

        btnGuardar.setOnClickListener {
            val nombre = edtNombre.text.toString()
            val metros = edtMetros.text.toString().toDoubleOrNull() ?: 0.0

            lifecycleScope.launch(Dispatchers.IO) {
                if (potreroId == -1) {
                    val nuevo = Potrero(
                        nombre,
                        metros,
                        fechaCreacionActual,
                        fotoUri,
                        videoUri
                    )

                    db.potreroDao().insertarPotrero(nuevo)
                } else {
                    val actualizado = Potrero(
                        nombre,
                        metros,
                        fechaCreacionActual,
                        fotoUri,
                        videoUri
                    )

                    actualizado.id = potreroId
                    db.potreroDao().actualizarPotrero(actualizado)
                }

                withContext(Dispatchers.Main) {
                    finish()
                }
            }
        }
    }

    private fun formatearFecha(fecha: Long): String {
        val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return formato.format(Date(fecha))
    }
}