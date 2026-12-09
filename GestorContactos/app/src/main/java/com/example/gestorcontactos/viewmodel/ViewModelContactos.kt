package com.example.gestorcontactos.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.gestorcontactos.dominio.Contacto
import com.example.gestorcontactos.dominio.ContactoConDatos
import com.example.gestorcontactos.dominio.Correo
import com.example.gestorcontactos.dominio.Direccion
import com.example.gestorcontactos.dominio.Telefono
import com.example.gestorcontactos.repositorio.RepositorioContactos

class ViewModelContactos(private val repositorio: RepositorioContactos) : ViewModel() {

    val todos: LiveData<List<ContactoConDatos>> = repositorio.todos

    // Devuelve un contacto con sus datos a partir de su id
    fun obtenerPorId(id: Long): LiveData<ContactoConDatos> {
        return repositorio.obtenerPorId(id)
    }

    // Pide al repositorio guardar un contacto nuevo con sus datos
    fun insertar(
        contacto: Contacto,
        telefonos: List<Telefono>,
        correos: List<Correo>,
        direcciones: List<Direccion>
    ) {
        repositorio.insertar(contacto, telefonos, correos, direcciones)
    }

    // Pide al repositorio actualizar un contacto y sus datos
    fun actualizar(
        contacto: Contacto,
        telefonos: List<Telefono>,
        correos: List<Correo>,
        direcciones: List<Direccion>
    ) {
        repositorio.actualizar(contacto, telefonos, correos, direcciones)
    }

    // Pide al repositorio borrar un contacto con todos sus datos
    fun borrar(contacto: Contacto) {
        repositorio.borrar(contacto)
    }
}

class FabricaViewModelContactos(private val repositorio: RepositorioContactos) :
    ViewModelProvider.Factory {

    // Crea el ViewModelContactos pasandole el repositorio
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ViewModelContactos::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ViewModelContactos(repositorio) as T
        }
        throw IllegalArgumentException("Clase de ViewModel desconocida")
    }
}