package com.example.control_de_gastos_app

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.view.View
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast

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
    }

    fun guardarGasto(view: View) {
        val edtNombreGasto = findViewById<EditText>(R.id.edtNombreGasto)
        val edtMonto = findViewById<EditText>(R.id.edtMonto)
        val spnCategoria = findViewById<Spinner>(R.id.spnCategoria)

        val descripcion = edtNombreGasto.text.toString().trim()
        val monto = edtMonto.text.toString().trim()
        val categoria = spnCategoria.selectedItem.toString()

        // 1. Validar descripción vacía
        if (descripcion.isEmpty()) {
            edtNombreGasto.error = getString(R.string.error_descripcion_vacia)
            edtNombreGasto.requestFocus()
            return
        }

        // 2. Validar monto vacío
        if (monto.isEmpty()) {
            edtMonto.error = getString(R.string.error_monto_vacio)
            edtMonto.requestFocus()
            return
        }

        // 3. Mostrar lo escrito y la categoría del Spinner, y volver a la Lista
        val mensaje = getString(R.string.toast_gasto_guardado, descripcion, monto, categoria)
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
        finish()
    }

    fun volver(view: View) {
        finish()
    }
}