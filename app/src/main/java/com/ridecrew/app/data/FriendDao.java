/*
 * Projet       : Viree
 * Fichier      : FriendDao.java
 * Description  : Requetes SQL des amis, demandes, motards bloques et de l'annuaire.
 * Responsable(s) :
 *   - Soulaimane Toufiq
 *   - Mohamed Reda Meskine
 *   - Ismail Ibourane
 *   - Mhamed Bentoumia
 */
package com.ridecrew.app.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.ridecrew.app.model.Friend;

import java.util.List;

@Dao
public interface FriendDao {
    @Query("SELECT * FROM friends ORDER BY id")
    List<Friend> all();

    /** Recherche exacte. Les motards bloques n'apparaissent jamais. */
    @Query("SELECT * FROM friends WHERE relation != " + Friend.BLOCKED
            + " AND (username = :username OR (phone != '' AND phone = :phone)) ORDER BY id")
    List<Friend> search(String username, String phone);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Friend> friends);

    @Query("UPDATE friends SET relation = :relation WHERE id = :id")
    void setRelation(int id, int relation);
}
