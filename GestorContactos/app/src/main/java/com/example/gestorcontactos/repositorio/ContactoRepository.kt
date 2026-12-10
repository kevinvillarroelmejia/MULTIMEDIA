package com.example.gestorcontactos.repositorio

import androidx.lifecycle.LiveData
import com.example.gestorcontactos.basedatos.ContactoDAO
import com.example.gestorcontactos.dominio.Contacto
import com.example.gestorcontactos.dominio.ContactoConDatos
import com.example.gestorcontactos.dominio.Correo
import com.example.gestorcontactos.dominio.Direccion
import com.example.gestorcontactos.dominio.Telefono
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class RepositorioContactos(private val dao: ContactoDAO) {

    private val ambito = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val todos: LiveData<List<ContactoConDatos>> = dao.obtenerTodos()

    // Devuelve un contacto con sus datos a partir de su id
    fun obtenerPorId(id: Long): LiveData<ContactoConDatos> {
        return dao.obtenerPorId(id)
    }

    // Guarda un contacto nuevo con sus datos en una corrutina
    fun insertar(
        contacto: Contacto,
        telefonos: List<Telefono>,
        correos: List<Correo>,
        direcciones: List<Direccion>
    ) {
        ambito.launch {
            dao.insertarCompleto(contacto, telefonos, correos, direcciones)
        }
    }

    // Actualiza un contacto y sus datos en una corrutina
    fun actualizar(
        contacto: Contacto,
        telefonos: List<Telefono>,
        correos: List<Correo>,
        direcciones: List<Direccion>
    ) {
        ambito.launch {
            dao.actualizarCompleto(contacto, telefonos, correos, direcciones)
        }
    }

    // Borra un contacto y sus datos en una corrutina
    fun borrar(contacto: Contacto) {
        ambito.launch {
            dao.borrarContacto(contacto)
        }
    }
}