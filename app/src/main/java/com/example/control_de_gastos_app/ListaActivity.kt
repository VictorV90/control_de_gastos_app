package com.example.control_de_gastos_app

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth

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

        // 1. Crear la lista de gastos (6 registros)
        val listaGastos = listOf(
            Gasto("",getString(R.string.gasto1_nombre), getString(R.string.gasto1_categoria), getString(R.string.gasto1_fecha), 45990),
            Gasto("",getString(R.string.gasto2_nombre), getString(R.string.gasto2_categoria), getString(R.string.gasto2_fecha), 1250),
            Gasto("",getString(R.string.gasto3_nombre), getString(R.string.gasto3_categoria), getString(R.string.gasto3_fecha), 28400),
            Gasto("",getString(R.string.gasto4_nombre), getString(R.string.gasto4_categoria), getString(R.string.gasto4_fecha), 6500),
            Gasto("",getString(R.string.gasto5_nombre), getString(R.string.gasto5_categoria), getString(R.string.gasto5_fecha), 8990),
            Gasto("",getString(R.string.gasto6_nombre), getString(R.string.gasto6_categoria), getString(R.string.gasto6_fecha), 5000)
        )

        // 2. Conectar el RecyclerView con su adaptador
        val rvGastos = findViewById<RecyclerView>(R.id.rvGastos)
        rvGastos.layoutManager = LinearLayoutManager(this)
        rvGastos.adapter = GastoAdapter(listaGastos)
    }

    fun irAAgregar(view: View) {
        val intent = Intent(this, AgregarActivity::class.java)
        startActivity(intent)
    }

    fun irAIa(view: View) {
        val intent = Intent(this, IaActivity::class.java)
        startActivity(intent)
    }

    fun cerrarSesion(view: View) {
        // Cierra la sesión en Firebase para que al reabrir la app pida login
        FirebaseAuth.getInstance().signOut()

        // Vuelve al Login, borra el historial de pantallas y cierra la Lista
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}