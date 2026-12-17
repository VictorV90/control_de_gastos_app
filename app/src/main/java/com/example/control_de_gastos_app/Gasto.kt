package com.example.control_de_gastos_app

// Modelo de datos: representa un gasto de la lista
data class Gasto(
    val id: String,
    val descripcion: String,
    val categoria: String,
    val fecha: String,
    var monto: Int,
    val medioPago: String = "",
    val nota: String = "",
    val revisado: Boolean = false
)