package com.example.control_de_gastos_app

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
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

    private var gastoIdEdicion: String = ""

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

        // Limpiar el error del método de pago en cuanto el usuario elija uno
        val txtEtiquetaMedioPago = findViewById<TextView>(R.id.txtEtiquetaMedioPago)
        val rgMedioPago = findViewById<RadioGroup>(R.id.rgMedioPago)
        rgMedioPago.setOnCheckedChangeListener { _, _ ->
            txtEtiquetaMedioPago.error = null
        }

        // Si llega un ID, activar modo edición y precargar los campos
        gastoIdEdicion = intent.getStringExtra("id") ?: ""
        if (gastoIdEdicion.isNotEmpty()) {
            val txtTituloAgregar = findViewById<TextView>(R.id.txtTituloAgregar)
            val btnGuardarGasto = findViewById<Button>(R.id.btnGuardarGasto)
            val edtNombreGasto = findViewById<EditText>(R.id.edtNombreGasto)
            val edtMonto = findViewById<EditText>(R.id.edtMonto)
            val spnCategoria = findViewById<Spinner>(R.id.spnCategoria)
            val rbEfectivo = findViewById<RadioButton>(R.id.rbEfectivo)
            val rbDebito = findViewById<RadioButton>(R.id.rbDebito)
            val rbCredito = findViewById<RadioButton>(R.id.rbCredito)
            val edtNota = findViewById<EditText>(R.id.edtNota)

            txtTituloAgregar.text = getString(R.string.titulo_editar_gasto)
            btnGuardarGasto.text = getString(R.string.btn_guardar_cambios)

            edtNombreGasto.setText(intent.getStringExtra("nombre") ?: "")
            edtMonto.setText(intent.getIntExtra("monto", 0).toString())
            edtFecha.setText(intent.getStringExtra("fecha") ?: "")
            edtNota.setText(intent.getStringExtra("nota") ?: "")

            val categoriaActual = intent.getStringExtra("categoria") ?: ""
            val adapter = spnCategoria.adapter
            if (adapter != null) {
                for (i in 0 until adapter.count) {
                    if (adapter.getItem(i).toString() == categoriaActual) {
                        spnCategoria.setSelection(i)
                        break
                    }
                }
            }

            // Si el registro antiguo no tenía medio de pago, queda desmarcado para obligar a elegir uno
            val medioPagoActual = intent.getStringExtra("medioPago") ?: ""
            when {
                medioPagoActual.equals(rbEfectivo.text.toString(), ignoreCase = true) ->
                    rgMedioPago.check(rbEfectivo.id)
                medioPagoActual.equals(rbDebito.text.toString(), ignoreCase = true) ->
                    rgMedioPago.check(rbDebito.id)
                medioPagoActual.equals(rbCredito.text.toString(), ignoreCase = true) ->
                    rgMedioPago.check(rbCredito.id)
                else ->
                    rgMedioPago.clearCheck()
            }
        }
    }

    private fun mostrarSelectorFecha(edtFecha: EditText) {
        val calendario = Calendar.getInstance()

        // Si ya hay una fecha dd/MM/yyyy cargada, abrir el calendario en esa fecha
        val partes = edtFecha.text.toString().trim().split("/")
        if (partes.size == 3) {
            val diaParsed = partes[0].toIntOrNull()
            val mesParsed = partes[1].toIntOrNull()
            val anioParsed = partes[2].toIntOrNull()
            if (diaParsed != null && mesParsed != null && anioParsed != null &&
                mesParsed in 1..12 && diaParsed in 1..31 && anioParsed >= 1900
            ) {
                calendario.set(Calendar.DAY_OF_MONTH, 1)
                calendario.set(Calendar.YEAR, anioParsed)
                calendario.set(Calendar.MONTH, mesParsed - 1)
                val maxDia = calendario.getActualMaximum(Calendar.DAY_OF_MONTH)
                calendario.set(Calendar.DAY_OF_MONTH, diaParsed.coerceAtMost(maxDia))
            }
        }

        val anio = calendario.get(Calendar.YEAR)
        val mes = calendario.get(Calendar.MONTH)
        val dia = calendario.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(
            this,
            { _, anioSel, mesSel, diaSel ->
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
        val txtEtiquetaMedioPago = findViewById<TextView>(R.id.txtEtiquetaMedioPago)
        val rgMedioPago = findViewById<RadioGroup>(R.id.rgMedioPago)
        val edtNota = findViewById<EditText>(R.id.edtNota)

        val descripcion = edtNombreGasto.text.toString().trim()
        val montoTexto = edtMonto.text.toString().trim()
        val fecha = edtFecha.text.toString().trim()
        val categoria = spnCategoria.selectedItem.toString()
        val nota = edtNota.text.toString().trim()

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
            edtMonto.error = getString(R.string.error_monto_invalido)
            edtMonto.requestFocus()
            return
        }

        // 3. Validar fecha seleccionada
        if (fecha.isEmpty()) {
            edtFecha.error = getString(R.string.error_fecha_vacia)
            Toast.makeText(this, getString(R.string.toast_fecha_calendario), Toast.LENGTH_SHORT).show()
            return
        }

        // 4. Validar método de pago obligatorio
        val idSeleccionado = rgMedioPago.checkedRadioButtonId
        if (idSeleccionado == -1) {
            txtEtiquetaMedioPago.error = getString(R.string.error_medio_pago)
            findViewById<ScrollView>(R.id.main).smoothScrollTo(0, txtEtiquetaMedioPago.top)
            Toast.makeText(this, getString(R.string.error_medio_pago), Toast.LENGTH_SHORT).show()
            return
        }
        val medioPago = findViewById<RadioButton>(idSeleccionado).text.toString()

        // 5. Guardar o actualizar en usuarios/{uid}/gastos
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val datos = hashMapOf<String, Any>(
            "descripcion" to descripcion,
            "categoria" to categoria,
            "fecha" to fecha,
            "monto" to monto,
            "medioPago" to medioPago,
            "nota" to nota
        )

        val coleccionGastos = FirebaseFirestore.getInstance()
            .collection("usuarios")
            .document(uid)
            .collection("gastos")

        view.isEnabled = false

        if (gastoIdEdicion.isNotEmpty()) {
            coleccionGastos
                .document(gastoIdEdicion)
                .update(datos)
                .addOnCompleteListener { task ->
                    view.isEnabled = true
                    if (task.isSuccessful) {
                        val resultado = Intent().apply {
                            putExtra("nombre", descripcion)
                            putExtra("categoria", categoria)
                            putExtra("fecha", fecha)
                            putExtra("monto", monto)
                            putExtra("medioPago", medioPago)
                            putExtra("nota", nota)
                        }
                        setResult(Activity.RESULT_OK, resultado)
                        Toast.makeText(this, getString(R.string.toast_gasto_actualizado), Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(
                            this,
                            getString(R.string.error_actualizar, task.exception?.message),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        } else {
            coleccionGastos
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
                            getString(R.string.error_guardar, task.exception?.message),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }
    }

    fun volver(view: View) {
        finish()
    }
}