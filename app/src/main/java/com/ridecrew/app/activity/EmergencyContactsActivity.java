/*
 * Projet       : Viree
 * Fichier      : EmergencyContactsActivity.java
 * Description  : Ecran des contacts d'urgence : ListView + ArrayAdapter, PopupMenu, AlertDialog et selecteur de contacts du telephone.
 * Responsable(s) :
 *   - Soulaimane Toufiq
 *   - Mohamed Reda Meskine
 *   - Ismail Ibourane
 *   - Mhamed Bentoumia
 */
package com.ridecrew.app.activity;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.view.View;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.ToggleButton;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.ridecrew.app.R;
import com.ridecrew.app.adapter.ContactAdapter;
import com.ridecrew.app.data.Repository;
import com.ridecrew.app.model.EmergencyContact;
import com.ridecrew.app.util.BottomNav;
import com.ridecrew.app.util.Extras;
import com.ridecrew.app.util.Prefs;
import com.ridecrew.app.util.Ui;
import com.ridecrew.app.view.NonScrollListView;

import java.util.ArrayList;
import java.util.List;

/**
 * Gere de 1 a 5 contacts d'urgence. Dans le parcours d'inscription (extra ONBOARDING) l'enregistrement
 * enchaine sur l'ecran du profil ; sinon il revient a l'ecran precedent.
 */
public class EmergencyContactsActivity extends BaseActivity {
    private final List<EmergencyContact> contacts = new ArrayList<>();
    private boolean onboarding;
    private ContactAdapter adapter;
    private View emptyView;
    private View addCard;
    private EditText inputName;
    private EditText inputPhone;
    private ActivityResultLauncher<Intent> pickLauncher;

    @Override
    protected int layoutRes() {
        return R.layout.activity_contacts;
    }

    @Override
    protected boolean showUpButton() {
        return !onboardingFlag();
    }

    @Override
    protected int bottomTab() {
        return onboardingFlag() ? BottomNav.NONE : BottomNav.PROFILE;
    }

    private boolean onboardingFlag() {
        return getIntent() != null && getIntent().getBooleanExtra(Extras.ONBOARDING, false);
    }

