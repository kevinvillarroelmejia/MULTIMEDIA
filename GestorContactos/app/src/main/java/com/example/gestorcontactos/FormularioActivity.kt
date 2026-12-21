package com.example.gestorcontactos

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.example.gestorcontactos.databinding.ActivityFormularioBinding
import com.example.gestorcontactos.databinding.FilaCorreoBinding
import com.example.gestorcontactos.databinding.FilaDireccionBinding
import com.example.gestorcontactos.databinding.FilaTelefonoBinding
import com.example.gestorcontactos.dominio.Contacto
import com.example.gestorcontactos.dominio.ContactoConDatos
import com.example.gestorcontactos.dominio.Correo
import com.example.gestorcontactos.dominio.Direccion
import com.example.gestorcontactos.dominio.Telefono
import com.example.gestorcontactos.viewmodel.FabricaViewModelContactos
import com.example.gestorcontactos.viewmodel.ViewModelContactos

class FormularioActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var binding: ActivityFormularioBinding
    private lateinit var viewModel: ViewModelContactos
    private var idContacto: Long = -1

    // Prepara el formulario; si llega un id, lo rellena para editar ese contacto
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormularioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val repositorio = (application as AplicacionGestor).repositorio
        val fabrica = FabricaViewModelContactos(repositorio)
        viewModel = ViewModelProvider(this, fabrica)[ViewModelContactos::class.java]

        binding.btnAnadirTelefono.setOnClickListener(this)
        binding.btnAnadirCorreo.setOnClickListener(this)
        binding.btnAnadirDireccion.setOnClickListener(this)
        binding.btnGuardar.setOnClickListener(this)

        idContacto = intent.getLongExtra(DetalleActivity.EXTRA_ID_CONTACTO, -1)
        if (idContacto != -1L) {
            cargarContacto()
        }
    }

    // Decide que hacer segun el boton que se ha pulsado
    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.btnAnadirTelefono -> anadirFilaTelefono(null)
            R.id.btnAnadirCorreo -> anadirFilaCorreo(null)
            R.id.btnAnadirDireccion -> anadirFilaDireccion(null)
            R.id.btnGuardar -> guardar()
            R.id.btnQuitar -> quitarFila(v)
        }
    }

    // Pide el contacto a editar y rellena el formulario solo la primera vez
    private fun cargarContacto() {
        val datos = viewModel.obtenerPorId(idContacto)
        datos.observe(this, object : Observer<ContactoConDatos?> {
            // Rellena el formulario y deja de observar para no repetir las filas
            override fun onChanged(value: ContactoConDatos?) {
                if (value != null) {
                    rellenarFormulario(value)
                    datos.removeObserver(this)
                }
            }
        })
    }

    // Escribe los datos del contacto en los campos y crea una fila por cada dato
    private fun rellenarFormulario(datos: ContactoConDatos) {
        binding.etNombre.setText(datos.contacto.nombre)
        binding.etApellidos.setText(datos.contacto.apellidos)
        binding.etEmpresa.setText(datos.contacto.empresa)
        binding.etNotas.setText(datos.contacto.notas)
        for (t in datos.telefonos) {
            anadirFilaTelefono(t)
        }
        for (c in datos.correos) {
            anadirFilaCorreo(c)
        }
        for (d in datos.direcciones) {
            anadirFilaDireccion(d)
        }
    }

    // Añade una fila de telefono, vacia o rellena con el telefono recibido
    private fun anadirFilaTelefono(telefono: Telefono?) {
        val fila = FilaTelefonoBinding.inflate(layoutInflater, binding.llTelefonos, false)
        if (telefono != null) {
            fila.etNumero.setText(telefono.numero)
            fila.etEtiqueta.setText(telefono.etiqueta)
        }
        fila.btnQuitar.setOnClickListener(this)
        binding.llTelefonos.addView(fila.root)
    }

    // Añade una fila de correo, vacia o rellena con el correo recibido
    private fun anadirFilaCorreo(correo: Correo?) {
        val fila = FilaCorreoBinding.inflate(layoutInflater, binding.llCorreos, false)
        if (correo != null) {
            fila.etDireccionCorreo.setText(correo.direccion)
            fila.etEtiqueta.setText(correo.etiqueta)
        }
        fila.btnQuitar.setOnClickListener(this)
        binding.llCorreos.addView(fila.root)
    }

    // Añade una fila de direccion, vacia o rellena con la direccion recibida
    private fun anadirFilaDireccion(direccion: Direccion?) {
        val fila = FilaDireccionBinding.inflate(layoutInflater, binding.llDirecciones, false)
        if (direccion != null) {
            fila.etCalle.setText(direccion.calle)
            fila.etCiudad.setText(direccion.ciudad)
            fila.etCodigoPostal.setText(direccion.codigoPostal)
            fila.etEtiqueta.setText(direccion.etiqueta)
        }
        fila.btnQuitar.setOnClickListener(this)
        binding.llDirecciones.addView(fila.root)
    }

    // Quita del formulario la fila a la que pertenece el boton pulsado
    private fun quitarFila(boton: View) {
        val fila = boton.parent as View
        val contenedor = fila.parent as ViewGroup
        contenedor.removeView(fila)
    }

    // Convierte un texto vacio en null para los campos opcionales
    private fun textoOpcional(texto: String): String? {
        val limpio = texto.trim()
        return if (limpio.isEmpty()) null else limpio
    }

    // Lee las filas de telefonos del formulario y las convierte en objetos Telefono
    private fun leerTelefonos(): List<Telefono> {
        val lista = ArrayList<Telefono>()
        for (i in 0 until binding.llTelefonos.childCount) {
            val fila = FilaTelefonoBinding.bind(binding.llTelefonos.getChildAt(i))
            val numero = fila.etNumero.text.toString().trim()
            if (numero.isNotEmpty()) {
                val etiqueta = fila.etEtiqueta.text.toString().trim()
                lista.add(Telefono(contactoId = 0, numero = numero, etiqueta = etiqueta))
            }
        }
        return lista
    }

    // Lee las filas de correos del formulario y las convierte en objetos Correo
    private fun leerCorreos(): List<Correo> {
        val lista = ArrayList<Correo>()
        for (i in 0 until binding.llCorreos.childCount) {
            val fila = FilaCorreoBinding.bind(binding.llCorreos.getChildAt(i))
            val direccion = fila.etDireccionCorreo.text.toString().trim()
            if (direccion.isNotEmpty()) {
                val etiqueta = fila.etEtiqueta.text.toString().trim()
                lista.add(Correo(contactoId = 0, direccion = direccion, etiqueta = etiqueta))
            }
        }
        return lista
    }

    // Lee las filas de direcciones del formulario y las convierte en objetos Direccion
    private fun leerDirecciones(): List<Direccion> {
        val lista = ArrayList<Direccion>()
        for (i in 0 until binding.llDirecciones.childCount) {
            val fila = FilaDireccionBinding.bind(binding.llDirecciones.getChildAt(i))
            val calle = fila.etCalle.text.toString().trim()
            if (calle.isNotEmpty()) {
                lista.add(
                    Direccion(
                        contactoId = 0,
                        calle = calle,
                        ciudad = fila.etCiudad.text.toString().trim(),
                        codigoPostal = fila.etCodigoPostal.text.toString().trim(),
                        etiqueta = fila.etEtiqueta.text.toString().trim()
                    )
                )
            }
        }
        return lista
    }


    private fun correosValidos(): Boolean {
        var validos = true
        for (i in 0 until binding.llCorreos.childCount) {
            val fila = FilaCorreoBinding.bind(binding.llCorreos.getChildAt(i))
            val direccion = fila.etDireccionCorreo.text.toString().trim()
            if (direccion.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(direccion).matches()) {
                fila.etDireccionCorreo.error = getString(R.string.correo_no_valido)
                validos = false
            }
        }
        return validos
    }
    // Comprueba el nombre y guarda el contacto: lo crea si es nuevo o lo actualiza si se edita
// Comprueba el nombre y los correos y guarda el contacto: lo crea si es nuevo o lo actualiza si se edita
    private fun guardar() {
        val nombre = binding.etNombre.text.toString().trim()
        if (nombre.isEmpty()) {
            binding.etNombre.error = getString(R.string.nombre_obligatorio)
        } else if (correosValidos()) {
            val esNuevo = idContacto == -1L
            val contacto = Contacto(
                id = if (esNuevo) 0 else idContacto,
                nombre = nombre,
                apellidos = binding.etApellidos.text.toString().trim(),
                empresa = textoOpcional(binding.etEmpresa.text.toString()),
                notas = textoOpcional(binding.etNotas.text.toString())
            )
            if (esNuevo) {
                viewModel.insertar(contacto, leerTelefonos(), leerCorreos(), leerDirecciones())
            } else {
                viewModel.actualizar(contacto, leerTelefonos(), leerCorreos(), leerDirecciones())
            }
            finish()
        }
    }
}