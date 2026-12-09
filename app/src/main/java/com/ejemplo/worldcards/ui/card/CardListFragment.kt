package com.ejemplo.worldcards.ui.card

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ejemplo.worldcards.R
import com.ejemplo.worldcards.data.repository.FlashcardRepository
import com.google.android.material.floatingactionbutton.FloatingActionButton

class CardListFragment : Fragment() {

    private lateinit var repository: FlashcardRepository
    private lateinit var adapter: CountryAdapter
    private var deckId: Long = 0
    private var deckName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        deckId = arguments?.getLong("deckId") ?: 0
        deckName = arguments?.getString("deckName") ?: "Tarjetas"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_card_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = FlashcardRepository(requireContext())

        val tvDeckTitle = view.findViewById<TextView>(R.id.tvDeckTitle)
        val rvCards = view.findViewById<RecyclerView>(R.id.rvCards)
        val fabAddCard = view.findViewById<FloatingActionButton>(R.id.fabAddCard)

        tvDeckTitle.text = deckName

        adapter = CountryAdapter(
            onCardClick = { card ->
                val bundle = Bundle().apply {
                    putLong("cardId", card.id)
                }
                findNavController().navigate(R.id.action_cards_to_detail, bundle)
            },
            onDeleteClick = { card ->
                AlertDialog.Builder(requireContext())
                    .setTitle("Eliminar Tarjeta")
                    .setMessage("¿Estás seguro de que quieres eliminar la tarjeta '${card.front}'?")
                    .setPositiveButton("Eliminar") { _, _ ->
                        repository.deleteCard(card)
                        Toast.makeText(context, "Tarjeta eliminada", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
        )

        rvCards.layoutManager = LinearLayoutManager(context)
        rvCards.adapter = adapter

        repository.getCardsByDeck(deckId).observe(viewLifecycleOwner) { cards ->
            adapter.setCards(cards ?: emptyList())
        }

        fabAddCard.setOnClickListener {
            val bundle = Bundle().apply {
                putLong("deckId", deckId)
                putLong("cardId", -1L)
            }
            findNavController().navigate(R.id.action_cards_to_edit, bundle)
        }
    }
}
