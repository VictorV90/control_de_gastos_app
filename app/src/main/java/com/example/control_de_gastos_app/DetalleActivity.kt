package com.example.control_de_gastos_app

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class DetalleActivity : AppCompatActivity() {

    private var gastoId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detalle)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Leer los datos (incluido el ID) que envió la Lista
        gastoId = intent.getStringExtra("id") ?: ""
        val nombre = intent.getStringExtra("nombre")
        val categoria = intent.getStringExtra("categoria")
        val fecha = intent.getStringExtra("fecha")
        val monto = intent.getIntExtra("monto", 0)

        // 2. Dar formato al monto con punto de miles (45990 -> 45.990)
        val montoTexto = String.format(Locale.US, "%,d", monto).replace(",", ".")

        // 3. Mostrar los datos en pantalla
        val txtDetalleNombre = findViewById<TextView>(R.id.txtDetalleNombre)
        val txtDetalleCategoria = findViewById<TextView>(R.id.txtDetalleCategoria)
        val txtDetalleFecha = findViewById<TextView>(R.id.txtDetalleFecha)
        val txtDetalleMonto = findViewById<TextView>(R.id.txtDetalleMonto)

        txtDetalleNombre.text = nombre
        txtDetalleCategoria.text = categoria
        txtDetalleFecha.text = fecha
        txtDetalleMonto.text = getString(R.string.formato_monto, montoTexto)
    }

    fun eliminarGasto(view: View) {
        if (gastoId.isEmpty()) {
            Toast.makeText(this, "No se encontró el ID del gasto", Toast.LENGTH_LONG).show()
            return
        }

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        view.isEnabled = false

        FirebaseFirestore.getInstance()
            .collection("usuarios")
            .document(uid)
            .collection("gastos")
            .document(gastoId)
            .delete()
            .addOnCompleteListener { task ->
                view.isEnabled = true
                if (task.isSuccessful) {
                    Toast.makeText(this, "Gasto eliminado", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(
                        this,
                        "Error al eliminar: ${task.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }
}