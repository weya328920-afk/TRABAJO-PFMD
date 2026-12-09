package com.ejemplo.worldcards.ui.study

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.ejemplo.worldcards.R
import com.ejemplo.worldcards.data.local.Card
import com.ejemplo.worldcards.data.repository.FlashcardRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlin.math.sqrt

class StudyFragment : Fragment(), SensorEventListener {

    private lateinit var repository: FlashcardRepository
    private var dueCards: List<Card> = emptyList()
    private var currentIndex = 0
    private var showingFront = true

    // Vistas de tu XML
    private lateinit var tvStudyProgress: TextView
    private lateinit var cvFlashcard: MaterialCardView
    private lateinit var tvCardLabel: TextView
    private lateinit var tvCardContent: TextView
    private lateinit var btnFlipCard: MaterialButton
    private lateinit var layoutEvaluation: LinearLayout
    private lateinit var btnUnknown: MaterialButton
    private lateinit var btnKnown: MaterialButton
    private lateinit var tvEmptyState: TextView

    // Sensor Acelerómetro
    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null
    private var lastShakeTime: Long = 0

    companion object {
        private const val SHAKE_THRESHOLD_G = 2.3f
        private const val SHAKE_COOLDOWN_MS = 800
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_study, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvStudyProgress = view.findViewById(R.id.tvStudyProgress)
        cvFlashcard = view.findViewById(R.id.cvFlashcard)
        tvCardLabel = view.findViewById(R.id.tvCardLabel)
        tvCardContent = view.findViewById(R.id.tvCardContent)
        btnFlipCard = view.findViewById(R.id.btnFlipCard)
        layoutEvaluation = view.findViewById(R.id.layoutEvaluation)
        btnUnknown = view.findViewById(R.id.btnUnknown)
        btnKnown = view.findViewById(R.id.btnKnown)
        tvEmptyState = view.findViewById(R.id.tvEmptyState)

        repository = FlashcardRepository(requireContext())

        // Inicializar acelerómetro
        sensorManager = requireContext().getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        // Girar tanto con el botón como tocando la tarjeta o agitando el móvil
        btnFlipCard.setOnClickListener { flipCard() }
        cvFlashcard.setOnClickListener { flipCard() }

        btnUnknown.setOnClickListener { answerCard(false) }
        btnKnown.setOnClickListener { answerCard(true) }

        val deckId = arguments?.getLong("deckId", -1L) ?: -1L
        loadDeckCards(deckId)
    }

    private fun loadDeckCards(deckId: Long) {
        if (deckId == -1L) {
            showEmptyState("Error: no se recibió un mazo válido.")
            return
        }

        repository.getDueCards(deckId, object : FlashcardRepository.StudyCardsCallback {
            override fun onLoaded(dueCards: List<Card>) {
                if (!isAdded) return
                if (dueCards.isEmpty()) {
                    showEmptyState("¡No hay tarjetas pendientes de repaso por hoy!")
                    return
                }
                this@StudyFragment.dueCards = dueCards
                currentIndex = 0
                showCurrentCard()
            }
        })
    }

    private fun showEmptyState(message: String) {
        tvStudyProgress.visibility = View.GONE
        cvFlashcard.visibility = View.GONE
        btnFlipCard.visibility = View.GONE
        layoutEvaluation.visibility = View.GONE
        tvEmptyState.text = message
        tvEmptyState.visibility = View.VISIBLE
    }

    private fun showCurrentCard() {
        if (currentIndex >= dueCards.size) {
            Toast.makeText(requireContext(), "¡Sesión de estudio completada!", Toast.LENGTH_LONG).show()
            findNavController().popBackStack()
            return
        }

        val card = dueCards[currentIndex]
        showingFront = true

        tvEmptyState.visibility = View.GONE
        tvStudyProgress.visibility = View.VISIBLE
        cvFlashcard.visibility = View.VISIBLE
        btnFlipCard.visibility = View.VISIBLE
        layoutEvaluation.visibility = View.GONE

        tvStudyProgress.text = "Tarjeta ${currentIndex + 1} de ${dueCards.size} · Caja ${card.box}"
        tvCardLabel.text = "PREGUNTA / PAÍS"
        tvCardContent.text = card.front
    }

    private fun flipCard() {
        if (dueCards.isEmpty() || currentIndex >= dueCards.size) return
        val card = dueCards[currentIndex]

        cvFlashcard.animate().rotationY(90f).setDuration(120).withEndAction {
            showingFront = !showingFront
            if (showingFront) {
                tvCardLabel.text = "PREGUNTA / PAÍS"
                tvCardContent.text = card.front
            } else {
                tvCardLabel.text = "RESPUESTA / CAPITAL"
                tvCardContent.text = card.back
                layoutEvaluation.visibility = View.VISIBLE
            }
            cvFlashcard.rotationY = -90f
            cvFlashcard.animate().rotationY(0f).setDuration(120).start()
        }.start()
    }

    private fun answerCard(known: Boolean) {
        val current = dueCards[currentIndex]
        repository.recordReviewResult(current, known)
        currentIndex++
        showCurrentCard()
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

        val gX = event.values[0] / SensorManager.GRAVITY_EARTH
        val gY = event.values[1] / SensorManager.GRAVITY_EARTH
        val gZ = event.values[2] / SensorManager.GRAVITY_EARTH

        val gForce = sqrt(gX * gX + gY * gY + gZ * gZ)
        if (gForce > SHAKE_THRESHOLD_G) {
            val now = System.currentTimeMillis()
            if (now - lastShakeTime > SHAKE_COOLDOWN_MS) {
                lastShakeTime = now
                flipCard()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No necesario
    }
}