    @Override
    protected void onReady(@Nullable Bundle savedInstanceState) {
        onboarding = onboardingFlag();
        setTitle(R.string.contacts_title);

        emptyView = findViewById(R.id.contactsEmpty);
        addCard = findViewById(R.id.addContactCard);
        inputName = findViewById(R.id.inputContactName);
        inputPhone = findViewById(R.id.inputContactPhone);
        NonScrollListView list = findViewById(R.id.contactsList);

        adapter = new ContactAdapter(this, contacts, this::showContactMenu);
        list.setAdapter(adapter);
        // Selection d'un element : on affiche ses informations dans un AlertDialog.
        list.setOnItemClickListener((parent, view, position, id) -> showInfo(adapter.getItem(position)));

        pickLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                readPicked(result.getData().getData());
            }
        });

        findViewById(R.id.btnAddContact).setOnClickListener(v -> addFromForm());
        findViewById(R.id.btnPickContact).setOnClickListener(v -> {
            Intent pick = new Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI);
            try {
                pickLauncher.launch(pick);
            } catch (Exception e) {
                Ui.toast(this, R.string.contacts_picker_missing);
            }
        });
        findViewById(R.id.btnTestAlert).setOnClickListener(v -> showTestAlert());
        Ui.iconText((android.widget.TextView) findViewById(R.id.btnTestAlert), R.drawable.ic_rc_bell, 22);
        Ui.topIcon((android.widget.TextView) findViewById(R.id.contactsEmpty), R.drawable.ic_rc_shield, 56, R.color.text_secondary);

        ToggleButton sms = findViewById(R.id.toggleSms);
        sms.setChecked(Prefs.get(this, Prefs.SMS_FALLBACK, true));
        sms.setOnCheckedChangeListener((b, checked) -> { Prefs.set(this, Prefs.SMS_FALLBACK, checked); com.ridecrew.app.util.Motion.pop(b); });

        EditText blood = findViewById(R.id.inputBlood);
        EditText notes = findViewById(R.id.inputNotes);
        blood.setText(Prefs.getString(this, "medical_blood", ""));
        notes.setText(Prefs.getString(this, "medical_notes", ""));

        findViewById(R.id.btnSave).setOnClickListener(v -> {
            if (contacts.isEmpty()) {
                Ui.toast(this, R.string.contacts_need_one);
                return;
            }
            Prefs.setString(this, "medical_blood", blood.getText().toString().trim());
            Prefs.setString(this, "medical_notes", notes.getText().toString().trim());
            Ui.toast(this, R.string.contacts_saved);
            if (onboarding) {
                Intent next = new Intent(this, ProfileActivity.class);
                next.putExtra(Extras.ONBOARDING, true);
                startActivity(next);
            }
            finish();
        });
        refresh();
    }

    /** Relit les contacts et met a jour l'affichage, apres toute modification. */
    private void refresh() {
        load(() -> repo().contacts(), loaded -> {
            contacts.clear();
            contacts.addAll(loaded);
            adapter.notifyDataSetChanged();
            emptyView.setVisibility(contacts.isEmpty() ? View.VISIBLE : View.GONE);
            addCard.setVisibility(contacts.size() >= Repository.MAX_CONTACTS ? View.GONE : View.VISIBLE);
        });
    }

    private void addFromForm() {
        String name = inputName.getText().toString().trim();
        String phone = inputPhone.getText().toString().trim();
        if (name.isEmpty()) { inputName.setError(getString(R.string.error_contact_name)); return; }
        if (!phone.replaceAll("[\\s-]", "").matches("^\\+?[0-9]{8,15}$")) {
            inputPhone.setError(getString(R.string.error_phone));
            return;
        }
        addContact(name, phone);
        inputName.setText("");
        inputPhone.setText("");
    }

    private void addContact(String name, String phone) {
        load(() -> repo().addContact(name, phone), added -> {
            if (!added) Ui.toast(this, R.string.contacts_max);
            refresh();
        });
    }

    /** Lit le nom et le numero du contact choisi dans le selecteur systeme (une seule ligne, sans READ_CONTACTS). */
    private void readPicked(Uri uri) {
        String[] projection = {ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER};
        try (Cursor c = getContentResolver().query(uri, projection, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                addContact(c.getString(0), c.getString(1));
            }
        } catch (SecurityException e) {
            Ui.toast(this, R.string.contacts_picker_missing);
        }
    }

    private void showContactMenu(View anchor, EmergencyContact contact) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenuInflater().inflate(R.menu.popup_contact, menu.getMenu());
        menu.getMenu().findItem(R.id.action_make_primary).setVisible(!contact.primary);
        menu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_make_primary) {
                final Repository repo = repo();
                repo.run(() -> repo.makePrimary(contact.id));
                refresh();
                return true;
            } else if (item.getItemId() == R.id.action_remove_contact) {
                confirmRemove(contact);
                return true;
            }
            return false;
        });
        menu.show();
    }

    private void confirmRemove(EmergencyContact contact) {
        Ui.show(new AlertDialog.Builder(this)
                .setTitle(getString(R.string.contacts_remove_title, contact.name))
                .setMessage(R.string.contacts_remove_message)
                .setPositiveButton(R.string.action_remove, (d, w) -> {
                    final Repository repo = repo();
                    repo.run(() -> repo.removeContact(contact.id));
                    refresh();
                })
                .setNegativeButton(R.string.action_cancel, null)
                );
    }

    private void showInfo(@Nullable EmergencyContact c) {
        if (c == null) return;
        Ui.show(new AlertDialog.Builder(this)
                .setTitle(c.name)
                .setMessage(getString(R.string.contacts_info_format, c.phone,
                        getString(c.primary ? R.string.contacts_info_primary : R.string.contacts_info_secondary)))
                .setPositiveButton(R.string.action_ok, null)
                );
    }

    private void showTestAlert() {
        if (contacts.isEmpty()) {
            Ui.toast(this, R.string.contacts_need_one);
            return;
        }
        String message = getString(R.string.contacts_test_message, Prefs.userName(this));
        Ui.show(new AlertDialog.Builder(this)
                .setTitle(R.string.contacts_test_title)
                .setMessage(getString(R.string.contacts_test_body, contacts.size(), message))
                .setPositiveButton(R.string.action_ok, null)
                );
    }
}
