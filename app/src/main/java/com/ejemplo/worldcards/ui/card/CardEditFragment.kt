package com.ejemplo.worldcards.ui.card

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.ejemplo.worldcards.R
import com.ejemplo.worldcards.data.repository.FlashcardRepository
import com.google.android.material.textfield.TextInputEditText

class CardEditFragment : Fragment() {

    private lateinit var repository: FlashcardRepository
    private var deckId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        deckId = arguments?.getLong("deckId") ?: 0
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_card_edit, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = FlashcardRepository(requireContext())

        val etFront = view.findViewById<TextInputEditText>(R.id.etFront)
        val etBack = view.findViewById<TextInputEditText>(R.id.etBack)
        val etExtra = view.findViewById<TextInputEditText>(R.id.etExtra)
        val btnSaveCard = view.findViewById<Button>(R.id.btnSaveCard)

        btnSaveCard.setOnClickListener {
            val front = etFront.text?.toString()?.trim() ?: ""
            val back = etBack.text?.toString()?.trim() ?: ""
            val extra = etExtra.text?.toString()?.trim() ?: ""

            if (front.isEmpty() || back.isEmpty()) {
                Toast.makeText(context, "Por favor completa el frente y reverso", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            repository.createUserCard(deckId, front, back, extra)
            Toast.makeText(context, "Tarjeta creada con éxito", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }
}
