/*
 * Projet       : Viree
 * Fichier      : MessageDao.java
 * Description  : Requetes SQL des messages du chat.
 * Responsable(s) :
 *   - Soulaimane Toufiq
 *   - Mohamed Reda Meskine
 *   - Ismail Ibourane
 *   - Mhamed Bentoumia
 */
package com.ridecrew.app.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.ridecrew.app.model.ChatMessage;

import java.util.List;

@Dao
public interface MessageDao {
    @Query("SELECT * FROM messages WHERE ride_id = :rideId ORDER BY time, id")
    List<ChatMessage> forRide(int rideId);

    @Insert
    void insert(ChatMessage message);
}
