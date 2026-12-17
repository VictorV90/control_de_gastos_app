package com.example.control_de_gastos_app

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar
import java.util.Locale

class AgregarActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_agregar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Configurar el campo fecha para que abra el calendario en un solo toque
        val edtFecha = findViewById<EditText>(R.id.edtFecha)
        edtFecha.isFocusable = false
        edtFecha.isFocusableInTouchMode = false
        edtFecha.isClickable = true
        edtFecha.isCursorVisible = false

        edtFecha.setOnClickListener {
            mostrarSelectorFecha(edtFecha)
        }
    }

    private fun mostrarSelectorFecha(edtFecha: EditText) {
        val calendario = Calendar.getInstance()
        val anio = calendario.get(Calendar.YEAR)
        val mes = calendario.get(Calendar.MONTH)
        val dia = calendario.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(
            this,
            { _, anioSel, mesSel, diaSel ->
                // mesSel parte en 0 (enero = 0, diciembre = 11), por eso se suma 1
                val fechaFormateada = String.format(
                    Locale.US,
                    "%02d/%02d/%04d",
                    diaSel,
                    mesSel + 1,
                    anioSel
                )
                edtFecha.setText(fechaFormateada)
                edtFecha.error = null
            },
            anio,
            mes,
            dia
        ).show()
    }

    fun guardarGasto(view: View) {
        val edtNombreGasto = findViewById<EditText>(R.id.edtNombreGasto)
        val edtMonto = findViewById<EditText>(R.id.edtMonto)
        val edtFecha = findViewById<EditText>(R.id.edtFecha)
        val spnCategoria = findViewById<Spinner>(R.id.spnCategoria)

        val descripcion = edtNombreGasto.text.toString().trim()
        val montoTexto = edtMonto.text.toString().trim()
        val fecha = edtFecha.text.toString().trim()
        val categoria = spnCategoria.selectedItem.toString()

        // 1. Validar descripción vacía
        if (descripcion.isEmpty()) {
            edtNombreGasto.error = getString(R.string.error_descripcion_vacia)
            edtNombreGasto.requestFocus()
            return
        }

        // 2. Validar monto vacío o no numérico con toIntOrNull()
        if (montoTexto.isEmpty()) {
            edtMonto.error = getString(R.string.error_monto_vacio)
            edtMonto.requestFocus()
            return
        }
        val monto = montoTexto.toIntOrNull()
        if (monto == null || monto <= 0) {
            edtMonto.error = "Ingresa un monto numérico válido"
            edtMonto.requestFocus()
            return
        }

        // 3. Validar fecha seleccionada
        if (fecha.isEmpty()) {
            edtFecha.error = "Selecciona una fecha"
            Toast.makeText(this, "Selecciona una fecha en el calendario", Toast.LENGTH_SHORT).show()
            return
        }

        // 4. Guardar en usuarios/{uid}/gastos
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val datos = hashMapOf(
            "descripcion" to descripcion,
            "categoria" to categoria,
            "fecha" to fecha,
            "monto" to monto
        )

        view.isEnabled = false

        FirebaseFirestore.getInstance()
            .collection("usuarios")
            .document(uid)
            .collection("gastos")
            .add(datos)
            .addOnCompleteListener { task ->
                view.isEnabled = true
                if (task.isSuccessful) {
                    val mensaje = getString(
                        R.string.toast_gasto_guardado,
                        descripcion,
                        monto.toString(),
                        categoria
                    )
                    Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
                    finish()
                } else {
                    Toast.makeText(
                        this,
                        "Error al guardar: ${task.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    fun volver(view: View) {
        finish()
    }
}