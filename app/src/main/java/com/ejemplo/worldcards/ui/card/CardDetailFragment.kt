package com.ejemplo.worldcards.ui.card

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.ejemplo.worldcards.R
import com.ejemplo.worldcards.data.repository.FlashcardRepository
import org.json.JSONObject

class CardDetailFragment : Fragment() {

    private lateinit var repository: FlashcardRepository
    private var cardId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cardId = arguments?.getLong("cardId") ?: 0
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_card_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = FlashcardRepository(requireContext())

        val tvCountryName = view.findViewById<TextView>(R.id.tvCountryName)
        val tvCapital = view.findViewById<TextView>(R.id.tvCapital)
        val tvRegion = view.findViewById<TextView>(R.id.tvRegion)
        val tvPopulation = view.findViewById<TextView>(R.id.tvPopulation)
        val tvLanguages = view.findViewById<TextView>(R.id.tvLanguages)
        val tvCurrency = view.findViewById<TextView>(R.id.tvCurrency)

        repository.getCardById(cardId).observe(viewLifecycleOwner) { card ->
            card?.let {
                tvCountryName.text = it.front
                tvCapital.text = "Capital: ${it.back}"

                it.extraInfo?.let { extra ->
                    try {
                        val json = JSONObject(extra)
                        tvRegion.text = "Región: ${json.optString("region", "-")} (${json.optString("subregion", "-")})"
                        tvPopulation.text = "Población: ${json.optLong("population", 0)}"
                        tvLanguages.text = "Idiomas: ${json.optString("languages", "-")}"
                        tvCurrency.text = "Moneda: ${json.optString("currency", "-")}"
                    } catch (e: Exception) {
                        tvRegion.text = "Información extra: $extra"
                    }
                }
            }
        }
    }
}
