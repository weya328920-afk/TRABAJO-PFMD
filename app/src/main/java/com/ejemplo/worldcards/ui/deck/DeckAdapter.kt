package com.ejemplo.worldcards.ui.deck

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ejemplo.worldcards.R
import com.ejemplo.worldcards.data.local.Deck

class DeckAdapter(
    private val onViewCardsClick: (Deck) -> Unit,
    private val onStudyClick: (Deck) -> Unit
) : RecyclerView.Adapter<DeckAdapter.DeckViewHolder>() {

    private var decks: List<Deck> = emptyList()

    fun setDecks(newDecks: List<Deck>) {
        this.decks = newDecks
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DeckViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_deck, parent, false)
        return DeckViewHolder(view)
    }

    override fun onBindViewHolder(holder: DeckViewHolder, position: Int) {
        val deck = decks[position]
        holder.bind(deck)
    }

    override fun getItemCount(): Int = decks.size

    inner class DeckViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvDeckName: TextView = itemView.findViewById(R.id.tvDeckName)
        private val tvDeckSource: TextView = itemView.findViewById(R.id.tvDeckSource)
        private val btnViewCards: Button = itemView.findViewById(R.id.btnViewCards)
        private val btnStudy: Button = itemView.findViewById(R.id.btnStudy)

        fun bind(deck: Deck) {
            tvDeckName.text = deck.name
            tvDeckSource.text = deck.source
            btnViewCards.setOnClickListener { onViewCardsClick(deck) }
            btnStudy.setOnClickListener { onStudyClick(deck) }
        }
    }
}
