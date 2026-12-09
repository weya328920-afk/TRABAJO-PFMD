package com.ejemplo.worldcards.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface FlashcardDao {
    @Insert
    long insertDeck(Deck deck);

    @Query("SELECT * FROM decks ORDER BY createdAt DESC")
    LiveData<List<Deck>> getAllDecks();

    @Query("SELECT * FROM decks WHERE name = :name LIMIT 1")
    Deck getDeckByNameSync(String name);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insertCard(Card card);

    @Update
    void updateCard(Card card);

    @Delete
    void deleteCard(Card card);

    @Query("SELECT * FROM cards WHERE deckId = :deckId ORDER BY front ASC")
    LiveData<List<Card>> getCardsByDeck(long deckId);

    @Query("SELECT * FROM cards WHERE id = :cardId LIMIT 1")
    LiveData<Card> getCardById(long cardId);

    @Query("SELECT * FROM cards WHERE remoteId = :remoteId LIMIT 1")
    Card getCardByRemoteIdSync(String remoteId);

    @Query("SELECT * FROM cards WHERE deckId = :deckId AND nextReview <= :now ORDER BY box ASC")
    List<Card> getDueCardsSync(long deckId, long now);

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insertUser(User user);

    @Query("SELECT * FROM users WHERE username = :username AND passwordHash = :passwordHash LIMIT 1")
    User loginSync(String username, String passwordHash);
}
