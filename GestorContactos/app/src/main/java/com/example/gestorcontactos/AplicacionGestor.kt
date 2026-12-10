package com.example.gestorcontactos

import android.app.Application
import com.example.gestorcontactos.basedatos.BaseDatosGestor
import com.example.gestorcontactos.repositorio.RepositorioContactos
import com.example.gestorcontactos.utilidades.AjusteTema

class AplicacionGestor : Application() {

    lateinit var repositorio: RepositorioContactos

    // Crea la base de datos y el repositorio una sola vez al arrancar la app
    override fun onCreate() {
        super.onCreate()
        AjusteTema.aplicarGuardado(this)
        val baseDatos = BaseDatosGestor.obtenerBaseDatos(this)
        repositorio = RepositorioContactos(baseDatos.contactoDao())
    }
}