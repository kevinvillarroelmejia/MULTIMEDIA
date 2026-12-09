package com.example.gestorcontactos.adaptador

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.gestorcontactos.databinding.ItemContactoBinding
import com.example.gestorcontactos.dominio.ContactoConDatos

// Avisa a quien lo implemente de que se ha pulsado un contacto de la lista
interface OyenteContacto {
    fun alPulsarContacto(contacto: ContactoConDatos)
}

class AdaptadorContactos(private val oyente: OyenteContacto) :
    ListAdapter<ContactoConDatos, AdaptadorContactos.ContactoViewHolder>(ComparadorContactos()) {

    // Crea la vista de una fila a partir de item_contacto.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactoViewHolder {
        val binding = ItemContactoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ContactoViewHolder(binding)
    }

    // Pinta los datos del contacto en su fila y avisa cuando se pulsa
    override fun onBindViewHolder(holder: ContactoViewHolder, position: Int) {
        val actual = getItem(position)
        holder.pintar(actual)
        holder.itemView.setOnClickListener(object : View.OnClickListener {
            // Avisa al oyente de que se ha pulsado este contacto
            override fun onClick(v: View?) {
                oyente.alPulsarContacto(actual)
            }
        })
    }

    class ContactoViewHolder(private val binding: ItemContactoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        // Escribe el nombre completo y el primer telefono en la fila
        fun pintar(datos: ContactoConDatos) {
            binding.tvNombreCompleto.text = datos.contacto.nombre + " " + datos.contacto.apellidos
            if (datos.telefonos.isEmpty()) {
                binding.tvTelefono.text = "Sin telefono"
            } else {
                binding.tvTelefono.text = datos.telefonos[0].numero
            }
        }
    }

    class ComparadorContactos : DiffUtil.ItemCallback<ContactoConDatos>() {
        // Comprueba si son el mismo contacto mirando su id
        override fun areItemsTheSame(oldItem: ContactoConDatos, newItem: ContactoConDatos): Boolean {
            return oldItem.contacto.id == newItem.contacto.id
        }

        // Comprueba si el contacto sigue teniendo los mismos datos
        override fun areContentsTheSame(oldItem: ContactoConDatos, newItem: ContactoConDatos): Boolean {
            return oldItem == newItem
        }
    }
}