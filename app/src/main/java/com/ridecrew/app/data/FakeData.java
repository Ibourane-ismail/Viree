/*
 * Projet       : Viree
 * Fichier      : FakeData.java
 * Description  : Donnees d'exemple de la base (amis, contacts, sorties, messages, historique) et routes fictives.
 * Responsable(s) :
 *   - Soulaimane Toufiq
 *   - Mohamed Reda Meskine
 *   - Ismail Ibourane
 *   - Mhamed Bentoumia
 */
package com.ridecrew.app.data;

import com.ridecrew.app.model.ChatMessage;
import com.ridecrew.app.model.EmergencyContact;
import com.ridecrew.app.model.Friend;
import com.ridecrew.app.model.HistoryEntry;
import com.ridecrew.app.model.Member;
import com.ridecrew.app.model.Ride;
import com.ridecrew.app.model.RouteOption;

import java.util.ArrayList;
import java.util.List;

/**
 * Donnees d'exemple inserees dans la base au premier lancement (voir Repository.seedIfNeeded), et valeurs fictives qui
 * restent calculees dans le code : lieux proposes, routes candidates et traces des cartes.
 */
public final class FakeData {
    public static final String MODE_FASTEST = "fastest";
    public static final String MODE_MOUNTAIN = "mountain";
    public static final String MODE_EMPTY = "empty";
    public static final String MODE_CURVY = "curvy";
    public static final String MODE_OFFROAD = "offroad";

    private static final long HOUR = 3600_000L;
    private static final long DAY = 24 * HOUR;

    public static final String[] PLACES = {
            "Vallée de l’Ourika", "Désert d’Agafay", "Essaouira", "Imlil", "Tizi n’Tichka",
            "Cascades d’Ouzoud", "Oukaïmeden", "Asni", "Aït Ben Haddou"};
    public static final String[] START_POINTS = {
            "Ma position actuelle", "Marrakech, Guéliz", "Marrakech, Médina", "Aéroport de Marrakech"};

    private FakeData() { }

    static List<Friend> sampleFriends() {
        List<Friend> friends = new ArrayList<>();
        friends.add(new Friend("Yassine", "yassine_r", "Marrakech", "212661112233", Friend.FRIEND));
        friends.add(new Friend("Sara", "sara_m", "Casablanca", "212662223344", Friend.FRIEND));
        friends.add(new Friend("Omar", "omar99", "Marrakech", "212663334455", Friend.FRIEND));
        friends.add(new Friend("Layla", "layla_b", "Rabat", "212664445566", Friend.FRIEND));
        friends.add(new Friend("Nadia", "nadia_k", "Agadir", "212665556677", Friend.REQUEST_RECEIVED));
        // Annuaire : motards que l'on peut trouver par la recherche.
        friends.add(new Friend("Karim", "karim_t", "Fès", "212666667788", Friend.NONE));
        friends.add(new Friend("Meriem", "meriem_a", "Tanger", "212667778899", Friend.NONE));
        friends.add(new Friend("Hamza", "hamza_s", "Ouarzazate", "212668889900", Friend.NONE));
        return friends;
    }

    static List<EmergencyContact> sampleContacts() {
        List<EmergencyContact> contacts = new ArrayList<>();
        contacts.add(new EmergencyContact("Maman", "+212 661 234 567", true));
        contacts.add(new EmergencyContact("Frère", "+212 662 345 678", false));
        return contacts;
    }

