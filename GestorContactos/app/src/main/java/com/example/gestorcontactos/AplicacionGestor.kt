package com.example.gestorcontactos

import android.app.Application
import com.example.gestorcontactos.basedatos.BaseDatosGestor
import com.example.gestorcontactos.repositorio.RepositorioContactos

class AplicacionGestor : Application() {

    lateinit var repositorio: RepositorioContactos

    // Crea la base de datos y el repositorio una sola vez al arrancar la app
    override fun onCreate() {
        super.onCreate()
        val baseDatos = BaseDatosGestor.obtenerBaseDatos(this)
        repositorio = RepositorioContactos(baseDatos.contactoDao())
    }
}