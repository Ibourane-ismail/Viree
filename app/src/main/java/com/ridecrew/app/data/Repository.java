/*
 * Projet       : Viree
 * Fichier      : Repository.java
 * Description  : Acces aux donnees : operations sur la base Room et execution asynchrone (fil d'arriere-plan puis fil principal).
 * Responsable(s) :
 *   - Soulaimane Toufiq
 *   - Mohamed Reda Meskine
 *   - Ismail Ibourane
 *   - Mhamed Bentoumia
 */
package com.ridecrew.app.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.MainThread;
import androidx.annotation.Nullable;

import com.ridecrew.app.model.ChatMessage;
import com.ridecrew.app.model.EmergencyContact;
import com.ridecrew.app.model.Friend;
import com.ridecrew.app.model.HistoryEntry;
import com.ridecrew.app.model.Member;
import com.ridecrew.app.model.Ride;
import com.ridecrew.app.util.PhoneNumbers;
import com.ridecrew.app.util.Prefs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Seul point d'entree vers la base. Les operations (rides(), addMessage()...) sont synchrones et interdites sur le fil
 * principal : les ecrans passent par {@link #load} (lecture puis affichage) ou {@link #run} (ecriture).
 * Un seul fil d'arriere-plan : une lecture demandee apres une ecriture voit toujours son resultat.
 */
public class Repository {
    public static final int MAX_CONTACTS = 5;

    final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());
    private final AppDatabase db;

    /** Identifiant de la sortie en cours (-1 si aucune). Utilise seulement sur le fil principal. */
    public int activeRideId = -1;

    public Repository(AppDatabase db) {
        this.db = db;
    }

    // ---------------------------------------------------------------- Execution asynchrone
    /** Lit en arriere-plan, puis donne le resultat sur le fil principal. */
    @MainThread
    public <T> void load(Callable<T> query, Consumer<T> onMain) {
        io.execute(() -> {
            final T result;
            try {
                result = query.call();
            } catch (Exception e) {
                throw new IllegalStateException("Lecture de la base impossible", e);
            }
            main.post(() -> onMain.accept(result));
        });
    }

    /** Ecrit en arriere-plan. */
    public void run(Runnable work) {
        io.execute(work);
    }

    /** Attend la fin des ecritures en cours puis ferme la base. */
    public void close() {
        io.execute(db::close);
        io.shutdown();
    }

    // ---------------------------------------------------------------- Donnees d'exemple
    /** Insere les donnees d'exemple au tout premier lancement seulement. */
    public void seedIfNeeded(Context context) {
        if (Prefs.get(context, Prefs.DB_SEEDED, false)) return;
        final long now = System.currentTimeMillis();
        db.runInTransaction(() -> {
            for (Ride r : FakeData.sampleRides(now)) insert(r);
            for (ChatMessage m : FakeData.sampleMessages(now)) db.messages().insert(m);
            for (EmergencyContact c : FakeData.sampleContacts()) db.contacts().insert(c);
            for (HistoryEntry h : FakeData.sampleHistory(now)) db.history().insert(h);
            db.friends().insertAll(FakeData.sampleFriends());
        });
        Prefs.set(context, Prefs.DB_SEEDED, true);
    }

    // ---------------------------------------------------------------- Sorties
    public List<Ride> rides() {
        List<Ride> list = new ArrayList<>();
        for (RideWithMembers r : db.rides().all()) list.add(r.toRide());
        return list;
    }

    /** La sortie demandee, ou null si elle a ete supprimee. */
    @Nullable
    public Ride ride(int id) {
        RideWithMembers r = db.rides().byId(id);
        return r == null ? null : r.toRide();
    }

    /** Sorties et invitations encore d'actualite, de la plus proche a la plus lointaine. */
    public List<Ride> homeRides(long now) {
        List<Ride> list = rides();
        list.removeIf(r -> r.isOver(now));
        return list;
    }

    /** Sortie confirmee la plus proche (ou null). */
    @Nullable
    public Ride nextRide(long now) {
        for (Ride r : homeRides(now)) if (!r.invitation) return r;
        return null;
    }

    private int insert(Ride ride) {
        int id = (int) db.rides().insert(ride);
        for (Member m : ride.members) m.rideId = id;
        db.rides().insertMembers(ride.members);
        return id;
    }

    /** Enregistre une nouvelle sortie avec ses membres et renvoie son identifiant. */
    public int createRide(Ride ride, @Nullable ChatMessage first) {
        return db.runInTransaction(() -> {
            int id = insert(ride);
            addMessage(id, first);
            return id;
        });
    }

    public void deleteRide(int id) {
        db.rides().delete(id);
    }

    public void acceptInvitation(int id, ChatMessage message) {
        db.runInTransaction(() -> {
            db.rides().clearInvitation(id);
            db.rides().setMyStatus(id, Member.ACCEPTED);
            addMessage(id, message);
        });
    }

    public void setMyStatus(int rideId, String status) {
        db.rides().setMyStatus(rideId, status);
    }

    public void setStart(int rideId, long startMillis) {
        db.rides().setStart(rideId, startMillis);
    }

    /** Change l'heure ; tout le monde doit confirmer de nouveau. */
    public void reschedule(int rideId, long startMillis, ChatMessage message) {
        db.runInTransaction(() -> {
            db.rides().setStart(rideId, startMillis);
            db.rides().resetConfirmations(rideId);
            addMessage(rideId, message);
        });
    }

    public void setLateJoin(int rideId, boolean allowed) {
        db.rides().setLateJoin(rideId, allowed);
    }

    /** Un seul serre-file a la fois. */
    public void makeSweeper(int rideId, int memberId) {
        db.runInTransaction(() -> {
            db.rides().clearSweeper(rideId);
            db.rides().makeSweeper(memberId);
        });
    }

    public void removeSweeper(int rideId) {
        db.rides().clearSweeper(rideId);
    }

    /** Termine la sortie et l'ajoute a l'historique. */
    public void finishRide(int rideId, HistoryEntry entry, @Nullable ChatMessage message) {
        db.runInTransaction(() -> {
            db.rides().markFinished(rideId);
            db.history().insert(entry);
            addMessage(rideId, message);
        });
    }

    // ---------------------------------------------------------------- Messages
    public List<ChatMessage> messages(int rideId) {
        return db.messages().forRide(rideId);
    }

    /** Ajoute un message ; sans effet si la sortie n'existe plus. */
    public void addMessage(int rideId, @Nullable ChatMessage message) {
        if (message == null) return;
        db.runInTransaction(() -> {
            if (db.rides().count(rideId) == 0) return;
            message.rideId = rideId;
            db.messages().insert(message);
        });
    }

    // ---------------------------------------------------------------- Amis
    public List<Friend> friends() {
        return db.friends().all();
    }

    /** Recherche exacte par nom d'utilisateur ou numero de telephone. Les motards bloques n'apparaissent jamais. */
    public List<Friend> searchFriends(String query) {
        String username = query.trim().toLowerCase(Locale.ROOT).replace("@", "");
        if (username.isEmpty()) return Collections.emptyList();
        return db.friends().search(username, PhoneNumbers.normalize(query));
    }

    public void setRelation(int friendId, int relation) {
        db.friends().setRelation(friendId, relation);
    }

    // ---------------------------------------------------------------- Contacts d'urgence
    public List<EmergencyContact> contacts() {
        return db.contacts().all();
    }

    /** Le premier contact devient le principal. Renvoie faux si la liste est pleine. */
    public boolean addContact(String name, String phone) {
        return db.runInTransaction(() -> {
            int count = contacts().size();
            if (count >= MAX_CONTACTS) return false;
            db.contacts().insert(new EmergencyContact(name, phone, count == 0));
            return true;
        });
    }

    public void makePrimary(int contactId) {
        db.contacts().makePrimary(contactId);
    }

    /** Il doit toujours rester un contact principal. */
    public void removeContact(int contactId) {
        db.runInTransaction(() -> {
            db.contacts().delete(contactId);
            List<EmergencyContact> left = contacts();
            for (EmergencyContact c : left) if (c.primary) return;
            if (!left.isEmpty()) db.contacts().makePrimary(left.get(0).id);
        });
    }

    // ---------------------------------------------------------------- Historique
    public List<HistoryEntry> history() {
        return db.history().all();
    }

    public void rate(int historyId, int stars, String surface, String traffic) {
        db.history().rate(historyId, stars, surface, traffic);
    }
}
