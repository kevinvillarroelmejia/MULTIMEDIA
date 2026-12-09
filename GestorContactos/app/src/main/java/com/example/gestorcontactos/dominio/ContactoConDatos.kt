package com.example.gestorcontactos.dominio

import androidx.room.Embedded
import androidx.room.Relation

data class ContactoConDatos(
    @Embedded val contacto: Contacto,
    @Relation(parentColumn = "id", entityColumn = "contactoId")
    val telefonos: List<Telefono>,
    @Relation(parentColumn = "id", entityColumn = "contactoId")
    val correos: List<Correo>,
    @Relation(parentColumn = "id", entityColumn = "contactoId")
    val direcciones: List<Direccion>
)