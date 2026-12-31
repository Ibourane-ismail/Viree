/*
 * Projet       : Viree
 * Fichier      : RideCrewApp.java
 * Description  : Classe Application : ouvre la base de donnees, cree le canal de notification « Alarmes » et programme les alarmes au demarrage.
 * Responsable(s) :
 *   - Soulaimane Toufiq
 *   - Mohamed Reda Meskine
 *   - Ismail Ibourane
 *   - Mhamed Bentoumia
 */
package com.ridecrew.app;

import android.app.Application;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.media.AudioAttributes;
import android.media.RingtoneManager;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.ridecrew.app.data.AppDatabase;
import com.ridecrew.app.data.Repository;
import com.ridecrew.app.util.AlarmScheduler;

import java.util.Locale;

public class RideCrewApp extends Application {
    public static final String CHANNEL_ALARMS = "alarms";

    private Repository repository;

    /** Acces unique a la base de donnees, partage par tous les ecrans et recepteurs. */
    public static Repository repository(Context context) {
        return ((RideCrewApp) context.getApplicationContext()).repository;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        // Application entierement en francais : textes, dates et boites de dialogue du systeme (DatePicker, TimePicker).
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("fr"));
        Locale.setDefault(Locale.FRENCH);
        repository = new Repository(AppDatabase.open(this));
        repository.run(() -> repository.seedIfNeeded(this));
        scheduleAlarms(this, () -> { });
        createAlarmChannel();
    }

    /** Programme l'alarme de toutes les sorties enregistrees, en arriere-plan, puis execute {@code done}. */
    public static void scheduleAlarms(Context context, Runnable done) {
        final Repository repo = repository(context);
        repo.run(() -> {
            AlarmScheduler.scheduleAll(context, repo.rides());
            done.run();
        });
    }

    /** Appele seulement par les tests (jamais sur un vrai telephone) : ferme la base entre deux tests. */
    @Override
    public void onTerminate() {
        repository.close();
        super.onTerminate();
    }

    private void createAlarmChannel() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        NotificationChannel channel = new NotificationChannel(CHANNEL_ALARMS, getString(R.string.channel_alarms), NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription(getString(R.string.channel_alarms_description));
        channel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM), new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build());
        channel.enableVibration(true);
        channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        nm.createNotificationChannel(channel);
    }
}
