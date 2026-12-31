/*
 * Projet       : Viree
 * Fichier      : PhoneNumbers.java
 * Description  : Normalisation des numeros de telephone, pour comparer 0612..., +212 6 12... et 00212...
 * Responsable(s) :
 *   - Soulaimane Toufiq
 *   - Mohamed Reda Meskine
 *   - Ismail Ibourane
 *   - Mhamed Bentoumia
 */
package com.ridecrew.app.util;

import androidx.annotation.Nullable;

/** Numeros au format international sans signe : 212612345678. Un numero local (06...) est considere comme marocain. */
public final class PhoneNumbers {
    private static final String MOROCCO = "212";

    private PhoneNumbers() { }

    /** Renvoie une chaine vide si le texte n'est pas un numero de telephone. */
    public static String normalize(@Nullable String text) {
        if (text == null) return "";
        String s = text.replaceAll("[\\s().-]", "");
        if (!s.matches("\\+?[0-9]{8,16}")) return "";
        if (s.startsWith("+")) s = s.substring(1);
        else if (s.startsWith("00")) s = s.substring(2);
        else if (s.startsWith("0")) s = MOROCCO + s.substring(1);
        // +212 (0)6... : le zero local ne se compose pas apres l'indicatif.
        return s.startsWith(MOROCCO + "0") ? MOROCCO + s.substring(4) : s;
    }
}
