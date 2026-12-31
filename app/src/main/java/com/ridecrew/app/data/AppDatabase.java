/*
 * Projet       : Viree
 * Fichier      : AppDatabase.java
 * Description  : Base de donnees SQLite de l'application (Room) : tables et acces aux DAO.
 * Responsable(s) :
 *   - Soulaimane Toufiq
 *   - Mohamed Reda Meskine
 *   - Ismail Ibourane
 *   - Mhamed Bentoumia
 */
package com.ridecrew.app.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.ridecrew.app.model.ChatMessage;
import com.ridecrew.app.model.EmergencyContact;
import com.ridecrew.app.model.Friend;
import com.ridecrew.app.model.HistoryEntry;
import com.ridecrew.app.model.Member;
import com.ridecrew.app.model.Ride;

/** Fichier viree.db. Toute modification d'une table demande d'augmenter la version et d'ecrire une migration. */
@Database(version = 1, entities = {Ride.class, Member.class, ChatMessage.class, Friend.class, EmergencyContact.class, HistoryEntry.class})
@TypeConverters(Converters.class)
public abstract class AppDatabase extends RoomDatabase {
    public static final String FILE = "viree.db";

    public abstract RideDao rides();

    public abstract MessageDao messages();

    public abstract FriendDao friends();

    public abstract ContactDao contacts();

    public abstract HistoryDao history();

    public static AppDatabase open(Context context) {
        return Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, FILE).build();
    }
}
