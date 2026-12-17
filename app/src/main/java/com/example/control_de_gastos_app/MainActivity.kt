package com.example.control_de_gastos_app

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.util.Patterns
import android.view.View
import android.widget.EditText
import android.content.Intent
import android.widget.Toast
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    override fun onStart() {
        super.onStart()
        val usuarioActual = FirebaseAuth.getInstance().currentUser
        if (usuarioActual != null) {
            startActivity(Intent(this, ListaActivity::class.java))
            finish()
        }
    }
    fun ingresar(view: View) {
        val edtCorreo = findViewById<EditText>(R.id.edtCorreo)
        val edtContrasena = findViewById<EditText>(R.id.edtContrasena)

        val correo = edtCorreo.text.toString().trim()
        val contrasena = edtContrasena.text.toString()

        // 1. Validar correo vacío
        if (correo.isEmpty()) {
            edtCorreo.error = getString(R.string.error_correo_vacio)
            edtCorreo.requestFocus()
            return
        }

        // 2. Validar formato de correo (ej: nombre@dominio.com)
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            edtCorreo.error = getString(R.string.error_correo_invalido)
            edtCorreo.requestFocus()
            return
        }

        // 3. Validar contraseña vacía
        if (contrasena.isEmpty()) {
            edtContrasena.error = getString(R.string.error_contrasena_vacia)
            edtContrasena.requestFocus()
            return
        }

        // 4. Validar largo mínimo de 6 caracteres (estándar que exige Firebase Auth)
        if (contrasena.length < 6) {
            edtContrasena.error = getString(R.string.error_contrasena_corta)
            edtContrasena.requestFocus()
            return
        }

        // Autenticación real con Firebase
        view.isEnabled = false

        val auth = FirebaseAuth.getInstance()
        auth.signInWithEmailAndPassword(correo, contrasena)
            .addOnCompleteListener(this) { task ->
                view.isEnabled = true
                if (task.isSuccessful) {
                    Toast.makeText(this, getString(R.string.toast_bienvenido), Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, ListaActivity::class.java))
                    finish()
                } else {
                    val errorMensaje = when (task.exception) {
                        is FirebaseAuthInvalidUserException,
                        is FirebaseAuthInvalidCredentialsException -> getString(R.string.error_credenciales)
                        is FirebaseNetworkException -> getString(R.string.error_sin_conexion)
                        else -> getString(R.string.error_iniciar_sesion)
                    }
                    Toast.makeText(this, errorMensaje, Toast.LENGTH_LONG).show()
                }
            }
    }

    fun irARegistro(view: View) {
        val intent = Intent(this, RegistroActivity::class.java)
        startActivity(intent)
    }
}