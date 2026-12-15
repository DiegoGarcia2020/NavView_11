package com.example.navview_11

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.navview_11.adapters.IssueAdapter
import com.example.navview_11.api.Api
import com.example.navview_11.models.Issue

class IssuesFragment : Fragment(R.layout.fragment_lista) {
    private val datos = mutableListOf<Issue>()
    private lateinit var adaptador: IssueAdapter
    private lateinit var estado: TextView
    private lateinit var journalId: String

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        journalId = arguments?.getString("journal_id").orEmpty()
        if (journalId.isBlank()) { findNavController().popBackStack(); return }
        estado = view.findViewById(R.id.estado)
        adaptador = IssueAdapter(datos) { x ->
            findNavController().navigate(
                R.id.action_issues_to_pubs,
                bundleOf("issue_id" to x.id)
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
        estado.text = "Cargando ediciones…"
        Api.cancelar(requireContext(), this)
        Api.get(requireContext(), this, "issues.php?j_id=${Uri.encode(journalId)}", { arr ->
            datos.clear()
            for (i in 0 until arr.length())
                arr.optJSONObject(i)?.let { datos.add(Issue.desde(it)) }
            adaptador.notifyDataSetChanged()
            estado.text = if (datos.isEmpty()) "Sin ediciones · Reintentar"
            else "${datos.size} ediciones · Tocar para actualizar"
        }, { estado.text = "$it · Tocar para reintentar" })
    }

    override fun onDestroyView() {
        Api.cancelar(requireContext(), this)
        super.onDestroyView()
    }
}
