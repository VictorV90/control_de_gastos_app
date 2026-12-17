package com.example.control_de_gastos_app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class ListaActivity : AppCompatActivity() {

    private lateinit var rvGastos: RecyclerView
    private lateinit var txtTotalMes: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lista)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        txtTotalMes = findViewById(R.id.txtTotalMes)
        txtTotalMes.text = getString(R.string.txt_total_cargando)

        rvGastos = findViewById(R.id.rvGastos)
        rvGastos.layoutManager = LinearLayoutManager(this)
    }

    override fun onResume() {
        super.onResume()
        cargarGastos()
    }

    private fun cargarGastos() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseFirestore.getInstance()
            .collection("usuarios")
            .document(uid)
            .collection("gastos")
            .orderBy("descripcion")
            .get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val lista = mutableListOf<Gasto>()
                    for (doc in task.result) {
                        val gasto = Gasto(
                            id = doc.id,
                            descripcion = doc.getString("descripcion") ?: "",
                            categoria = doc.getString("categoria") ?: "",
                            fecha = doc.getString("fecha") ?: "",
                            monto = (doc.getLong("monto") ?: 0L).toInt(),
                            medioPago = doc.getString("medioPago") ?: "",
                            nota = doc.getString("nota") ?: "",
                            revisado = doc.getBoolean("revisado") ?: false
                        )
                        lista.add(gasto)
                    }
                    actualizarTotal(lista)
                    rvGastos.adapter = GastoAdapter(lista) {
                        actualizarTotal(lista)
                    }
                } else {
                    Toast.makeText(
                        this,
                        getString(R.string.error_cargar_gastos, task.exception?.message),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun actualizarTotal(lista: List<Gasto>) {
        val total = lista.sumOf { it.monto }
        val totalTexto = String.format(Locale.US, "%,d", total).replace(",", ".")
        txtTotalMes.text = getString(R.string.formato_total_mes, getString(R.string.formato_monto, totalTexto))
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