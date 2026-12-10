package com.example.gestorcontactos

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gestorcontactos.adaptador.AdaptadorContactos
import com.example.gestorcontactos.adaptador.OyenteContacto
import com.example.gestorcontactos.databinding.ActivityMainBinding
import com.example.gestorcontactos.dominio.ContactoConDatos
import com.example.gestorcontactos.utilidades.AjusteBordes
import com.example.gestorcontactos.viewmodel.FabricaViewModelContactos
import com.example.gestorcontactos.viewmodel.ViewModelContactos

class MainActivity : AppCompatActivity(), OyenteContacto, View.OnClickListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: ViewModelContactos

    // Prepara la lista de contactos y la conecta con el ViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        AjusteBordes.aplicar(this)

        val repositorio = (application as AplicacionGestor).repositorio
        val fabrica = FabricaViewModelContactos(repositorio)
        viewModel = ViewModelProvider(this, fabrica)[ViewModelContactos::class.java]

        val adaptador = AdaptadorContactos(this)
        binding.rvContactos.layoutManager = LinearLayoutManager(this)
        binding.rvContactos.adapter = adaptador

        viewModel.todos.observe(this, object : Observer<List<ContactoConDatos>> {
            // Actualiza la lista en pantalla cuando cambian los contactos
            override fun onChanged(value: List<ContactoConDatos>) {
                adaptador.submitList(value)
            }
        })
        binding.fabNuevoContacto.setOnClickListener(this)
    }

    // Abre el formulario para crear un contacto nuevo
    override fun onClick(v: View?) {
        val intent = Intent(this, FormularioActivity::class.java)
        startActivity(intent)
    }

    // Se ejecuta al pulsar un contacto; se completara en el paso del detalle
    override fun alPulsarContacto(contacto: ContactoConDatos) {
        val intent = Intent(this, DetalleActivity::class.java)
        intent.putExtra(DetalleActivity.EXTRA_ID_CONTACTO, contacto.contacto.id)
        startActivity(intent)
    }
}