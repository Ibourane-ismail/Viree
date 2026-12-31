/*
 * Projet       : Viree
 * Fichier      : RideWithMembers.java
 * Description  : Resultat de requete Room : une sortie et ses membres.
 * Responsable(s) :
 *   - Soulaimane Toufiq
 *   - Mohamed Reda Meskine
 *   - Ismail Ibourane
 *   - Mhamed Bentoumia
 */
package com.ridecrew.app.data;

import androidx.room.Embedded;
import androidx.room.Relation;

import com.ridecrew.app.model.Member;
import com.ridecrew.app.model.Ride;

import java.util.List;

/** Room remplit la sortie puis ses membres ; {@link #toRide()} les rassemble dans un seul objet. */
public class RideWithMembers {
    @Embedded
    public Ride ride;
    @Relation(parentColumn = "id", entityColumn = "ride_id")
    public List<Member> members;

    public Ride toRide() {
        ride.members.clear();
        ride.members.addAll(members);
        return ride;
    }
}
