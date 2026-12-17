package com.example.control_de_gastos_app

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class GastoAdapter(
    private val listaGastos: List<Gasto>,
    private val onMontoActualizado: () -> Unit = {}
) : RecyclerView.Adapter<GastoAdapter.GastoViewHolder>() {

    class GastoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtDescripcionItem: TextView = itemView.findViewById(R.id.txtDescripcionItem)
        val txtMontoItem: TextView = itemView.findViewById(R.id.txtMontoItem)
        val txtCategoriaItem: TextView = itemView.findViewById(R.id.txtCategoriaItem)
        val txtFechaItem: TextView = itemView.findViewById(R.id.txtFechaItem)
        val btnSumarMil: Button = itemView.findViewById(R.id.btnSumarMil)

        fun mostrar(gasto: Gasto, onMontoActualizado: () -> Unit) {
            txtDescripcionItem.text = gasto.descripcion
            txtCategoriaItem.text = gasto.categoria
            txtFechaItem.text = gasto.fecha
            mostrarMonto(gasto)

            // Botón +1000: guarda el nuevo monto en Firestore y actualiza fila y total
            btnSumarMil.setOnClickListener {
                if (gasto.id.isEmpty()) return@setOnClickListener

                val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@setOnClickListener
                val nuevoMonto = gasto.monto + 1000

                btnSumarMil.isEnabled = false

                FirebaseFirestore.getInstance()
                    .collection("usuarios")
                    .document(uid)
                    .collection("gastos")
                    .document(gasto.id)
                    .update("monto", nuevoMonto)
                    .addOnCompleteListener { task ->
                        btnSumarMil.isEnabled = true
                        if (task.isSuccessful) {
                            gasto.monto = nuevoMonto
                            mostrarMonto(gasto)
                            onMontoActualizado()
                        } else {
                            Toast.makeText(
                                itemView.context,
                                itemView.context.getString(R.string.error_actualizar, task.exception?.message),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
            }

            // Clic en la fila completa: envía todos los datos del gasto al Detalle
            itemView.setOnClickListener {
                val contexto = itemView.context
                val intent = Intent(contexto, DetalleActivity::class.java)
                intent.putExtra("id", gasto.id)
                intent.putExtra("nombre", gasto.descripcion)
                intent.putExtra("categoria", gasto.categoria)
                intent.putExtra("fecha", gasto.fecha)
                intent.putExtra("monto", gasto.monto)
                intent.putExtra("medioPago", gasto.medioPago)
                intent.putExtra("nota", gasto.nota)
                intent.putExtra("revisado", gasto.revisado)
                contexto.startActivity(intent)
            }
        }

        private fun mostrarMonto(gasto: Gasto) {
            val montoTexto = String.format(Locale.US, "%,d", gasto.monto).replace(",", ".")
            txtMontoItem.text = itemView.context.getString(R.string.formato_monto, montoTexto)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GastoViewHolder {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.item_gasto, parent, false)
        return GastoViewHolder(vista)
    }

    override fun onBindViewHolder(holder: GastoViewHolder, position: Int) {
        holder.mostrar(listaGastos[position], onMontoActualizado)
    }

    override fun getItemCount(): Int {
        return listaGastos.size
    }
}