package com.ejemplo.worldcards.ui.deck

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ejemplo.worldcards.R
import com.ejemplo.worldcards.data.repository.FlashcardRepository
import com.google.android.material.floatingactionbutton.FloatingActionButton

class DeckListFragment : Fragment() {

    private lateinit var repository: FlashcardRepository
    private lateinit var adapter: DeckAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_deck_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = FlashcardRepository(requireContext())

        val rvDecks = view.findViewById<RecyclerView>(R.id.rvDecks)
        val btnSyncApi = view.findViewById<Button>(R.id.btnSyncApi)
        val fabAddDeck = view.findViewById<FloatingActionButton>(R.id.fabAddDeck)

        adapter = DeckAdapter(
            onViewCardsClick = { deck ->
                val bundle = Bundle().apply {
                    putLong("deckId", deck.id)
                    putString("deckName", deck.name)
                }
                findNavController().navigate(R.id.action_decks_to_cards, bundle)
            },
            onStudyClick = { deck ->
                val bundle = Bundle().apply {
                    putLong("deckId", deck.id)
                }
                findNavController().navigate(R.id.action_decks_to_study, bundle)
            }
        )

        rvDecks.layoutManager = LinearLayoutManager(requireContext())
        rvDecks.adapter = adapter

        repository.getAllDecks().observe(viewLifecycleOwner) { decks ->
            adapter.setDecks(decks ?: emptyList())
        }

        btnSyncApi.setOnClickListener {
            showSyncRegionDialog()
        }

        fabAddDeck.setOnClickListener {
            showAddCustomDeckDialog()
        }
    }

    private fun showSyncRegionDialog() {
        val regions = arrayOf("Europe", "Americas", "Asia", "Africa", "Oceania")
        AlertDialog.Builder(requireContext())
            .setTitle("Selecciona Región a Sincronizar")
            .setItems(regions) { _, which ->
                val region = regions[which]
                Toast.makeText(requireContext(), "Sincronizando $region...", Toast.LENGTH_SHORT).show()
                repository.syncRegion(region, object : FlashcardRepository.SyncCallback {
                    override fun onSuccess(newCardsCount: Int) {
                        if (!isAdded()) return
                        Toast.makeText(
                            requireContext(),
                            "¡Sincronizado! $newCardsCount tarjetas añadidas.",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    override fun onError(message: String?) {
                        if (!isAdded()) return
                        Toast.makeText(requireContext(), "Error: $message", Toast.LENGTH_LONG).show()
                    }
                })
            }
            .show()
    }

    private fun showAddCustomDeckDialog() {
        val input = EditText(requireContext()).apply {
            hint = "Nombre del mazo"
        }
        AlertDialog.Builder(requireContext())
            .setTitle("Nuevo Mazo de Usuario")
            .setView(input)
            .setPositiveButton("Crear") { _, _ ->
                val deckName = input.text.toString().trim()
                if (deckName.isNotEmpty()) {
                    repository.createCustomDeck(deckName)
                    Toast.makeText(requireContext(), "Mazo '$deckName' creado", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}