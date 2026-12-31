/*
 * Projet       : Viree
 * Fichier      : FriendsActivity.java
 * Description  : Ecran Amis : recherche exacte, demandes, liste d'amis, Block / Report par PopupMenu et AlertDialog.
 * Responsable(s) :
 *   - Soulaimane Toufiq
 *   - Mohamed Reda Meskine
 *   - Ismail Ibourane
 *   - Mhamed Bentoumia
 */
package com.ridecrew.app.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.PopupMenu;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.ridecrew.app.R;
import com.ridecrew.app.adapter.FriendAdapter;
import com.ridecrew.app.data.Repository;
import com.ridecrew.app.model.Friend;
import com.ridecrew.app.util.BottomNav;
import com.ridecrew.app.util.Ui;
import com.ridecrew.app.view.NonScrollListView;

import java.util.ArrayList;
import java.util.List;

/**
 * Gestion des amis. Quatre listes (resultats, demandes, amis, bloques) lues dans la base de donnees.
 * Un rider bloque ne peut ni inviter ni apparaitre dans la recherche. Un signalement est confirme par un dialogue.
 */
public class FriendsActivity extends BaseActivity {
    private final List<Friend> results = new ArrayList<>();
    private final List<Friend> requests = new ArrayList<>();
    private final List<Friend> friends = new ArrayList<>();
    private final List<Friend> blocked = new ArrayList<>();
    private FriendAdapter resultsAdapter;
    private FriendAdapter requestsAdapter;
    private FriendAdapter friendsAdapter;
    private FriendAdapter blockedAdapter;
    private EditText inputSearch;
    /** Derniere recherche lancee, vide si aucune : relancee apres chaque action pour garder les resultats a jour. */
    private String lastQuery = "";

    @Override
    protected int layoutRes() {
        return R.layout.activity_friends;
    }

    @Override
    protected int bottomTab() {
        return BottomNav.PROFILE;
    }

