package com.example.control_de_gastos_app

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.view.View
import android.widget.EditText
import android.widget.TextView

class IaActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ia)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun preguntarIa(view: View) {
        val edtConsultaIa = findViewById<EditText>(R.id.edtConsultaIa)
        val txtRespuesta = findViewById<TextView>(R.id.txtRespuesta)

        val consulta = edtConsultaIa.text.toString().trim()

        // 1. Validar consulta vacía
        if (consulta.isEmpty()) {
            edtConsultaIa.error = getString(R.string.error_consulta_vacia)
            edtConsultaIa.requestFocus()
            return
        }

        // 2. Escribir una respuesta de ejemplo junto con la consulta
        val respuestaEjemplo = getString(R.string.ia_respuesta_ejemplo)
        txtRespuesta.text = getString(R.string.ia_respuesta_formato, consulta, respuestaEjemplo)
    }

    fun volver(view: View) {
        finish()
    }
}