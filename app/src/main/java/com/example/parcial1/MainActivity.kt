package com.example.parcial1

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var etNombreProducto: EditText
    private lateinit var etPrecio: EditText
    private lateinit var etCantidad: EditText
    private lateinit var rgMetodoPago: RadioGroup
    private lateinit var rbContado: RadioButton
    private lateinit var rbCredito: RadioButton
    private lateinit var layoutPlazo: LinearLayout
    private lateinit var etPlazo: EditText
    private lateinit var btnCalcular: Button
    private lateinit var btnLimpiar: Button
    private lateinit var tvResultadosTitulo: TextView
    private lateinit var tvResultados: TextView

    private val localeSV = Locale("es", "SV")
    private val currencyFormat: NumberFormat by lazy { NumberFormat.getCurrencyInstance(localeSV) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        etNombreProducto = findViewById(R.id.etNombreProducto)
        etPrecio = findViewById(R.id.etPrecio)
        etCantidad = findViewById(R.id.etCantidad)
        rgMetodoPago = findViewById(R.id.rgMetodoPago)
        rbContado = findViewById(R.id.rbContado)
        rbCredito = findViewById(R.id.rbCredito)
        layoutPlazo = findViewById(R.id.layoutPlazo)
        etPlazo = findViewById(R.id.etPlazo)
        btnCalcular = findViewById(R.id.btnCalcular)
        btnLimpiar = findViewById(R.id.btnLimpiar)
        tvResultadosTitulo = findViewById(R.id.tvResultadosTitulo)
        tvResultados = findViewById(R.id.tvResultados)
    }

    private fun setupListeners() {
        rgMetodoPago.setOnCheckedChangeListener { _, checkedId ->
            layoutPlazo.visibility = if (checkedId == R.id.rbCredito) View.VISIBLE else View.GONE
        }

        btnCalcular.setOnClickListener { calcularYMostrar() }

        btnLimpiar.setOnClickListener { limpiarCampos() }
    }

    private fun calcularYMostrar() {
        val nombre = etNombreProducto.text.toString().trim()
        val precio = etPrecio.text.toString().toDoubleOrNull()
        val cantidad = etCantidad.text.toString().toIntOrNull()
        val esCredito = rbCredito.isChecked
        val plazoDias = if (esCredito) etPlazo.text.toString().toIntOrNull() else null

        if (nombre.isEmpty()) { toast("Ingresa el nombre del producto"); return }
        if (precio == null || precio <= 0.0) { toast("Ingresa un precio válido (> 0)"); return }
        if (cantidad == null || cantidad <= 0) { toast("Ingresa una cantidad válida (> 0)"); return }
        if (esCredito && (plazoDias == null || plazoDias <= 0)) { toast("Ingresa los días de plazo (mayor a 0)"); return }

        val subtotal = precio * cantidad
        val tasaDesc = tasaDescuentoPorCantidad(cantidad)
        val montoDescuento = subtotal * tasaDesc
        val subtotalConDesc = subtotal - montoDescuento

        val iva = subtotalConDesc * 0.13
        val totalConIva = subtotalConDesc + iva

        val recargo = if (esCredito && (plazoDias ?: 0) > 30) totalConIva * 0.05 else 0.0
        val total = totalConIva + recargo

        val sb = StringBuilder()
        sb.appendLine("Nombre del Producto: $nombre")
        sb.appendLine("Cantidad: $cantidad")
        sb.appendLine("Subtotal: ${currencyFormat.format(subtotal)}")
        sb.appendLine("Descuento aplicado: ${porcentaje(tasaDesc)} (${currencyFormat.format(montoDescuento)})")
        sb.appendLine("IVA (13%): ${currencyFormat.format(iva)}")
        sb.appendLine("Método de pago: ${if (esCredito) "Crédito" else "Contado"}")
        if (esCredito) {
            sb.appendLine("Plazo: ${plazoDias} días")
            sb.appendLine(if (recargo > 0.0) "Recargo (5%): ${currencyFormat.format(recargo)}" else "Recargo: No aplica")
        }
        sb.appendLine("Total a pagar: ${currencyFormat.format(total)}")

        tvResultadosTitulo.visibility = View.VISIBLE
        tvResultados.visibility = View.VISIBLE
        tvResultados.text = sb.toString()
    }

    private fun limpiarCampos() {
        etNombreProducto.text.clear()
        etPrecio.text.clear()
        etCantidad.text.clear()
        etPlazo.text.clear()
        rbContado.isChecked = true
        layoutPlazo.visibility = View.GONE
        tvResultados.text = ""
        tvResultados.visibility = View.GONE
        tvResultadosTitulo.visibility = View.GONE
        etNombreProducto.requestFocus()
    }

    private fun tasaDescuentoPorCantidad(cantidad: Int): Double = when {
        cantidad in 1..3 -> 0.05
        cantidad in 4..11 -> 0.10
        cantidad >= 12 -> 0.15
        else -> 0.0
    }

    private fun porcentaje(value: Double): String = String.format(localeSV, "%.0f%%", value * 100)

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
