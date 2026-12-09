package com.example.gestorcontactos.dominio

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "direcciones",
    foreignKeys = [ForeignKey(
        entity = Contacto::class,
        parentColumns = ["id"],
        childColumns = ["contactoId"],
        onDelete = ForeignKey.CASCADE,
        onUpdate = ForeignKey.CASCADE
    )],
    indices = [Index("contactoId")]
)
data class Direccion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactoId: Long,
    val calle: String,
    val ciudad: String,
    val codigoPostal: String,
    val etiqueta: String
)