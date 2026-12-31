/*
 * Projet       : Viree
 * Fichier      : Member.java
 * Description  : Modele et table « members » : un membre d'une sortie avec son role (leader, serre-file, membre) et son statut.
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

/** Membre d'un groupe de sortie. Supprime avec sa sortie (cle etrangere en cascade). */
@Entity(tableName = "members",
        foreignKeys = @ForeignKey(entity = Ride.class, parentColumns = "id", childColumns = "ride_id", onDelete = ForeignKey.CASCADE),
        indices = @Index("ride_id"))
public class Member {
    public static final String ROLE_LEADER = "leader";
    public static final String ROLE_SWEEPER = "sweeper";
    public static final String ROLE_MEMBER = "member";

    public static final String INVITED = "invited";
    public static final String ACCEPTED = "accepted";
    public static final String CONFIRMED = "confirmed";
    public static final String DECLINED = "declined";
    public static final String MISSED = "missed";

    @PrimaryKey(autoGenerate = true)
    public int id;
    @ColumnInfo(name = "ride_id")
    public int rideId;
    public final String name;
    public String role;
    public String status;
    public final boolean me;

    public Member(String name, String role, String status, boolean me) {
        this.name = name;
        this.role = role;
        this.status = status;
        this.me = me;
    }

    /** Vrai si le membre a accepte l'invitation. */
    public boolean isIn() {
        return ACCEPTED.equals(status) || CONFIRMED.equals(status);
    }
}
