package com.instituto.miagenda

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * Adaptador para gestionar y mostrar la lista de contactos en un RecyclerView,
 * manejando los eventos de clic sobre cada elemento.
 */
class ContactoAdapter(
    private var contactos: List<Contacto>,
    private val onClick: (Contacto) -> Unit
) : RecyclerView.Adapter<ContactoAdapter.ContactoViewHolder>() {

    /**
     * ViewHolder que mantiene las referencias a las vistas de cada elemento de contacto.
     */
    class ContactoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textoNombre: TextView = view.findViewById(R.id.textoNombre)
        val textoTelefono: TextView = view.findViewById(R.id.textoTelefono)
        val textoCategoria: TextView = view.findViewById(R.id.textoCategoria)
        val textoFavorito: TextView = view.findViewById(R.id.textoFavorito)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_contacto, parent, false)
        return ContactoViewHolder(view)
    }

    override fun onBindViewHolder(holder: ContactoViewHolder, position: Int) {
        val contacto = contactos[position]
        holder.textoNombre.text = contacto.nombre
        holder.textoTelefono.text = contacto.telefono
        holder.textoCategoria.text = contacto.categoria
        if (contacto.favorito) {
            holder.textoFavorito.visibility = View.VISIBLE
        } else {
            holder.textoFavorito.visibility = View.GONE
        }
        holder.itemView.setOnClickListener { onClick(contacto) }
    }

    override fun getItemCount(): Int = contactos.size

    fun actualizarLista(nuevaLista: List<Contacto>) {
        contactos = nuevaLista
        notifyDataSetChanged()
    }
}
