package com.example.control_de_gastos_app

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class GastoAdapter(private val listaGastos: List<Gasto>) :
    RecyclerView.Adapter<GastoAdapter.GastoViewHolder>() {

    // ViewHolder: guarda las vistas de UNA fila (item_gasto.xml)
    class GastoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtDescripcionItem: TextView = itemView.findViewById(R.id.txtDescripcionItem)
        val txtMontoItem: TextView = itemView.findViewById(R.id.txtMontoItem)
        val txtCategoriaItem: TextView = itemView.findViewById(R.id.txtCategoriaItem)
        val txtFechaItem: TextView = itemView.findViewById(R.id.txtFechaItem)
        val btnSumarMil: Button = itemView.findViewById(R.id.btnSumarMil)

        fun mostrar(gasto: Gasto) {
            txtDescripcionItem.text = gasto.descripcion
            txtCategoriaItem.text = gasto.categoria
            txtFechaItem.text = gasto.fecha
            mostrarMonto(gasto)

            // Botón +1000: suma mil solo a este gasto y actualiza solo esta fila
            btnSumarMil.setOnClickListener {
                gasto.monto = gasto.monto + 1000
                mostrarMonto(gasto)
            }

            // Clic en la fila completa: abre el Detalle con los datos de este gasto
            itemView.setOnClickListener {
                val contexto = itemView.context
                val intent = Intent(contexto, DetalleActivity::class.java)
                intent.putExtra("nombre", gasto.descripcion)
                intent.putExtra("categoria", gasto.categoria)
                intent.putExtra("fecha", gasto.fecha)
                intent.putExtra("monto", gasto.monto)
                contexto.startActivity(intent)
            }
        }

        private fun mostrarMonto(gasto: Gasto) {
            val montoTexto = String.format(Locale.US, "%,d", gasto.monto).replace(",", ".")
            txtMontoItem.text = itemView.context.getString(R.string.formato_monto, montoTexto)
        }
    }

    // Crea una fila nueva a partir de item_gasto.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GastoViewHolder {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.item_gasto, parent, false)
        return GastoViewHolder(vista)
    }

    // Llena la fila con el gasto que corresponde a esa posición
    override fun onBindViewHolder(holder: GastoViewHolder, position: Int) {
        holder.mostrar(listaGastos[position])
    }

    // Le dice al RecyclerView cuántas filas hay
    override fun getItemCount(): Int {
        return listaGastos.size
    }
}