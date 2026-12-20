package com.example.gestorcontactos

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.CompoundButton
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gestorcontactos.adaptador.AdaptadorContactos
import com.example.gestorcontactos.adaptador.OyenteContacto
import com.example.gestorcontactos.databinding.ActivityMainBinding
import com.example.gestorcontactos.dominio.ContactoConDatos
import com.example.gestorcontactos.utilidades.AjusteTema
import com.example.gestorcontactos.viewmodel.FabricaViewModelContactos
import com.example.gestorcontactos.viewmodel.ViewModelContactos

class MainActivity : AppCompatActivity(), OyenteContacto, View.OnClickListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: ViewModelContactos
    private lateinit var adaptador: AdaptadorContactos

    //============= MEJORA 2============
    private var listaCompleta: List<ContactoConDatos> = emptyList()

    // Prepara la lista, el buscador y el boton de nuevo contacto
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val repositorio = (application as AplicacionGestor).repositorio
        val fabrica = FabricaViewModelContactos(repositorio)
        viewModel = ViewModelProvider(this, fabrica)[ViewModelContactos::class.java]

        adaptador = AdaptadorContactos(this)
        binding.rvContactos.layoutManager = LinearLayoutManager(this)
        binding.rvContactos.adapter = adaptador


        //============= MEJORA 2============
        binding.etBuscar.addTextChangedListener(object : TextWatcher {
            // No hace falta hacer nada antes de que cambie el texto
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            // Filtra la lista cada vez que el usuario cambia el texto
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filtrar(s.toString())
            }
            //=============
            // No hace falta hacer nada despues de que cambie el texto
            override fun afterTextChanged(s: Editable?) {
            }
        })
        binding.swModoOscuro.isChecked = AjusteTema.estaActivado(this)
        binding.swModoOscuro.setOnCheckedChangeListener(object : CompoundButton.OnCheckedChangeListener {
            // Guarda y aplica el tema cuando el usuario mueve el interruptor
            override fun onCheckedChanged(buttonView: CompoundButton, isChecked: Boolean) {
                AjusteTema.cambiar(this@MainActivity, isChecked)
            }
        })
        //============= MEJORA 2============

        viewModel.todos.observe(this, object : Observer<List<ContactoConDatos>> {
            // Guarda la lista completa y la muestra aplicando el filtro actual
            override fun onChanged(value: List<ContactoConDatos>) {
                listaCompleta = value
                filtrar(binding.etBuscar.text.toString())
            }
        })
        //=============

        binding.fabNuevoContacto.setOnClickListener(this)
    }

    // Abre el formulario para crear un contacto nuevo
    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.fabNuevoContacto -> {
                val intent = Intent(this, FormularioActivity::class.java)
                startActivity(intent)
            }
        }
    }

    //============= MEJORA 2===================================================================

    // Abre el detalle del contacto pulsado pasandole su id
    override fun alPulsarContacto(contacto: ContactoConDatos) {
        val intent = Intent(this, DetalleActivity::class.java)
        intent.putExtra(DetalleActivity.EXTRA_ID_CONTACTO, contacto.contacto.id)
        startActivity(intent)
    }

    // Deja en la lista solo los contactos cuyo nombre o apellidos contienen el texto buscado
    private fun filtrar(texto: String) {
        val buscado = texto.trim().lowercase()
        val resultado = ArrayList<ContactoConDatos>()
        for (c in listaCompleta) {
            val nombreCompleto = (c.contacto.nombre + " " + c.contacto.apellidos).lowercase()
            if (nombreCompleto.contains(buscado)) {
                resultado.add(c)
            }
        }
        adaptador.submitList(resultado)
    }
    //=============
}