package com.ejemplo.worldcards.data.repository

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import com.ejemplo.worldcards.data.local.AppDatabase
import com.ejemplo.worldcards.data.local.Card
import com.ejemplo.worldcards.data.local.Deck
import com.ejemplo.worldcards.data.local.FlashcardDao
import com.ejemplo.worldcards.data.local.User
import com.ejemplo.worldcards.data.remote.RestCountriesApiClient
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.Executors

class FlashcardRepository(context: Context) {

    interface SyncCallback {
        fun onSuccess(newCardsCount: Int)
        fun onError(message: String?)
    }

    interface AuthCallback {
        fun onResult(success: Boolean, errorMessage: String?)
    }

    interface StudyCardsCallback {
        fun onLoaded(dueCards: List<Card>)
    }

    private val dao: FlashcardDao = AppDatabase.getInstance(context).flashcardDao()
    private val apiClient: RestCountriesApiClient = RestCountriesApiClient()
    private val executor = Executors.newFixedThreadPool(2)
    private val mainHandler = Handler(Looper.getMainLooper())

    // --- LECTURA REACTIVA (OFFLINE FIRST) ---
    fun getAllDecks(): LiveData<List<Deck>> = dao.getAllDecks()

    fun getCardsByDeck(deckId: Long): LiveData<List<Card>> = dao.getCardsByDeck(deckId)

    fun getCardById(cardId: Long): LiveData<Card?> = dao.getCardById(cardId)

    // --- SINCRONIZACIÓN API -> ROOM ---
    fun syncRegion(regionName: String, callback: SyncCallback?) {
        executor.execute {
            try {
                val apiSlug = mapRegionToApiSlug(regionName)

                // 1. Descargar primero: si falla, lanza excepción y no crea un mazo vacío
                val fetched = apiClient.fetchCountriesByRegion(apiSlug, 0L)
                if (fetched.isEmpty()) {
                    mainHandler.post { callback?.onError("No se encontraron países para $regionName") }
                    return@execute
                }

                // 2. Crear o reutilizar el mazo solo cuando ya tenemos los países
                val existingDeck = dao.getDeckByNameSync(regionName)
                val deckId = existingDeck?.id
                    ?: dao.insertDeck(Deck(regionName, "API", System.currentTimeMillis()))

                var inserted = 0
                for (c in fetched) {
                    c.deckId = deckId
                    if (dao.insertCard(c) != -1L) {
                        inserted++
                    }
                }

                val count = inserted
                callback?.let {
                    mainHandler.post { it.onSuccess(count) }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                callback?.let {
                    mainHandler.post { it.onError(e.message ?: "Error al sincronizar") }
                }
            }
        }
    }

    private fun mapRegionToApiSlug(regionName: String): String {
        return when (regionName.trim().lowercase(Locale.ROOT)) {
            "europa", "europe" -> "europe"
            "américa", "america", "americas" -> "americas"
            "asia" -> "asia"
            "áfrica", "africa" -> "africa"
            "oceanía", "oceania" -> "oceania"
            else -> regionName.trim().lowercase(Locale.ROOT)
        }
    }

    // --- CRUD USUARIO ---
    fun createUserCard(deckId: Long, front: String, back: String, extraText: String) {
        executor.execute {
            val extraJson = JSONObject().apply {
                put("notes", extraText)
            }
            val card = Card().apply {
                this.deckId = deckId
                this.front = front
                this.back = back
                this.extraInfo = extraJson.toString()
                this.source = "USER"
            }
            dao.insertCard(card)
        }
    }

    fun updateCard(card: Card) {
        executor.execute { dao.updateCard(card) }
    }

    fun deleteCard(card: Card) {
        executor.execute { dao.deleteCard(card) }
    }

    // --- MODO ESTUDIO LEITNER ---
    fun getDueCards(deckId: Long, callback: StudyCardsCallback) {
        executor.execute {
            val due = dao.getDueCardsSync(deckId, System.currentTimeMillis())
            mainHandler.post { callback.onLoaded(due) }
        }
    }

    fun recordReviewResult(card: Card, known: Boolean) {
        executor.execute {
            val oneDayMs = 24L * 60 * 60 * 1000
            if (known) {
                card.box = (card.box + 1).coerceAtMost(3)
                card.nextReview = System.currentTimeMillis() + (card.box * oneDayMs)
            } else {
                card.box = 1
                card.nextReview = System.currentTimeMillis()
            }
            dao.updateCard(card)
        }
    }

    // --- LOGIN LOCAL ---
    fun registerUser(username: String, passwordHash: String, callback: AuthCallback) {
        executor.execute {
            try {
                dao.insertUser(User(username, passwordHash))
                mainHandler.post { callback.onResult(true, null) }
            } catch (e: Exception) {
                mainHandler.post { callback.onResult(false, "El usuario ya existe") }
            }
        }
    }

    fun loginUser(username: String, passwordHash: String, callback: AuthCallback) {
        executor.execute {
            val user = dao.loginSync(username, passwordHash)
            mainHandler.post {
                callback.onResult(user != null, if (user == null) "Credenciales incorrectas" else null)
            }
        }
    }
    fun createCustomDeck(deckName: String) {
        executor.execute {
            dao.insertDeck(Deck(deckName, "USER", System.currentTimeMillis()))
        }
    }
}