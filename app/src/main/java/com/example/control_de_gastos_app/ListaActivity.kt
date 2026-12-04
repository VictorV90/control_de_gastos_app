package com.example.control_de_gastos_app

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import android.view.View

class ListaActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lista)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun irAAgregar(view: View) {
        val intent = Intent(this, AgregarActivity::class.java)
        startActivity(intent)
    }

    fun irAIa(view: View) {
        val intent = Intent(this, IaActivity::class.java)
        startActivity(intent)
    }

    fun abrirDetalle(view: View) {
        val intent = Intent(this, DetalleActivity::class.java)

        // Según la fila tocada, se envían sus datos al Detalle
        when (view.id) {
            R.id.layGasto1 -> {
                intent.putExtra("nombre", getString(R.string.gasto1_nombre))
                intent.putExtra("categoria", getString(R.string.gasto1_categoria))
                intent.putExtra("fecha", getString(R.string.gasto1_fecha))
                intent.putExtra("monto", 45990)
            }
            R.id.layGasto2 -> {
                intent.putExtra("nombre", getString(R.string.gasto2_nombre))
                intent.putExtra("categoria", getString(R.string.gasto2_categoria))
                intent.putExtra("fecha", getString(R.string.gasto2_fecha))
                intent.putExtra("monto", 1250)
            }
            R.id.layGasto3 -> {
                intent.putExtra("nombre", getString(R.string.gasto3_nombre))
                intent.putExtra("categoria", getString(R.string.gasto3_categoria))
                intent.putExtra("fecha", getString(R.string.gasto3_fecha))
                intent.putExtra("monto", 28400)
            }
            R.id.layGasto4 -> {
                intent.putExtra("nombre", getString(R.string.gasto4_nombre))
                intent.putExtra("categoria", getString(R.string.gasto4_categoria))
                intent.putExtra("fecha", getString(R.string.gasto4_fecha))
                intent.putExtra("monto", 6500)
            }
        }

        startActivity(intent)
    }

    fun cerrarSesion(view: View) {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}