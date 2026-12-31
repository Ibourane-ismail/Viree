/*
 * Projet       : Viree
 * Fichier      : AlarmScheduler.java
 * Description  : Programme et annule l'alarme de depart de chaque sortie avec AlarmManager.
 * Responsable(s) :
 *   - Soulaimane Toufiq
 *   - Mohamed Reda Meskine
 *   - Ismail Ibourane
 *   - Mhamed Bentoumia
 */
package com.ridecrew.app.util;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.ridecrew.app.activity.HomeActivity;
import com.ridecrew.app.model.Ride;
import com.ridecrew.app.receiver.AlarmReceiver;

import java.util.List;

/**
 * Une alarme par sortie (code de requete = identifiant), a l'heure du depart. Programmer de nouveau la meme sortie
 * remplace son alarme. Android efface les alarmes au redemarrage : elles sont reprogrammees par BootReceiver.
 */
public final class AlarmScheduler {
    /** Code de l'alarme de test : different de tout identifiant de sortie, pour ne pas remplacer une vraie alarme. */
    private static final int TEST_REQUEST = -1;

    private AlarmScheduler() { }

    /** Depuis Android 12, l'alarme a la minute exacte demande une autorisation que l'utilisateur peut refuser. */
    public static boolean canBeExact(Context context) {
        return Build.VERSION.SDK_INT < 31 || manager(context).canScheduleExactAlarms();
    }

    public static void scheduleAll(Context context, List<Ride> rides) {
        for (Ride r : rides) schedule(context, r);
    }

    /** Programme l'alarme de la sortie, ou l'annule si elle ne doit pas sonner (invitation, terminee, passee...). */
    public static void schedule(Context context, Ride ride) {
        long now = System.currentTimeMillis();
        if (ride.invitation || ride.isOver(now) || ride.startMillis <= now) cancel(context, ride.id);
        else set(context, ride.startMillis, operation(context, ride.id, ride.id));
    }

    public static void cancel(Context context, int rideId) {
        manager(context).cancel(operation(context, rideId, rideId));
    }

    /** Alarme de demonstration. Renvoie faux si elle peut sonner en retard, faute d'autorisation. */
    public static boolean scheduleTest(Context context, int rideId, long at) {
        set(context, at, operation(context, TEST_REQUEST, rideId));
        return canBeExact(context);
    }

    private static void set(Context context, long at, PendingIntent operation) {
        if (canBeExact(context)) {
            PendingIntent show = PendingIntent.getActivity(context, 0, new Intent(context, HomeActivity.class), PendingIntent.FLAG_IMMUTABLE);
            manager(context).setAlarmClock(new AlarmManager.AlarmClockInfo(at, show), operation);
        } else {
            // setAlarmClock leverait une SecurityException : alarme approximative a la place.
            manager(context).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, operation);
        }
    }

    private static PendingIntent operation(Context context, int request, int rideId) {
        Intent fire = new Intent(context, AlarmReceiver.class).putExtra(Extras.RIDE_ID, rideId);
        return PendingIntent.getBroadcast(context, request, fire, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static AlarmManager manager(Context context) {
        return context.getSystemService(AlarmManager.class);
    }
}