    static List<Ride> sampleRides(long now) {
        List<Ride> rides = new ArrayList<>();
        Ride r1 = new Ride(1, "Sortie à l’aube vers l’Ourika", atHour(now, 2, 7, 30), MODE_MOUNTAIN,
                "Marrakech", "Vallée de l’Ourika");
        r1.meetingPoint = "Station-service, route de l’Ourika";
        r1.stops.add("Plein avant le départ");
        r1.stops.add("Pause café à mi-chemin");
        r1.distanceKm = 62;
        r1.durationMin = 95;
        r1.members.add(new Member("Moi", Member.ROLE_LEADER, Member.ACCEPTED, true));
        r1.members.add(new Member("Sara", Member.ROLE_SWEEPER, Member.CONFIRMED, false));
        r1.members.add(new Member("Yassine", Member.ROLE_MEMBER, Member.CONFIRMED, false));
        r1.members.add(new Member("Omar", Member.ROLE_MEMBER, Member.INVITED, false));
        rides.add(r1);

        Ride r2 = new Ride(2, "Soirée hors-piste à Agafay", atHour(now, 3, 16, 0), MODE_OFFROAD,
                "Marrakech", "Désert d’Agafay");
        r2.invitation = true;
        r2.inviter = "Yassine";
        r2.meetingPoint = "Rond-point au bout de la route d’Agafay";
        r2.distanceKm = 85;
        r2.durationMin = 140;
        r2.members.add(new Member("Yassine", Member.ROLE_LEADER, Member.ACCEPTED, false));
        r2.members.add(new Member("Moi", Member.ROLE_MEMBER, Member.INVITED, true));
        r2.members.add(new Member("Sara", Member.ROLE_MEMBER, Member.ACCEPTED, false));
        rides.add(r2);

        Ride r3 = new Ride(3, "Balade côtière vers Essaouira", atHour(now, 9, 9, 0), MODE_FASTEST,
                "Marrakech", "Essaouira");
        r3.meetingPoint = "Aéroport de Marrakech";
        r3.distanceKm = 176;
        r3.durationMin = 150;
        r3.members.add(new Member("Moi", Member.ROLE_LEADER, Member.ACCEPTED, true));
        r3.members.add(new Member("Layla", Member.ROLE_MEMBER, Member.ACCEPTED, false));
        rides.add(r3);
        return rides;
    }

    static List<ChatMessage> sampleMessages(long now) {
        List<ChatMessage> chat = new ArrayList<>();
        chat.add(message(1, new ChatMessage(ChatMessage.SYSTEM, "", "Groupe créé", now - 5 * HOUR, false)));
        chat.add(message(1, new ChatMessage(ChatMessage.TEXT, "Yassine", "On se retrouve à la station-service sur la route de l’Ourika ?", now - 4 * HOUR, false)));
        chat.add(message(1, new ChatMessage(ChatMessage.TEXT, "Sara", "Ça me va. Je serai là 10 minutes en avance.", now - 3 * HOUR, false)));
        chat.add(message(1, new ChatMessage(ChatMessage.SYSTEM, "", "Sara a confirmé sa présence", now - 2 * HOUR, false)));
        chat.add(message(1, new ChatMessage(ChatMessage.TEXT, "Vous", "À tout à l’heure.", now - HOUR, true)));
        chat.add(message(2, new ChatMessage(ChatMessage.SYSTEM, "", "Groupe créé", now - 2 * HOUR, false)));
        chat.add(message(3, new ChatMessage(ChatMessage.SYSTEM, "", "Groupe créé", now - HOUR, false)));
        return chat;
    }

    private static ChatMessage message(int rideId, ChatMessage m) {
        m.rideId = rideId;
        return m;
    }

    static List<HistoryEntry> sampleHistory(long now) {
        List<HistoryEntry> history = new ArrayList<>();
        HistoryEntry h1 = new HistoryEntry("Boucle du Tizi n’Tichka", MODE_CURVY, now - 6 * DAY, 142.5, 205, 96, route(0.12f, 1.3f, 2.2f));
        h1.stars = 5;
        h1.surface = "good";
        h1.traffic = "quiet";
        history.add(h1);
        history.add(new HistoryEntry("Coucher de soleil au lac Takerkoust", MODE_FASTEST, now - 13 * DAY, 58.2, 70, 112, route(0.05f, 0.6f, 1.1f)));
        history.add(new HistoryEntry("Journée gravel à Imlil", MODE_OFFROAD, now - 27 * DAY, 96.8, 190, 64, route(0.16f, 2.1f, 3.3f)));
        return history;
    }

