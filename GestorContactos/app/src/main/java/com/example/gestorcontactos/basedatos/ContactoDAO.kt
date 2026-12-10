package com.example.gestorcontactos.basedatos

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.gestorcontactos.dominio.Contacto
import com.example.gestorcontactos.dominio.ContactoConDatos
import com.example.gestorcontactos.dominio.Correo
import com.example.gestorcontactos.dominio.Direccion
import com.example.gestorcontactos.dominio.Telefono

@Dao
abstract class ContactoDAO {

    // Devuelve todos los contactos con sus datos, ordenados por nombre
    @Transaction
    @Query("SELECT * FROM contactos ORDER BY nombre ASC")
    abstract fun obtenerTodos(): LiveData<List<ContactoConDatos>>

    // Devuelve un contacto con sus datos a partir de su id
    @Transaction
    @Query("SELECT * FROM contactos WHERE id = :id")
    abstract fun obtenerPorId(id: Long): LiveData<ContactoConDatos>

    // Inserta un contacto y devuelve el id que le ha dado Room
    @Insert
    abstract suspend fun insertarContacto(contacto: Contacto): Long

    // Inserta una lista de telefonos
    @Insert
    abstract suspend fun insertarTelefonos(telefonos: List<Telefono>)

    // Inserta una lista de correos
    @Insert
    abstract suspend fun insertarCorreos(correos: List<Correo>)

    // Inserta una lista de direcciones
    @Insert
    abstract suspend fun insertarDirecciones(direcciones: List<Direccion>)

    // Actualiza los datos basicos de un contacto
    @Update
    abstract suspend fun actualizarContacto(contacto: Contacto)

    // Borra un contacto y, por CASCADE, todos sus datos
    @Delete
    abstract suspend fun borrarContacto(contacto: Contacto)

    // Borra todos los telefonos de un contacto
    @Query("DELETE FROM telefonos WHERE contactoId = :contactoId")
    abstract suspend fun borrarTelefonos(contactoId: Long)

    // Borra todos los correos de un contacto
    @Query("DELETE FROM correos WHERE contactoId = :contactoId")
    abstract suspend fun borrarCorreos(contactoId: Long)

    // Borra todas las direcciones de un contacto
    @Query("DELETE FROM direcciones WHERE contactoId = :contactoId")
    abstract suspend fun borrarDirecciones(contactoId: Long)

    // Guarda un contacto nuevo con sus telefonos, correos y direcciones de una vez
    @Transaction
    open suspend fun insertarCompleto(
        contacto: Contacto,
        telefonos: List<Telefono>,
        correos: List<Correo>,
        direcciones: List<Direccion>
    ) {
        val id = insertarContacto(contacto)
        guardarHijos(id, telefonos, correos, direcciones)
    }

    // Actualiza un contacto y sustituye todos sus telefonos, correos y direcciones
    @Transaction
    open suspend fun actualizarCompleto(
        contacto: Contacto,
        telefonos: List<Telefono>,
        correos: List<Correo>,
        direcciones: List<Direccion>
    ) {
        actualizarContacto(contacto)
        borrarTelefonos(contacto.id)
        borrarCorreos(contacto.id)
        borrarDirecciones(contacto.id)
        guardarHijos(contacto.id, telefonos, correos, direcciones)
    }

    // Asigna el id del contacto a cada telefono, correo y direccion y los inserta
    suspend fun guardarHijos(
        contactoId: Long,
        telefonos: List<Telefono>,
        correos: List<Correo>,
        direcciones: List<Direccion>
    ) {
        val telefonosFinales = ArrayList<Telefono>()
        for (t in telefonos) {
            telefonosFinales.add(t.copy(contactoId = contactoId))
        }
        val correosFinales = ArrayList<Correo>()
        for (c in correos) {
            correosFinales.add(c.copy(contactoId = contactoId))
        }
        val direccionesFinales = ArrayList<Direccion>()
        for (d in direcciones) {
            direccionesFinales.add(d.copy(contactoId = contactoId))
        }
        insertarTelefonos(telefonosFinales)
        insertarCorreos(correosFinales)
        insertarDirecciones(direccionesFinales)
    }
}