package com.example.navview_11

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.navview_11.adapters.PublicacionAdapter
import com.example.navview_11.api.Api
import com.example.navview_11.models.Publicacion

class PubsFragment : Fragment(R.layout.fragment_lista) {
    private val datos = mutableListOf<Publicacion>()
    private val adaptador = PublicacionAdapter(datos)
    private lateinit var estado: TextView
    private lateinit var issueId: String

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        issueId = arguments?.getString("issue_id").orEmpty()
        if (issueId.isBlank()) { findNavController().popBackStack(); return }
        estado = view.findViewById(R.id.estado)
        view.findViewById<RecyclerView>(R.id.lista).apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = adaptador
        }
        estado.setOnClickListener { cargar() }
        cargar()
    }

    private fun cargar() {
        estado.text = "Cargando artículos…"
        Api.cancelar(requireContext(), this)
        Api.get(requireContext(), this, "pubs.php?i_id=${Uri.encode(issueId)}", { arr ->
            datos.clear()
            for (i in 0 until arr.length())
                arr.optJSONObject(i)?.let { datos.add(Publicacion.desde(it)) }
            adaptador.notifyDataSetChanged()
            estado.text = if (datos.isEmpty()) "Sin artículos · Reintentar"
            else "${datos.size} artículos · Tocar para actualizar"
        }, { estado.text = "$it · Tocar para reintentar" })
    }

    override fun onDestroyView() {
        Api.cancelar(requireContext(), this)
        super.onDestroyView()
    }
}
