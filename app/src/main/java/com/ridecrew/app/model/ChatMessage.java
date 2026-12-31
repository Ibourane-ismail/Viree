/*
 * Projet       : Viree
 * Fichier      : ChatMessage.java
 * Description  : Modele et table « messages » : un message du chat de groupe (texte, signal rapide ou message systeme).
 * Responsable(s) :
 *   - Soulaimane Toufiq
 *   - Mohamed Reda Meskine
 *   - Ismail Ibourane
 *   - Mhamed Bentoumia
 */
package com.ridecrew.app.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Message affiche dans la conversation d'une sortie. Supprime avec sa sortie (cle etrangere en cascade). */
@Entity(tableName = "messages",
        foreignKeys = @ForeignKey(entity = Ride.class, parentColumns = "id", childColumns = "ride_id", onDelete = ForeignKey.CASCADE),
        indices = @Index("ride_id"))
public class ChatMessage {
    public static final int TEXT = 0;
    public static final int SIGNAL = 1;
    public static final int SYSTEM = 2;

    @PrimaryKey(autoGenerate = true)
    public int id;
    @ColumnInfo(name = "ride_id")
    public int rideId;
    public final int type;
    public final String sender;
    public final String text;
    public final long time;
    public final boolean own;

    public ChatMessage(int type, String sender, String text, long time, boolean own) {
        this.type = type;
        this.sender = sender;
        this.text = text;
        this.time = time;
        this.own = own;
    }

    /** Message systeme date de maintenant ("La sortie a demarre"...). */
    public static ChatMessage system(String text) {
        return new ChatMessage(SYSTEM, "", text, System.currentTimeMillis(), false);
    }
}
