/*
 * Projet       : Viree
 * Fichier      : LiveRideActivity.java
 * Description  : Sortie en cours : carte avec membres, stats, alertes de groupe, signaux rapides, fin de sortie et bouton SOS (maintien 3 s).
 * Responsable(s) :
 *   - Soulaimane Toufiq
 *   - Mohamed Reda Meskine
 *   - Ismail Ibourane
 *   - Mhamed Bentoumia
 */
package com.ridecrew.app.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.ridecrew.app.R;
import com.ridecrew.app.data.FakeData;
import com.ridecrew.app.data.Repository;
import com.ridecrew.app.model.ChatMessage;
import com.ridecrew.app.model.HistoryEntry;
import com.ridecrew.app.model.Ride;
import com.ridecrew.app.util.AlarmScheduler;
import com.ridecrew.app.util.Extras;
import com.ridecrew.app.util.Fmt;
import com.ridecrew.app.util.Motion;
import com.ridecrew.app.util.Ui;
import com.ridecrew.app.view.RideMapView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Ecran pendant la sortie (garde l'ecran allume, sans barre du bas). Un Handler simule la progression le long de
 * la route chaque seconde : vitesse, km restants, heure d'arrivee, prochaine instruction et alertes de groupe
 * (retard, telephone silencieux, crash d'un membre). Le GPS reel arrive dans une etape ulterieure.
 */
public class LiveRideActivity extends BaseActivity {
    private static final long TICK_MS = 1000;
    private static final long SOS_HOLD_MS = 3000;
    private static final float STEP = 0.004f;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private int rideId;
    private Ride ride;
    private RideMapView map;
    private float[] route;
    private float progress;
    private int ticks;
    private double topSpeed;
    private double speedSum;
    private final long startedAt = System.currentTimeMillis();

    private final String[] instructions = new String[4];
    private final String[] instructionMeters = {"400 m", "1.2 km", "800 m", "2.5 km"};

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (ride != null) {              // null tant que la base n'a pas repondu
                progress = Math.min(1f, progress + STEP);
                ticks++;
                updateUi();
            }
            if (progress < 1f) handler.postDelayed(this, TICK_MS);
        }
    };

    private final Runnable sosFire = new Runnable() {
        @Override
        public void run() {
            Intent intent = new Intent(LiveRideActivity.this, CrashActivity.class);
            intent.putExtra(Extras.CRASH_REASON, getString(R.string.crash_reason_sos));
            intent.putExtra(Extras.SEND_NOW, true);
            intent.putExtra(Extras.RIDE_ID, rideId);
            startActivity(intent);
        }
    };

    @Override
    protected int layoutRes() {
        return R.layout.activity_live_ride;
    }

    @Override
    protected boolean showUpButton() {
        return false;
    }

    @Override
    protected void onReady(@Nullable Bundle savedInstanceState) {
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        rideId = getIntent().getIntExtra(Extras.RIDE_ID, -1);
        if (savedInstanceState != null) progress = savedInstanceState.getFloat("progress", 0f);

        map = findViewById(R.id.liveMap);
        setupSos();                          // le SOS est disponible avant meme la fin de la lecture
        load(() -> repo().ride(rideId), this::show);
    }

    private void show(@Nullable Ride loaded) {
        if (loaded == null) {
            closeMissingRide();
            return;
        }
        ride = loaded;
        repo().activeRideId = ride.id;
        instructions[0] = getString(R.string.live_turn_1, ride.destination);
        instructions[1] = getString(R.string.live_turn_2);
        instructions[2] = getString(R.string.live_turn_3);
        instructions[3] = getString(R.string.live_turn_4, ride.destination);

        route = FakeData.route(0.12f, 0.4f * ride.id, 1.8f);
        map.setRoutes(Collections.singletonList(new RideMapView.Route(route, true)));

        Button end = findViewById(R.id.btnEnd);
        end.setText(ride.iAmLeader() ? R.string.live_end : R.string.live_leave);
        end.setOnClickListener(v -> confirmEnd());
        findViewById(R.id.btnLiveChat).setOnClickListener(v -> {
            Intent chat = new Intent(this, ChatActivity.class);
            chat.putExtra(Extras.RIDE_ID, rideId);
            startActivity(chat);
        });
        findViewById(R.id.btnSignals).setOnClickListener(this::showSignals);
        findViewById(R.id.btnRecentre).setOnClickListener(v -> Ui.toast(this, R.string.live_recentred));
        bindGroupAlerts();
        Ui.iconText((TextView) findViewById(R.id.btnSos), R.drawable.ic_rc_warning, 28);
        Motion.pulse(findViewById(R.id.btnSos), 1.02f, 1400);
        Ui.iconText((TextView) findViewById(R.id.alertCrash), R.drawable.ic_rc_crash, 30);
        Ui.iconText((TextView) findViewById(R.id.btnLiveChat), R.drawable.ic_rc_chat, 20);
        Ui.iconText((TextView) findViewById(R.id.btnShowOnMap), R.drawable.ic_rc_map, 20);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                confirmEnd();
            }
        });
        updateUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.postDelayed(tick, TICK_MS);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(tick);
        handler.removeCallbacks(sosFire);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putFloat("progress", progress);
    }

    /** Les alertes simulees nomment de vrais membres du groupe : le dernier motard prend du retard, le premier chute. */
    private void bindGroupAlerts() {
        List<String> others = ride.otherRiders();
        if (others.isEmpty()) return;        // seul : aucune alerte de groupe
        String first = others.get(0);
        ((TextView) findViewById(R.id.alertBehind)).setText(getString(R.string.live_alert_behind, others.get(others.size() - 1)));
        ((TextView) findViewById(R.id.alertSilent)).setText(getString(R.string.live_alert_silent, others.get(others.size() / 2)));
        ((TextView) findViewById(R.id.alertCrash)).setText(getString(R.string.live_alert_crash, first));
        findViewById(R.id.btnShowOnMap).setOnClickListener(v -> Ui.toast(this, getString(R.string.live_showing_rider, first)));
    }

    private void updateUi() {
        double speed = 58 + 12 * Math.sin(ticks / 3.0);
        topSpeed = Math.max(topSpeed, speed);
        speedSum += speed;
        double avg = speedSum / Math.max(1, ticks);
        double kmLeft = ride.distanceKm * (1 - progress);
        // Heure d'arrivee : km restants divises par la vitesse moyenne deja roulee.
        long etaMs = System.currentTimeMillis() + (long) (kmLeft / Math.max(30, avg == 0 ? speed : avg) * 3600_000L);

        ((TextView) findViewById(R.id.statSpeed)).setText(String.valueOf(Math.round(speed)));
        ((TextView) findViewById(R.id.statKmLeft)).setText(Fmt.km(kmLeft).replace(" km", ""));
        ((TextView) findViewById(R.id.statEta)).setText(Fmt.time(etaMs));

        int idx = Math.min(instructions.length - 1, (int) (progress * instructions.length));
        ((TextView) findViewById(R.id.bannerLabel)).setText(getString(R.string.live_next_turn, instructionMeters[idx]));
        ((TextView) findViewById(R.id.bannerInstruction)).setText(instructions[idx]);

        // Positions cibles : l'utilisateur est a `progress`, les autres devant ou derriere (le dernier prend du retard).
        // La carte fait glisser chaque point de sa position affichee jusqu'a la nouvelle, sans saut.
        List<RideMapView.Rider> riders = new ArrayList<>();
        int i = 0;
        float[] offsets = {0.06f, -0.04f, -0.16f};
        for (RideMapView.Rider r : currentRiders()) {
            float p = r.self ? progress : Math.max(0f, Math.min(1f, progress + offsets[Math.min(i++, offsets.length - 1)]));
            float[] pt = RideMapView.pointAt(route, p);
            r.x = pt[0];
            r.y = pt[1];
            riders.add(r);
        }
        map.setRiders(riders);

        boolean group = !ride.otherRiders().isEmpty();
        findViewById(R.id.alertBehind).setVisibility(group && progress > 0.25f ? View.VISIBLE : View.GONE);
        findViewById(R.id.alertSilent).setVisibility(group && progress > 0.5f ? View.VISIBLE : View.GONE);
        boolean crash = group && progress > 0.75f;
        findViewById(R.id.alertCrash).setVisibility(crash ? View.VISIBLE : View.GONE);
        findViewById(R.id.btnShowOnMap).setVisibility(crash ? View.VISIBLE : View.GONE);
        if (progress >= 1f) Ui.toast(this, R.string.live_arrived);
    }

    private final List<RideMapView.Rider> riderCache = new ArrayList<>();

    private List<RideMapView.Rider> currentRiders() {
        if (riderCache.isEmpty()) {
            riderCache.add(new RideMapView.Rider(getString(R.string.chat_you), 0f, 0f, true));
            for (String name : ride.otherRiders()) riderCache.add(new RideMapView.Rider(name, 0f, 0f, false));
        }
        return riderCache;
    }

    private void showSignals(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenuInflater().inflate(R.menu.popup_signals, menu.getMenu());
        menu.setOnMenuItemClickListener(item -> {
            int label;
            int id = item.getItemId();
            if (id == R.id.signal_fuel) label = R.string.signal_fuel;
            else if (id == R.id.signal_wait) label = R.string.signal_wait;
            else if (id == R.id.signal_late) label = R.string.signal_late;
            else label = R.string.signal_breakdown;
            final Repository repo = repo();
            final ChatMessage signal = new ChatMessage(ChatMessage.SIGNAL, getString(R.string.chat_you), getString(label), System.currentTimeMillis(), true);
            repo.run(() -> repo.addMessage(rideId, signal));
            Ui.toast(this, getString(R.string.live_signal_sent, getString(label)));
            return true;
        });
        menu.show();
    }

    /** Le SOS demande 3 secondes de maintien pour eviter les declenchements accidentels. */
    private void setupSos() {
        final Button sos = findViewById(R.id.btnSos);
        final TextView hint = findViewById(R.id.sosHint);
        sos.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    hint.setText(R.string.live_sos_holding);
                    handler.postDelayed(sosFire, SOS_HOLD_MS);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    handler.removeCallbacks(sosFire);
                    hint.setText(R.string.live_sos_hint);
                    if (event.getActionMasked() == MotionEvent.ACTION_UP) v.performClick();
                    return true;
                default:
                    return false;
            }
        });
    }

    private void confirmEnd() {
        if (ride == null) return;
        final boolean leader = ride.iAmLeader();
        Ui.show(new AlertDialog.Builder(this)
                .setTitle(leader ? R.string.live_end_title : R.string.live_leave_title)
                .setMessage(leader ? R.string.live_end_message : R.string.live_leave_message)
                .setPositiveButton(leader ? R.string.live_end : R.string.live_leave, (d, w) -> finishRide())
                .setNegativeButton(R.string.action_cancel, null)
                );
    }

    private void finishRide() {
        handler.removeCallbacks(tick);
        final Repository repo = repo();
        repo.activeRideId = -1;
        AlarmScheduler.cancel(this, rideId);
        double km = ride.distanceKm * Math.max(progress, 0.05f);
        int minutes = Math.max(1, (int) ((System.currentTimeMillis() - startedAt) / 60000L));
        float[] track = FakeData.route(0.12f, 0.4f * ride.id, 1.8f);
        final HistoryEntry entry = new HistoryEntry(ride.title, ride.mode, System.currentTimeMillis(), km,
                Math.max(minutes, (int) (km * 1.2)), (int) Math.round(Math.max(topSpeed, 60)), track);
        final ChatMessage ended = ChatMessage.system(getString(R.string.live_ended_message));
        repo.run(() -> repo.finishRide(rideId, entry, ended));
        Intent intent = new Intent(this, HistoryActivity.class);
        intent.putExtra(Extras.RIDE_ID, ride.id);
        intent.putExtra("rate_last", true);
        startActivity(intent);
        finish();
    }
}
