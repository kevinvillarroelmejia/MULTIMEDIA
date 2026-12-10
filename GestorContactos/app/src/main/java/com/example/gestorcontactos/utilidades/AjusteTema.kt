package com.example.gestorcontactos.utilidades

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate

object AjusteTema {

    private const val NOMBRE_ARCHIVO = "preferencias_gestor"
    private const val CLAVE_MODO_OSCURO = "modo_oscuro"

    // Abre el archivo de preferencias privado de la aplicacion
    private fun obtenerPreferencias(contexto: Context): SharedPreferences {
        return contexto.getSharedPreferences(NOMBRE_ARCHIVO, Context.MODE_PRIVATE)
    }

    // Devuelve true si el usuario dejo guardado el modo oscuro
    fun estaActivado(contexto: Context): Boolean {
        return obtenerPreferencias(contexto).getBoolean(CLAVE_MODO_OSCURO, false)
    }

    // Aplica a la aplicacion el tema que hay guardado
    fun aplicarGuardado(contexto: Context) {
        aplicarModo(estaActivado(contexto))
    }

    // Guarda la eleccion del usuario y aplica el tema nuevo
    fun cambiar(contexto: Context, activar: Boolean) {
        obtenerPreferencias(contexto).edit().putBoolean(CLAVE_MODO_OSCURO, activar).apply()
        aplicarModo(activar)
    }

    // Pone la aplicacion en modo oscuro o claro
    private fun aplicarModo(oscuro: Boolean) {
        if (oscuro) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }
}