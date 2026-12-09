package com.example.gestorcontactos.basedatos

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.gestorcontactos.dominio.Contacto
import com.example.gestorcontactos.dominio.Correo
import com.example.gestorcontactos.dominio.Direccion
import com.example.gestorcontactos.dominio.Telefono

@Database(
    entities = [Contacto::class, Telefono::class, Correo::class, Direccion::class],
    version = 1,
    exportSchema = false
)
abstract class BaseDatosGestor : RoomDatabase() {

    // Devuelve el DAO que Room genera para trabajar con los contactos
    abstract fun contactoDao(): ContactoDAO

    companion object {
        @Volatile
        private var instancia: BaseDatosGestor? = null

        // Devuelve la unica base de datos, creandola la primera vez
        @Synchronized
        fun obtenerBaseDatos(contexto: Context): BaseDatosGestor {
            var resultado = instancia
            if (resultado == null) {
                resultado = Room.databaseBuilder(
                    contexto.applicationContext,
                    BaseDatosGestor::class.java,
                    "gestor_contactos_db"
                ).build()
                instancia = resultado
            }
            return resultado
        }
    }
}