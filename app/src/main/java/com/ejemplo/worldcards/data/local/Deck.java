package com.ejemplo.worldcards.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "decks")
public class Deck {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String name;
    public String source;
    public long createdAt;

    public Deck(String name, String source, long createdAt) {
        this.name = name;
        this.source = source;
        this.createdAt = createdAt;
    }
}
