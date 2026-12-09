package com.example.gestorcontactos

import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.example.gestorcontactos.databinding.ActivityDetalleBinding
import com.example.gestorcontactos.dominio.Contacto
import com.example.gestorcontactos.dominio.ContactoConDatos
import com.example.gestorcontactos.dominio.Correo
import com.example.gestorcontactos.dominio.Direccion
import com.example.gestorcontactos.dominio.Telefono
import com.example.gestorcontactos.viewmodel.FabricaViewModelContactos
import com.example.gestorcontactos.viewmodel.ViewModelContactos

class DetalleActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var binding: ActivityDetalleBinding
    private lateinit var viewModel: ViewModelContactos
    private var idContacto: Long = -1
    private var contactoActual: Contacto? = null

    companion object {
        const val EXTRA_ID_CONTACTO = "id_contacto"
    }

    // Recibe el id del contacto y muestra sus datos, actualizandose si cambian
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val repositorio = (application as AplicacionGestor).repositorio
        val fabrica = FabricaViewModelContactos(repositorio)
        viewModel = ViewModelProvider(this, fabrica)[ViewModelContactos::class.java]

        idContacto = intent.getLongExtra(EXTRA_ID_CONTACTO, -1)
        viewModel.obtenerPorId(idContacto).observe(this, object : Observer<ContactoConDatos?> {
            // Pinta el contacto cuando llegan sus datos
            override fun onChanged(value: ContactoConDatos?) {
                if (value != null) {
                    mostrar(value)
                }
            }
        })

        binding.btnEditar.setOnClickListener(this)
        binding.btnBorrar.setOnClickListener(this)
    }

    // Decide que hacer segun el boton pulsado: editar o borrar
    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.btnEditar -> abrirEdicion()
            R.id.btnBorrar -> confirmarBorrado()
        }
    }

    // Abre el formulario en modo edicion pasandole el id del contacto
    private fun abrirEdicion() {
        val intent = Intent(this, FormularioActivity::class.java)
        intent.putExtra(EXTRA_ID_CONTACTO, idContacto)
        startActivity(intent)
    }

    // Muestra un dialogo de confirmacion antes de borrar el contacto
    private fun confirmarBorrado() {
        val constructor = AlertDialog.Builder(this)
        constructor.setTitle(R.string.titulo_borrar_contacto)
        constructor.setMessage(R.string.mensaje_borrar_contacto)
        constructor.setPositiveButton(R.string.borrar, object : DialogInterface.OnClickListener {
            // Borra el contacto cuando el usuario confirma
            override fun onClick(dialog: DialogInterface?, which: Int) {
                borrarContacto()
            }
        })
        constructor.setNegativeButton(R.string.cancelar, null)
        constructor.show()
    }

    // Borra el contacto mostrado y cierra la pantalla de detalle
    private fun borrarContacto() {
        val contacto = contactoActual
        if (contacto != null) {
            viewModel.borrar(contacto)
            finish()
        }
    }

    // Escribe en pantalla todos los datos del contacto
    private fun mostrar(datos: ContactoConDatos) {
        val contacto = datos.contacto
        contactoActual = contacto
        binding.tvNombreCompleto.text = contacto.nombre + " " + contacto.apellidos

        if (contacto.empresa == null) {
            binding.tvEmpresa.visibility = View.GONE
        } else {
            binding.tvEmpresa.visibility = View.VISIBLE
            binding.tvEmpresa.text = getString(R.string.prefijo_empresa) + contacto.empresa
        }

        if (contacto.notas == null) {
            binding.tvNotas.visibility = View.GONE
        } else {
            binding.tvNotas.visibility = View.VISIBLE
            binding.tvNotas.text = getString(R.string.prefijo_notas) + contacto.notas
        }

        binding.tvTelefonos.text = textoTelefonos(datos.telefonos)
        binding.tvCorreos.text = textoCorreos(datos.correos)
        binding.tvDirecciones.text = textoDirecciones(datos.direcciones)
    }

    // Añade la etiqueta delante del dato, o deja solo el dato si no hay etiqueta
    private fun conEtiqueta(dato: String, etiqueta: String): String {
        return if (etiqueta.isEmpty()) dato else etiqueta + ": " + dato
    }

    // Une todos los telefonos en un texto con una linea por telefono
    private fun textoTelefonos(lista: List<Telefono>): String {
        val texto = StringBuilder()
        for (t in lista) {
            texto.append(conEtiqueta(t.numero, t.etiqueta)).append("\n")
        }
        return if (lista.isEmpty()) getString(R.string.sin_datos) else texto.toString().trim()
    }

    // Une todos los correos en un texto con una linea por correo
    private fun textoCorreos(lista: List<Correo>): String {
        val texto = StringBuilder()
        for (c in lista) {
            texto.append(conEtiqueta(c.direccion, c.etiqueta)).append("\n")
        }
        return if (lista.isEmpty()) getString(R.string.sin_datos) else texto.toString().trim()
    }

    // Une todas las direcciones en un texto con una linea por direccion
    private fun textoDirecciones(lista: List<Direccion>): String {
        val texto = StringBuilder()
        for (d in lista) {
            val completa = d.calle + ", " + d.codigoPostal + " " + d.ciudad
            texto.append(conEtiqueta(completa, d.etiqueta)).append("\n")
        }
        return if (lista.isEmpty()) getString(R.string.sin_datos) else texto.toString().trim()
    }
}