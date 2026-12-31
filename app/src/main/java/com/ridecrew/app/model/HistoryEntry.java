/*
 * Projet       : Viree
 * Fichier      : HistoryEntry.java
 * Description  : Modele et table « history » : une sortie terminee de l'historique (distance, duree, vitesse max, trace, note).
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

/** Ligne de l'historique des sorties. */
@Entity(tableName = "history")
public class HistoryEntry {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public final String title;
    public final String mode;
    @ColumnInfo(name = "date_millis")
    public final long dateMillis;
    @ColumnInfo(name = "distance_km")
    public final double distanceKm;
    @ColumnInfo(name = "duration_min")
    public final int durationMin;
    @ColumnInfo(name = "top_speed_kmh")
    public final int topSpeedKmh;
    public final float[] track;
    public int stars;
    public String surface = "";
    public String traffic = "";

    public HistoryEntry(String title, String mode, long dateMillis, double distanceKm, int durationMin,
                        int topSpeedKmh, float[] track) {
        this.title = title;
        this.mode = mode;
        this.dateMillis = dateMillis;
        this.distanceKm = distanceKm;
        this.durationMin = durationMin;
        this.topSpeedKmh = topSpeedKmh;
        this.track = track;
    }
}
