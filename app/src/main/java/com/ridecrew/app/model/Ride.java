/*
 * Projet       : Viree
 * Fichier      : Ride.java
 * Description  : Modele et table « rides » : une sortie moto (titre, horaire, mode de route, depart, destination, etapes, membres).
 * Responsable(s) :
 *   - Soulaimane Toufiq
 *   - Mohamed Reda Meskine
 *   - Ismail Ibourane
 *   - Mhamed Bentoumia
 */
package com.ridecrew.app.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.util.ArrayList;
import java.util.List;

/** Une sortie de groupe (« groupe »). Les membres sont dans leur propre table. */
@Entity(tableName = "rides")
public class Ride {
    /** Une sortie reste affichee 12 h apres l'heure du depart : les retardataires peuvent encore rejoindre. */
    public static final long PAST_AFTER_MS = 12 * 3600_000L;

    /** 0 tant que la sortie n'est pas enregistree : la base attribue l'identifiant. */
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String title;
    @ColumnInfo(name = "start_millis")
    public long startMillis;
    public String mode;
    @ColumnInfo(name = "start_name")
    public String startName;
    public String destination;
    @ColumnInfo(name = "meeting_point")
    public String meetingPoint;
    public List<String> stops = new ArrayList<>();
    @Ignore
    public final List<Member> members = new ArrayList<>();
    @ColumnInfo(name = "distance_km")
    public double distanceKm;
    @ColumnInfo(name = "duration_min")
    public int durationMin;
    @ColumnInfo(name = "late_join_allowed")
    public boolean lateJoinAllowed = true;
    /** Vrai tant que l'utilisateur n'a pas repondu a l'invitation. */
    public boolean invitation;
    public String inviter = "";
    /** Vrai quand la sortie est terminee : elle n'apparait plus que dans les discussions et l'historique. */
    public boolean finished;

    public Ride(int id, String title, long startMillis, String mode, String startName, String destination) {
        this.id = id;
        this.title = title;
        this.startMillis = startMillis;
        this.mode = mode;
        this.startName = startName;
        this.destination = destination;
    }

    /** Vrai si la sortie n'a plus rien a faire sur l'accueil : terminee, refusee par l'utilisateur, ou partie depuis longtemps. */
    public boolean isOver(long now) {
        Member me = me();
        boolean declined = me != null && Member.DECLINED.equals(me.status);
        return finished || declined || startMillis + PAST_AFTER_MS < now;
    }

    public int countIn() {
        int n = 0;
        for (Member m : members) if (m.isIn()) n++;
        return n;
    }

    public List<String> pendingNames() {
        List<String> names = new ArrayList<>();
        for (Member m : members) if (Member.INVITED.equals(m.status)) names.add(m.name);
        return names;
    }

    /** Noms des autres motards qui participent (sans l'utilisateur). */
    public List<String> otherRiders() {
        List<String> names = new ArrayList<>();
        for (Member m : members) if (!m.me && m.isIn()) names.add(m.name);
        return names;
    }

    public Member me() {
        for (Member m : members) if (m.me) return m;
        return null;
    }

    public boolean iAmLeader() {
        Member me = me();
        return me != null && Member.ROLE_LEADER.equals(me.role);
    }

    public String memberNames() {
        StringBuilder sb = new StringBuilder();
        for (Member m : members) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(m.me ? "Vous" : m.name);
        }
        return sb.toString();
    }
}
