/*
 * Projet       : Viree
 * Fichier      : Friend.java
 * Description  : Modele et table « friends » : un motard (nom, nom d'utilisateur, ville, telephone) avec son etat de relation.
 * Responsable(s) :
 *   - Soulaimane Toufiq
 *   - Mohamed Reda Meskine
 *   - Ismail Ibourane
 *   - Mhamed Bentoumia
 */
package com.ridecrew.app.model;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Un motard de la liste d'amis ou des resultats de recherche. L'annuaire fictif est dans la meme table, avec la relation NONE. */
@Entity(tableName = "friends", indices = @Index(value = "username", unique = true))
public class Friend {
    public static final int FRIEND = 0;
    public static final int REQUEST_SENT = 1;
    public static final int REQUEST_RECEIVED = 2;
    public static final int BLOCKED = 3;
    /** Resultat de recherche : pas encore ami. */
    public static final int NONE = 4;

    @PrimaryKey(autoGenerate = true)
    public int id;
    public final String name;
    public final String username;
    public final String city;
    /** Numero normalise (voir PhoneNumbers), chaine vide si inconnu. */
    public final String phone;
    public int relation;

    public Friend(String name, String username, String city, String phone, int relation) {
        this.name = name;
        this.username = username;
        this.city = city;
        this.phone = phone;
        this.relation = relation;
    }

    public String initial() {
        return name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
    }
}
