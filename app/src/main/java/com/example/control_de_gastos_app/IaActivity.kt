package com.example.control_de_gastos_app

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.util.Locale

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

    // Botón "Preguntar a la IA" (android:onClick="preguntarIa" en el XML)
    fun preguntarIa(view: View) {
        val edtConsultaIa = findViewById<EditText>(R.id.edtConsultaIa)
        val consulta = edtConsultaIa.text.toString().trim()

        // 1. Validar que el campo no esté vacío: si lo está, no se consulta nada
        if (consulta.isEmpty()) {
            edtConsultaIa.error = getString(R.string.error_consulta_vacia)
            edtConsultaIa.requestFocus()
            return
        }

        // 2. Con la consulta válida, leer los gastos de la cuenta
        leerGastos(consulta)
    }

    // Lee usuarios/{uid}/gastos en Firestore y arma una línea de texto por gasto
    private fun leerGastos(consulta: String) {
        val txtRespuesta = findViewById<TextView>(R.id.txtRespuesta)

        // Texto de espera mientras se lee y se consulta
        txtRespuesta.text = getString(R.string.ia_esperando)

        // UID de la persona que inició sesión (cada cuenta lee solo su ruta)
        val uid = FirebaseAuth.getInstance().currentUser!!.uid

        FirebaseFirestore.getInstance()
            .collection("usuarios")
            .document(uid)
            .collection("gastos")
            .get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val documentos = task.result.documents

                    if (documentos.isEmpty()) {
                        // Sin registros: se avisa y NO se llama a Gemini
                        txtRespuesta.text = getString(R.string.ia_sin_gastos)
                    } else {
                        // Armar el texto: una línea por gasto (descripcion, categoria, monto)
                        val listaTexto = StringBuilder()
                        for (doc in documentos) {
                            val descripcion = doc.getString("descripcion") ?: ""
                            val categoria = doc.getString("categoria") ?: ""
                            val monto = doc.getLong("monto") ?: 0L
                            val montoTexto = String.format(Locale.US, "%,d", monto).replace(",", ".")
                            listaTexto.append(getString(R.string.ia_linea_gasto, descripcion, categoria, montoTexto))
                            listaTexto.append("\n")
                        }
                        consultarGemini(consulta, listaTexto.toString())
                    }
                } else {
                    // No se pudo leer Firestore: se muestra el error en el área de respuesta
                    txtRespuesta.text = getString(R.string.ia_error_conexion)
                }
            }
    }

    // Envía la instrucción a Gemini con Firebase AI Logic y muestra la respuesta
    private fun consultarGemini(consulta: String, listaGastos: String) {
        val txtRespuesta = findViewById<TextView>(R.id.txtRespuesta)

        // La instrucción se arma desde strings.xml con sus dos huecos (%1$s y %2$s)
        val instruccion = getString(R.string.ia_instruccion, consulta, listaGastos)

        lifecycleScope.launch {
            try {
                // Crear el modelo con la Gemini Developer API (sin claves en el código)
                val modelo = Firebase.ai(backend = GenerativeBackend.googleAI())
                    .generativeModel(getString(R.string.modelo_gemini))

                // Pedir la respuesta (espera sin congelar la pantalla)
                val respuesta = modelo.generateContent(instruccion)
                txtRespuesta.text = respuesta.text ?: getString(R.string.ia_error_conexion)
            } catch (e: Exception) {
                // Sin internet o error de Gemini: la app no se cierra, muestra el mensaje
                Log.e("IaActivity", "Error al consultar Gemini", e)
                txtRespuesta.text = getString(R.string.ia_error_conexion)
            }
        }
    }

    // Botón "Volver" (android:onClick="volver" en el XML)
    fun volver(view: View) {
        finish()
    }
}
