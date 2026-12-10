package com.example.gestorcontactos.utilidades

import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.Insets
import androidx.core.view.OnApplyWindowInsetsListener
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.gestorcontactos.MainActivity
import kotlin.math.max

object AjusteBordes {

    // Deja margen en el contenedor general de la pantalla para barras, camara y teclado
    fun aplicar(actividad: MainActivity) {
        val contenedor: View = actividad.findViewById<ViewGroup>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(contenedor, object : OnApplyWindowInsetsListener {
            override fun onApplyWindowInsets(v: View, insets: WindowInsetsCompat): WindowInsetsCompat {
                val barras: Insets = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
                )
                val teclado: Insets = insets.getInsets(WindowInsetsCompat.Type.ime())
                v.setPadding(barras.left, barras.top, barras.right, max(teclado.bottom, barras.bottom))
                return WindowInsetsCompat.CONSUMED
            }
        })
        ViewCompat.requestApplyInsets(contenedor)
    }
}