/*
 * Projet       : Viree
 * Fichier      : EmergencyContact.java
 * Description  : Modele et table « contacts » : un contact d'urgence (nom, telephone, contact principal).
 * Responsable(s) :
 *   - Soulaimane Toufiq
 *   - Mohamed Reda Meskine
 *   - Ismail Ibourane
 *   - Mhamed Bentoumia
 */
package com.ridecrew.app.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Personne prevenue par SMS en cas de chute. */
@Entity(tableName = "contacts")
public class EmergencyContact {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public final String name;
    public final String phone;
    @ColumnInfo(name = "is_primary")
    public boolean primary;

    public EmergencyContact(String name, String phone, boolean primary) {
        this.name = name;
        this.phone = phone;
        this.primary = primary;
    }
}
