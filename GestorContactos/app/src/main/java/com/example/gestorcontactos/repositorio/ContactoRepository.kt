package com.example.gestorcontactos.repositorio

import androidx.lifecycle.LiveData
import com.example.gestorcontactos.basedatos.ContactoDAO
import com.example.gestorcontactos.dominio.Contacto
import com.example.gestorcontactos.dominio.ContactoConDatos
import com.example.gestorcontactos.dominio.Correo
import com.example.gestorcontactos.dominio.Direccion
import com.example.gestorcontactos.dominio.Telefono
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class RepositorioContactos(private val dao: ContactoDAO) {

    private val ejecutor: ExecutorService = Executors.newSingleThreadExecutor()

    val todos: LiveData<List<ContactoConDatos>> = dao.obtenerTodos()

    // Devuelve un contacto con sus datos a partir de su id
    fun obtenerPorId(id: Long): LiveData<ContactoConDatos> {
        return dao.obtenerPorId(id)
    }

    // Guarda un contacto nuevo con sus datos en segundo plano
    fun insertar(
        contacto: Contacto,
        telefonos: List<Telefono>,
        correos: List<Correo>,
        direcciones: List<Direccion>
    ) {
        ejecutor.execute(object : Runnable {
            // Ejecuta el guardado en el hilo del ejecutor
            override fun run() {
                dao.insertarCompleto(contacto, telefonos, correos, direcciones)
            }
        })
    }

    // Actualiza un contacto y sus datos en segundo plano
    fun actualizar(
        contacto: Contacto,
        telefonos: List<Telefono>,
        correos: List<Correo>,
        direcciones: List<Direccion>
    ) {
        ejecutor.execute(object : Runnable {
            // Ejecuta la actualizacion en el hilo del ejecutor
            override fun run() {
                dao.actualizarCompleto(contacto, telefonos, correos, direcciones)
            }
        })
    }

    // Borra un contacto y sus datos en segundo plano
    fun borrar(contacto: Contacto) {
        ejecutor.execute(object : Runnable {
            // Ejecuta el borrado en el hilo del ejecutor
            override fun run() {
                dao.borrarContacto(contacto)
            }
        })
    }
}