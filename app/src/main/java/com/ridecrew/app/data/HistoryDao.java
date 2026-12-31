/*
 * Projet       : Viree
 * Fichier      : HistoryDao.java
 * Description  : Requetes SQL de l'historique des sorties.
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

import com.ridecrew.app.model.HistoryEntry;

import java.util.List;

@Dao
public interface HistoryDao {
    @Query("SELECT * FROM history ORDER BY date_millis DESC, id DESC")
    List<HistoryEntry> all();

    @Insert
    void insert(HistoryEntry entry);

    @Query("UPDATE history SET stars = :stars, surface = :surface, traffic = :traffic WHERE id = :id")
    void rate(int id, int stars, String surface, String traffic);
}
