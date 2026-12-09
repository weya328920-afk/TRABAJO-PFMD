package com.ejemplo.worldcards.ui.card

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ejemplo.worldcards.R
import com.ejemplo.worldcards.data.local.Card

class CountryAdapter(
    private val onCardClick: (Card) -> Unit,
    private val onDeleteClick: (Card) -> Unit
) : RecyclerView.Adapter<CountryAdapter.CardViewHolder>() {

    private var cards: List<Card> = emptyList()

    fun setCards(newCards: List<Card>) {
        this.cards = newCards
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_card, parent, false)
        return CardViewHolder(view)
    }

    override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
        holder.bind(cards[position])
    }

    override fun getItemCount(): Int = cards.size

    inner class CardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvFront: TextView = itemView.findViewById(R.id.tvCardFront)
        private val tvBack: TextView = itemView.findViewById(R.id.tvCardBack)
        private val tvLeitnerBox: TextView = itemView.findViewById(R.id.tvLeitnerBox)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteCard)

        fun bind(card: Card) {
            tvFront.text = card.front
            tvBack.text = "Capital: ${card.back}"
            tvLeitnerBox.text = "Nivel Leitner: ${card.box}"

            itemView.setOnClickListener { onCardClick(card) }
            btnDelete.setOnClickListener { onDeleteClick(card) }
        }
    }
}