    private static long atHour(long now, int daysAhead, int hour, int minute) {
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.setTimeInMillis(now + daysAhead * DAY);
        c.set(java.util.Calendar.HOUR_OF_DAY, hour);
        c.set(java.util.Calendar.MINUTE, minute);
        c.set(java.util.Calendar.SECOND, 0);
        c.set(java.util.Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    /** Trace sinueuse normalisee (0..1) du bas gauche vers le haut droite, utilisee pour les cartes fictives. */
    public static float[] route(float amplitude, float phase, float frequency) {
        int n = 48;
        float[] xy = new float[n * 2];
        for (int i = 0; i < n; i++) {
            float t = i / (float) (n - 1);
            float x = 0.22f + 0.56f * t + amplitude * (float) Math.sin(t * Math.PI * frequency + phase);
            float y = 0.95f - 0.9f * t;
            xy[i * 2] = Math.max(0.04f, Math.min(0.96f, x));
            xy[i * 2 + 1] = y;
        }
        return xy;
    }

    /** Trois routes candidates pour le mode choisi : la meilleure en premier, avec la raison du choix. */
    public static List<RouteOption> routeOptions(String mode, double baseKm) {
        List<RouteOption> list = new ArrayList<>();
        switch (mode) {
            case MODE_MOUNTAIN:
                list.add(new RouteOption("Par Asni et le Tizi", baseKm, (int) (baseKm * 1.55), "840 m de dénivelé, 31 virages pour 10 km", route(0.14f, 0.4f, 2.4f), true));
                list.add(new RouteOption("Route de la vallée", baseKm * 0.92, (int) (baseKm * 1.2), "Plus plat : 310 m de dénivelé seulement", route(0.06f, 1.2f, 1.2f), false));
                list.add(new RouteOption("Boucle des villages", baseKm * 1.15, (int) (baseKm * 1.8), "Raide, avec 38 % de route principale chargée", route(0.1f, 2.4f, 1.8f), false));
                break;
            case MODE_OFFROAD:
                list.add(new RouteOption("Piste d’Agafay", baseKm, (int) (baseKm * 1.7), "62 % non revêtu, 210 m de dénivelé", route(0.12f, 0.9f, 2.0f), true));
                list.add(new RouteOption("Mélange gravier et bitume", baseKm * 0.95, (int) (baseKm * 1.4), "Seulement 28 % non revêtu", route(0.07f, 1.7f, 1.4f), false));
                list.add(new RouteOption("Route goudronnée", baseKm * 0.9, (int) (baseKm * 1.1), "Aucun tronçon non revêtu", route(0.03f, 2.5f, 1.0f), false));
                break;
            case MODE_EMPTY:
                list.add(new RouteOption("Routes secondaires", baseKm * 1.08, (int) (baseKm * 1.5), "Sans autoroute, 12 % de routes principales", route(0.1f, 0.2f, 1.7f), true));
                list.add(new RouteOption("Routes mixtes", baseKm, (int) (baseKm * 1.3), "35 % de routes principales", route(0.07f, 1.1f, 1.3f), false));
                list.add(new RouteOption("Autoroute", baseKm * 0.95, (int) (baseKm * 1.05), "Surtout de l’autoroute, très fréquentée", route(0.02f, 2.0f, 1.0f), false));
                break;
            case MODE_CURVY:
                list.add(new RouteOption("Col sinueux", baseKm * 1.05, (int) (baseKm * 1.6), "46 virages pour 10 km, 20 % de routes principales", route(0.15f, 0.7f, 2.8f), true));
                list.add(new RouteOption("Collines ondulées", baseKm, (int) (baseKm * 1.3), "22 virages pour 10 km", route(0.08f, 1.5f, 1.6f), false));
                list.add(new RouteOption("Ligne droite", baseKm * 0.93, (int) (baseKm * 1.1), "9 virages pour 10 km", route(0.03f, 2.2f, 1.0f), false));
                break;
            default:
                list.add(new RouteOption("Itinéraire direct", baseKm * 0.93, (int) (baseKm * 1.05), "Le plus rapide : " + (int) (baseKm * 1.05) + " min", route(0.03f, 0.5f, 1.0f), true));
                list.add(new RouteOption("Détour touristique", baseKm * 1.06, (int) (baseKm * 1.35), "13 min de plus", route(0.09f, 1.4f, 1.5f), false));
                list.add(new RouteOption("Routes secondaires", baseKm * 1.12, (int) (baseKm * 1.6), "28 min de plus", route(0.12f, 2.3f, 2.0f), false));
                break;
        }
        return list;
    }
}
