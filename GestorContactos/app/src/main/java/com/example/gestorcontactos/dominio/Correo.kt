package com.example.gestorcontactos.dominio

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "correos",
    foreignKeys = [ForeignKey(
        entity = Contacto::class,
        parentColumns = ["id"],
        childColumns = ["contactoId"],
        onDelete = ForeignKey.CASCADE,
        onUpdate = ForeignKey.CASCADE
    )],
    indices = [Index("contactoId")]
)
data class Correo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactoId: Long,
    val direccion: String,
    val etiqueta: String
)