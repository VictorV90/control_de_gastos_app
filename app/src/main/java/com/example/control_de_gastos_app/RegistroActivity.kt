package com.example.control_de_gastos_app

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.view.View
import android.util.Patterns
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import android.widget.Button
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException

class RegistroActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun volverALogin(view: View) {
        finish()
    }

    fun registrar(view: View) {
        val edtNombre = findViewById<EditText>(R.id.edtNombre)
        val edtCorreo = findViewById<EditText>(R.id.edtCorreoRegistro)
        val edtContrasena = findViewById<EditText>(R.id.edtContrasenaRegistro)
        val edtRepetir = findViewById<EditText>(R.id.edtRepetirContrasena)
        val rgObjetivo = findViewById<RadioGroup>(R.id.rgObjetivo)
        val chkTerminos = findViewById<CheckBox>(R.id.chkTerminos)

        val nombre = edtNombre.text.toString().trim()
        val correo = edtCorreo.text.toString().trim()
        val contrasena = edtContrasena.text.toString()
        val repetir = edtRepetir.text.toString()

        // 1. Validar nombre vacío
        if (nombre.isEmpty()) {
            edtNombre.error = "Ingresa tu nombre"
            edtNombre.requestFocus()
            return
        }

        // 2. Validar correo vacío y formato válido
        if (correo.isEmpty()) {
            edtCorreo.error = "Ingresa tu correo electrónico"
            edtCorreo.requestFocus()
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            edtCorreo.error = "Ingresa un correo válido"
            edtCorreo.requestFocus()
            return
        }

        // 3. Validar contraseña vacía y largo mínimo de 6 caracteres
        if (contrasena.isEmpty()) {
            edtContrasena.error = "Ingresa una contraseña"
            edtContrasena.requestFocus()
            return
        }
        if (contrasena.length < 6) {
            edtContrasena.error = "La contraseña debe tener al menos 6 caracteres"
            edtContrasena.requestFocus()
            return
        }

        // 4. Validar que ambas contraseñas coincidan
        if (repetir != contrasena) {
            edtRepetir.error = "Las contraseñas no coinciden"
            edtRepetir.requestFocus()
            return
        }

        // 5. Validar y leer la opción elegida del RadioGroup
        val idObjetivo = rgObjetivo.checkedRadioButtonId
        if (idObjetivo == -1) {
            Toast.makeText(this, "Selecciona tu objetivo principal", Toast.LENGTH_SHORT).show()
            return
        }
        val rbSeleccionado = findViewById<RadioButton>(idObjetivo)
        val objetivo = rbSeleccionado.text.toString()

        // 6. Validar CheckBox de términos y condiciones
        if (!chkTerminos.isChecked) {
            Toast.makeText(this, "Debes aceptar los términos y condiciones", Toast.LENGTH_SHORT).show()
            return
        }

        // 7. Crear usuario en Firebase Authentication
        val btnRegistrar = findViewById<Button>(R.id.btnRegistrar)
        btnRegistrar.isEnabled = false

        val auth = FirebaseAuth.getInstance()
        auth.createUserWithEmailAndPassword(correo, contrasena)
            .addOnCompleteListener(this) { task ->
                btnRegistrar.isEnabled = true
                if (task.isSuccessful) {
                    Toast.makeText(this, "Cuenta creada para $nombre ($objetivo)", Toast.LENGTH_LONG).show()
                    auth.signOut()
                    finish()
                } else {
                    val errorMensaje = when (task.exception) {
                        is FirebaseAuthUserCollisionException -> "Este correo ya está registrado"
                        is FirebaseAuthInvalidCredentialsException -> "El formato del correo no es válido"
                        is FirebaseNetworkException -> "Sin conexión a internet"
                        else -> "No se pudo crear la cuenta"
                    }
                    Toast.makeText(this, errorMensaje, Toast.LENGTH_LONG).show()
                }
            }
    }

}