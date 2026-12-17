package com.example.control_de_gastos_app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class DetalleActivity : AppCompatActivity() {

    private var gastoId: String = ""
    private var nombreActual: String = ""
    private var categoriaActual: String = ""
    private var fechaActual: String = ""
    private var montoActual: Int = 0
    private var medioPagoActual: String = ""
    private var notaActual: String = ""
    private var revisadoActual: Boolean = false

    private lateinit var txtDetalleNombre: TextView
    private lateinit var txtDetalleCategoria: TextView
    private lateinit var txtDetalleFecha: TextView
    private lateinit var txtDetalleMonto: TextView
    private lateinit var txtDetalleMedioPago: TextView
    private lateinit var txtDetalleNota: TextView
    private lateinit var txtDetalleEstado: TextView
    private lateinit var btnMarcarRevisado: Button

    private val editarLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                val data = result.data!!
                nombreActual = data.getStringExtra("nombre") ?: nombreActual
                categoriaActual = data.getStringExtra("categoria") ?: categoriaActual
                fechaActual = data.getStringExtra("fecha") ?: fechaActual
                montoActual = data.getIntExtra("monto", montoActual)
                medioPagoActual = data.getStringExtra("medioPago") ?: medioPagoActual
                notaActual = data.getStringExtra("nota") ?: notaActual
                mostrarDatos()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detalle)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Referencias de la tarjeta y botones
        txtDetalleNombre = findViewById(R.id.txtDetalleNombre)
        txtDetalleCategoria = findViewById(R.id.txtDetalleCategoria)
        txtDetalleFecha = findViewById(R.id.txtDetalleFecha)
        txtDetalleMonto = findViewById(R.id.txtDetalleMonto)
        txtDetalleMedioPago = findViewById(R.id.txtDetalleMedioPago)
        txtDetalleNota = findViewById(R.id.txtDetalleNota)
        txtDetalleEstado = findViewById(R.id.txtDetalleEstado)
        btnMarcarRevisado = findViewById(R.id.btnMarcarRevisado)

        // 2. Leer los datos (incluido el ID) que envió la Lista
        gastoId = intent.getStringExtra("id") ?: ""
        nombreActual = intent.getStringExtra("nombre") ?: ""
        categoriaActual = intent.getStringExtra("categoria") ?: ""
        fechaActual = intent.getStringExtra("fecha") ?: ""
        montoActual = intent.getIntExtra("monto", 0)
        medioPagoActual = intent.getStringExtra("medioPago") ?: ""
        notaActual = intent.getStringExtra("nota") ?: ""
        revisadoActual = intent.getBooleanExtra("revisado", false)

        mostrarDatos()

        // 3. Conectar botón Editar
        val btnEditarGasto = findViewById<Button>(R.id.btnEditarGasto)
        btnEditarGasto.setOnClickListener {
            if (gastoId.isEmpty()) {
                Toast.makeText(this, getString(R.string.error_sin_id), Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val intentEditar = Intent(this, AgregarActivity::class.java).apply {
                putExtra("id", gastoId)
                putExtra("nombre", nombreActual)
                putExtra("categoria", categoriaActual)
                putExtra("fecha", fechaActual)
                putExtra("monto", montoActual)
                putExtra("medioPago", medioPagoActual)
                putExtra("nota", notaActual)
            }
            editarLauncher.launch(intentEditar)
        }

        // 4. Conectar botón Marcar como revisado
        btnMarcarRevisado.setOnClickListener {
            cambiarEstadoRevisado()
        }
    }

    private fun mostrarDatos() {
        val montoTexto = String.format(Locale.US, "%,d", montoActual).replace(",", ".")
        txtDetalleNombre.text = nombreActual
        txtDetalleCategoria.text = categoriaActual
        txtDetalleFecha.text = fechaActual
        txtDetalleMonto.text = getString(R.string.formato_monto, montoTexto)
        txtDetalleMedioPago.text = if (medioPagoActual.isNotEmpty()) medioPagoActual else getString(R.string.detalle_sin_medio_pago)
        txtDetalleNota.text = if (notaActual.isNotEmpty()) notaActual else getString(R.string.detalle_sin_nota)

        if (revisadoActual) {
            txtDetalleEstado.text = getString(R.string.estado_revisado)
            btnMarcarRevisado.text = getString(R.string.btn_marcar_pendiente)
        } else {
            txtDetalleEstado.text = getString(R.string.estado_pendiente)
            btnMarcarRevisado.text = getString(R.string.btn_marcar_revisado)
        }
    }

    private fun cambiarEstadoRevisado() {
        if (gastoId.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_sin_id), Toast.LENGTH_LONG).show()
            return
        }

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val nuevoEstado = !revisadoActual

        btnMarcarRevisado.isEnabled = false

        FirebaseFirestore.getInstance()
            .collection("usuarios")
            .document(uid)
            .collection("gastos")
            .document(gastoId)
            .update("revisado", nuevoEstado)
            .addOnCompleteListener { task ->
                btnMarcarRevisado.isEnabled = true
                if (task.isSuccessful) {
                    revisadoActual = nuevoEstado
                    mostrarDatos()
                    val mensaje = if (revisadoActual) {
                        getString(R.string.toast_marcado_revisado)
                    } else {
                        getString(R.string.toast_marcado_pendiente)
                    }
                    Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(
                        this,
                        getString(R.string.error_actualizar_estado, task.exception?.message),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    fun eliminarGasto(view: View) {
        if (gastoId.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_sin_id), Toast.LENGTH_LONG).show()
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
                    Toast.makeText(this, getString(R.string.toast_gasto_eliminado), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(
                        this,
                        getString(R.string.error_eliminar, task.exception?.message),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    fun volver(view: View) {
        finish()
    }
}