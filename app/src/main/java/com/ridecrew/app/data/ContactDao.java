/*
 * Projet       : Viree
 * Fichier      : ContactDao.java
 * Description  : Requetes SQL des contacts d'urgence.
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

import com.ridecrew.app.model.EmergencyContact;

import java.util.List;

@Dao
public interface ContactDao {
    @Query("SELECT * FROM contacts ORDER BY id")
    List<EmergencyContact> all();

    @Insert
    void insert(EmergencyContact contact);

    @Query("DELETE FROM contacts WHERE id = :id")
    void delete(int id);

    /** Un seul contact principal : celui dont l'identifiant est donne. */
    @Query("UPDATE contacts SET is_primary = (id = :id)")
    void makePrimary(int id);
}
