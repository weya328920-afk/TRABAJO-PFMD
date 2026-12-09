package com.ejemplo.worldcards.data.local;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "cards",
    foreignKeys = @ForeignKey(
        entity = Deck.class,
        parentColumns = "id",
        childColumns = "deckId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("deckId"), @Index(value = {"remoteId"}, unique = true)}
)
public class Card {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long deckId;
    public String remoteId;
    public String front;
    public String back;
    public String imageUrl;
    public String imagePath;
    public String extraInfo;
    public String source;
    public int box;
    public long nextReview;

    public Card() {
        this.box = 1;
        this.nextReview = System.currentTimeMillis();
    }
}
