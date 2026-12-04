package com.example.control_de_gastos_app

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import android.util.Patterns
import android.view.View
import android.widget.EditText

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
    fun ingresar(view: View) {
        val edtCorreo = findViewById<EditText>(R.id.edtCorreo)
        val edtContrasena = findViewById<EditText>(R.id.edtContrasena)

        val correo = edtCorreo.text.toString().trim()
        val contrasena = edtContrasena.text.toString()

        // 1. Validar correo vacío
        if (correo.isEmpty()) {
            edtCorreo.error = "Ingresa tu correo electrónico"
            edtCorreo.requestFocus()
            return
        }

        // 2. Validar formato de correo (ej: nombre@dominio.com)
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            edtCorreo.error = "Ingresa un correo válido"
            edtCorreo.requestFocus()
            return
        }

        // 3. Validar contraseña vacía
        if (contrasena.isEmpty()) {
            edtContrasena.error = "Ingresa tu contraseña"
            edtContrasena.requestFocus()
            return
        }

        // 4. Validar largo mínimo de 6 caracteres (estándar que exige Firebase Auth)
        if (contrasena.length < 6) {
            edtContrasena.error = "La contraseña debe tener al menos 6 caracteres"
            edtContrasena.requestFocus()
            return
        }

        // Si pasa todas las validaciones, abre Lista y cierra el Login
        val intent = Intent(this, ListaActivity::class.java)
        startActivity(intent)
        finish()
    }

    fun irARegistro(view: View) {
        val intent = Intent(this, RegistroActivity::class.java)
        startActivity(intent)
    }
}