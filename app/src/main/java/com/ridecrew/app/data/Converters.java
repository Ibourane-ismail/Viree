/*
 * Projet       : Viree
 * Fichier      : Converters.java
 * Description  : Conversions Room : listes de textes et traces (float[]) enregistrees dans une colonne texte.
 * Responsable(s) :
 *   - Soulaimane Toufiq
 *   - Mohamed Reda Meskine
 *   - Ismail Ibourane
 *   - Mhamed Bentoumia
 */
package com.ridecrew.app.data;

import androidx.room.TypeConverter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** SQLite ne connait ni les listes ni les tableaux : on les enregistre sous forme de texte. */
public final class Converters {
    private Converters() { }

    /** Une etape par ligne, comme dans le formulaire de planification. */
    @TypeConverter
    public static String fromLines(List<String> lines) {
        return lines == null ? "" : String.join("\n", lines);
    }

    @TypeConverter
    public static List<String> toLines(String text) {
        return text == null || text.isEmpty() ? new ArrayList<>() : new ArrayList<>(Arrays.asList(text.split("\n")));
    }

    @TypeConverter
    public static String fromTrack(float[] track) {
        StringBuilder sb = new StringBuilder();
        if (track != null) for (float v : track) sb.append(sb.length() == 0 ? "" : ";").append(v);
        return sb.toString();
    }

    @TypeConverter
    public static float[] toTrack(String text) {
        if (text == null || text.isEmpty()) return new float[0];
        String[] parts = text.split(";");
        float[] track = new float[parts.length];
        for (int i = 0; i < parts.length; i++) track[i] = Float.parseFloat(parts[i]);
        return track;
    }
}
