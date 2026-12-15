package com.example.navview_11

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.navview_11.adapters.RevistaAdapter
import com.example.navview_11.api.Api
import com.example.navview_11.models.Revista

class RevistasFragment : Fragment(R.layout.fragment_lista) {
    private val datos = mutableListOf<Revista>()
    private lateinit var adaptador: RevistaAdapter
    private lateinit var estado: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        estado = view.findViewById(R.id.estado)
        adaptador = RevistaAdapter(datos) { r ->
            findNavController().navigate(
                R.id.action_revistas_to_issues,
                bundleOf("journal_id" to r.id)
            )
        }
        view.findViewById<RecyclerView>(R.id.lista).apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = adaptador
        }
        estado.setOnClickListener { cargar() }
        cargar()
    }

    private fun cargar() {
        estado.text = "Cargando revistas…"
        Api.cancelar(requireContext(), this)
        Api.get(requireContext(), this, "journals.php", { arr ->
            datos.clear()
            for (i in 0 until arr.length())
                arr.optJSONObject(i)?.let { datos.add(Revista.desde(it)) }
            adaptador.notifyDataSetChanged()
            estado.text = if (datos.isEmpty()) "Sin revistas · Tocar para actualizar"
            else "${datos.size} revistas · Tocar para actualizar"
        }, { estado.text = "$it · Tocar para reintentar" })
    }

    override fun onDestroyView() {
        Api.cancelar(requireContext(), this)
        super.onDestroyView()
    }
}
