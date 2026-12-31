/*
 * Projet       : Viree
 * Fichier      : BootReceiver.java
 * Description  : Reprogramme les alarmes de depart apres le redemarrage du telephone ou l'autorisation des alarmes exactes.
 * Responsable(s) :
 *   - Soulaimane Toufiq
 *   - Mohamed Reda Meskine
 *   - Ismail Ibourane
 *   - Mhamed Bentoumia
 */
package com.ridecrew.app.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.ridecrew.app.RideCrewApp;

/** Android efface toutes les alarmes au redemarrage. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (!Intent.ACTION_BOOT_COMPLETED.equals(action)
                && !"android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED".equals(action)) return;
        // goAsync : garde le processus actif jusqu'a la fin de la lecture de la base.
        final PendingResult pending = goAsync();
        RideCrewApp.scheduleAlarms(context, pending::finish);
    }
}
