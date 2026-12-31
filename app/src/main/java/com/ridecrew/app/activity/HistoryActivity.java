/*
 * Projet       : Viree
 * Fichier      : HistoryActivity.java
 * Description  : Historique des sorties : totaux, liste, trace sur la carte de la sortie choisie, et notation de la derniere route.
 * Responsable(s) :
 *   - Soulaimane Toufiq
 *   - Mohamed Reda Meskine
 *   - Ismail Ibourane
 *   - Mhamed Bentoumia
 */
package com.ridecrew.app.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.ridecrew.app.R;
import com.ridecrew.app.adapter.HistoryAdapter;
import com.ridecrew.app.data.Repository;
import com.ridecrew.app.model.HistoryEntry;
import com.ridecrew.app.util.BottomNav;
import com.ridecrew.app.util.Fmt;
import com.ridecrew.app.util.Ui;
import com.ridecrew.app.view.StarRatingView;
import com.ridecrew.app.view.NonScrollListView;
import com.ridecrew.app.view.RideMapView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Totaux calcules a partir des sorties passees. Toucher une sortie affiche sa trace sur la carte. Apres la fin d'une
 * sortie (extra "rate_last") l'ecran descend directement sur la notation : surface Good/Bad, circulation Quiet/Busy
 * et etoiles de 1 a 5, enregistrees pour plus tard.
 */
public class HistoryActivity extends BaseActivity {
    private final List<HistoryEntry> history = new ArrayList<>();
    private HistoryAdapter adapter;

    @Override
    protected int layoutRes() {
        return R.layout.activity_history;
    }

    @Override
    protected int bottomTab() {
        return BottomNav.PROFILE;
    }

    @Override
    protected void onReady(@Nullable Bundle savedInstanceState) {
        setTitle(R.string.history_title);
        adapter = new HistoryAdapter(this, history);
        NonScrollListView list = findViewById(R.id.historyList);
        list.setAdapter(adapter);
        list.setOnItemClickListener((p, v, position, id) -> showDetail(position));

        Ui.iconText((TextView) findViewById(R.id.btnSaveRating), R.drawable.ic_rc_check, 20);

        final RadioGroup surface = findViewById(R.id.radioSurface);
        final RadioGroup traffic = findViewById(R.id.radioTraffic);
        final StarRatingView stars = findViewById(R.id.ratingStars);
        load(() -> repo().history(), loaded -> {
            history.clear();
            history.addAll(loaded);
            adapter.notifyDataSetChanged();
            bindTotals();
            findViewById(R.id.historyEmpty).setVisibility(history.isEmpty() ? View.VISIBLE : View.GONE);
            if (!history.isEmpty()) {
                HistoryEntry last = history.get(0);
                surface.check("bad".equals(last.surface) ? R.id.surfaceBad : R.id.surfaceGood);
                traffic.check("busy".equals(last.traffic) ? R.id.trafficBusy : R.id.trafficQuiet);
                stars.setRating(last.stars);
            }
            if (getIntent().getBooleanExtra("rate_last", false)) {
                final ScrollView scroll = findViewById(R.id.historyScroll);
                final View rate = findViewById(R.id.rateTitle);
                scroll.post(() -> scroll.smoothScrollTo(0, rate.getTop()));
                Ui.toast(this, R.string.history_rate_prompt);
            }
        });
        findViewById(R.id.btnSaveRating).setOnClickListener(v -> {
            if (history.isEmpty()) {
                Ui.toast(this, R.string.history_nothing_to_rate);
                return;
            }
            HistoryEntry last = history.get(0);
            last.surface = surface.getCheckedRadioButtonId() == R.id.surfaceBad ? "bad" : "good";
            last.traffic = traffic.getCheckedRadioButtonId() == R.id.trafficBusy ? "busy" : "quiet";
            last.stars = Math.max(1, (int) stars.getRating());
            stars.setRating(last.stars);
            final Repository repo = repo();
            repo.run(() -> repo.rate(last.id, last.stars, last.surface, last.traffic));
            Ui.toast(this, R.string.history_rating_saved);
        });
        findViewById(R.id.btnBackToRides).setOnClickListener(v -> {
            Intent home = new Intent(this, HomeActivity.class);
            home.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(home);
            finish();
        });
    }

    private void bindTotals() {
        double km = 0;
        double longest = 0;
        int minutes = 0;
        for (HistoryEntry h : history) {
            km += h.distanceKm;
            minutes += h.durationMin;
            longest = Math.max(longest, h.distanceKm);
        }
        com.ridecrew.app.util.Motion.countTo((TextView) findViewById(R.id.totalRides), history.size(), 0);
        com.ridecrew.app.util.Motion.countTo((TextView) findViewById(R.id.totalKm), (float) km, 0);
        com.ridecrew.app.util.Motion.countTo((TextView) findViewById(R.id.totalHours), (float) (minutes / 60.0), 1);
        com.ridecrew.app.util.Motion.countTo((TextView) findViewById(R.id.totalLongest), (float) longest, 0);
    }

    /** Les notes sont stockees sans langue ("good", "bad", "quiet", "busy") et traduites a l'affichage. */
    private String surfaceLabel(String value) {
        return getString("bad".equals(value) ? R.string.history_bad : R.string.history_good).toLowerCase(java.util.Locale.FRENCH);
    }

    private String trafficLabel(String value) {
        return getString("busy".equals(value) ? R.string.history_busy : R.string.history_quiet).toLowerCase(java.util.Locale.FRENCH);
    }

    private void showDetail(int position) {
        HistoryEntry h = history.get(position);
        adapter.setSelected(position);
        findViewById(R.id.historyDetail).setVisibility(View.VISIBLE);
        ((TextView) findViewById(R.id.detailTitle)).setText(h.title);
        String rating = h.stars > 0 ? getString(R.string.history_rating_line, h.stars, surfaceLabel(h.surface), trafficLabel(h.traffic)) : getString(R.string.history_not_rated);
        ((TextView) findViewById(R.id.detailStats)).setText(getString(R.string.history_detail, Fmt.day(h.dateMillis), h.topSpeedKmh, rating));
        RideMapView map = findViewById(R.id.trackMap);
        map.setRoutes(Collections.singletonList(new RideMapView.Route(h.track, true)));
    }
}