    @Override
    protected void onReady(@Nullable Bundle savedInstanceState) {
        setTitle(R.string.friends_title);
        FriendAdapter.Listener listener = new FriendAdapter.Listener() {
            @Override
            public void onMore(View anchor, Friend friend) {
                showFriendMenu(anchor, friend);
            }

            @Override
            public void onPrimary(Friend friend) {
                handlePrimary(friend);
            }

            @Override
            public void onDecline(Friend friend) {
                setRelation(friend, Friend.NONE);
                Ui.toast(FriendsActivity.this, getString(R.string.friends_declined, friend.name));
            }
        };
        resultsAdapter = new FriendAdapter(this, results, listener);
        requestsAdapter = new FriendAdapter(this, requests, listener);
        friendsAdapter = new FriendAdapter(this, friends, listener);
        blockedAdapter = new FriendAdapter(this, blocked, listener);
        ((NonScrollListView) findViewById(R.id.resultsList)).setAdapter(resultsAdapter);
        ((NonScrollListView) findViewById(R.id.requestsList)).setAdapter(requestsAdapter);
        NonScrollListView friendsList = findViewById(R.id.friendsList);
        friendsList.setAdapter(friendsAdapter);
        ((NonScrollListView) findViewById(R.id.blockedList)).setAdapter(blockedAdapter);
        // Selection d'un ami : ses informations dans un AlertDialog.
        friendsList.setOnItemClickListener((p, v, position, id) -> {
            Friend f = friends.get(position);
            Ui.show(new AlertDialog.Builder(this)
                    .setTitle(f.name)
                    .setMessage(getString(R.string.friends_info, f.username, f.city))
                    .setPositiveButton(R.string.action_ok, null)
                    );
        });

        inputSearch = findViewById(R.id.inputSearch);
        inputSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                search();
                return true;
            }
            return false;
        });
        findViewById(R.id.btnSearch).setOnClickListener(v -> search());
        findViewById(R.id.btnPlanWithFriends).setOnClickListener(v -> startActivity(new Intent(this, PlanRideActivity.class)));
        Ui.iconText((android.widget.TextView) findViewById(R.id.btnPlanWithFriends), R.drawable.ic_rc_add_ride, 24);
        Ui.topIcon((android.widget.TextView) findViewById(R.id.friendsEmpty), R.drawable.ic_rc_group, 56, R.color.text_secondary);
        refresh();
    }

    private void refresh() {
        load(() -> repo().friends(), all -> {
            requests.clear();
            friends.clear();
            blocked.clear();
            for (Friend f : all) {
                switch (f.relation) {
                    case Friend.REQUEST_RECEIVED: requests.add(f); break;
                    case Friend.BLOCKED: blocked.add(f); break;
                    case Friend.NONE: break;             // annuaire : visible seulement par la recherche
                    default: friends.add(f); break;
                }
            }
            requestsAdapter.notifyDataSetChanged();
            friendsAdapter.notifyDataSetChanged();
            blockedAdapter.notifyDataSetChanged();
            findViewById(R.id.requestsEmpty).setVisibility(requests.isEmpty() ? View.VISIBLE : View.GONE);
            findViewById(R.id.friendsEmpty).setVisibility(friends.isEmpty() ? View.VISIBLE : View.GONE);
            findViewById(R.id.blockedTitle).setVisibility(blocked.isEmpty() ? View.GONE : View.VISIBLE);
        });
        if (!lastQuery.isEmpty()) showResults();
    }

    private void search() {
        lastQuery = inputSearch.getText().toString().trim();
        if (lastQuery.isEmpty()) {
            inputSearch.setError(getString(R.string.friends_search_empty));
            results.clear();
            resultsAdapter.notifyDataSetChanged();
            return;
        }
        showResults();
    }

    private void showResults() {
        final String query = lastQuery;
        load(() -> repo().searchFriends(query), found -> {
            if (!query.equals(lastQuery)) return;        // recherche effacee ou changee entre-temps
            results.clear();
            results.addAll(found);
            resultsAdapter.notifyDataSetChanged();
            findViewById(R.id.resultsTitle).setVisibility(View.VISIBLE);
            findViewById(R.id.resultsEmpty).setVisibility(results.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void setRelation(Friend f, int relation) {
        final Repository repo = repo();
        repo.run(() -> repo.setRelation(f.id, relation));
        refresh();
    }

    private void handlePrimary(Friend f) {
        switch (f.relation) {
            case Friend.REQUEST_RECEIVED:
                setRelation(f, Friend.FRIEND);
                Ui.toast(this, getString(R.string.friends_now_friends, f.name));
                break;
            case Friend.BLOCKED:
                setRelation(f, Friend.NONE);
                Ui.toast(this, getString(R.string.friends_unblocked, f.name));
                break;
            case Friend.NONE:
                setRelation(f, Friend.REQUEST_SENT);
                Ui.toast(this, getString(R.string.friends_request_sent, f.name));
                break;
            default:
                break;
        }
    }

    private void showFriendMenu(View anchor, final Friend friend) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenuInflater().inflate(R.menu.popup_friend, menu.getMenu());
        menu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_plan_with) {
                startActivity(new Intent(this, PlanRideActivity.class));
                return true;
            } else if (id == R.id.action_block) {
                confirmBlock(friend);
                return true;
            } else if (id == R.id.action_report) {
                showReport(friend);
                return true;
            }
            return false;
        });
        menu.show();
    }

    private void confirmBlock(final Friend friend) {
        Ui.show(new AlertDialog.Builder(this)
                .setTitle(getString(R.string.friends_block_title, friend.name))
                .setMessage(R.string.friends_block_message)
                .setPositiveButton(R.string.friends_block, (d, w) -> {
                    setRelation(friend, Friend.BLOCKED);
                    Ui.toast(this, getString(R.string.friends_blocked_toast, friend.name));
                })
                .setNegativeButton(R.string.action_cancel, null)
                );
    }

    private void showReport(final Friend friend) {
        final EditText reason = new EditText(this);
        reason.setHint(R.string.friends_report_hint);
        reason.setMinLines(3);
        reason.setGravity(android.view.Gravity.TOP);
        int pad = Ui.dp(this, 20);
        android.widget.FrameLayout box = new android.widget.FrameLayout(this);
        box.setPadding(pad, Ui.dp(this, 8), pad, 0);
        box.addView(reason);
        Ui.show(new AlertDialog.Builder(this)
                .setTitle(getString(R.string.friends_report_title, friend.name))
                .setView(box)
                .setPositiveButton(R.string.friends_report_send, (d, w) -> {
                    if (reason.getText().toString().trim().isEmpty()) {
                        Ui.toast(this, R.string.friends_report_needed);
                    } else {
                        Ui.toast(this, getString(R.string.friends_report_thanks, friend.name));
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                );
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_friends, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_plan_ride) {
            startActivity(new Intent(this, PlanRideActivity.class));
            return true;
        } else if (item.getItemId() == R.id.action_clear_search) {
            inputSearch.setText("");
            lastQuery = "";
            results.clear();
            resultsAdapter.notifyDataSetChanged();
            findViewById(R.id.resultsTitle).setVisibility(View.GONE);
            findViewById(R.id.resultsEmpty).setVisibility(View.GONE);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
