package com.example.iaulostfound;

import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;


public class SettingsActivity extends AppCompatActivity {

    private static final String TAG = "SettingsActivity";
    private static final String NOTE_FILE = "local_note.txt";

    private TextInputLayout tilArea;
    private MaterialAutoCompleteTextView acArea;
    private TextInputEditText etNote;
    private String[] areas;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(R.string.set_title);
        toolbar.setNavigationOnClickListener(v -> finish());

        tilArea = findViewById(R.id.tilArea);
        acArea = findViewById(R.id.acArea);
        etNote = findViewById(R.id.etNote);

        areas = getResources().getStringArray(R.array.buildings);
        acArea.setSimpleItems(areas);
        acArea.setOnItemClickListener((parent, view, position, id) -> tilArea.setError(null));

        findViewById(R.id.btnSavePref).setOnClickListener(v -> savePreference());
        findViewById(R.id.btnResetPref).setOnClickListener(v -> resetPreference());
        findViewById(R.id.btnSaveNote).setOnClickListener(v -> saveNote());
        findViewById(R.id.btnLoadNote).setOnClickListener(v -> loadNote(true));

        restorePreference();
        if (savedInstanceState == null) {
            loadNote(false);
        }
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        acArea.setSimpleItems(areas);
    }

    private void restorePreference() {
        int index = AppPreferences.getCampusAreaIndex(this);
        if (index >= 0 && index < areas.length) {
            acArea.setText(areas[index], false);
        }
    }

    private void savePreference() {
        String chosen = acArea.getText() == null ? "" : acArea.getText().toString().trim();
        int index = Arrays.asList(areas).indexOf(chosen);
        if (index < 0) {
            tilArea.setError(getString(R.string.set_pick_area));
            return;
        }
        tilArea.setError(null);
        AppPreferences.setCampusAreaIndex(this, index);
        show(R.string.set_pref_saved);
    }

    private void resetPreference() {
        AppPreferences.reset(this);
        acArea.setText("", false);
        tilArea.setError(null);
        show(R.string.set_pref_reset);
    }

    private void saveNote() {
        String text = etNote.getText() == null ? "" : etNote.getText().toString();
        try (FileOutputStream out = openFileOutput(NOTE_FILE, MODE_PRIVATE)) {
            out.write(text.getBytes(StandardCharsets.UTF_8));
            show(R.string.set_note_saved);
        } catch (IOException e) {
            Log.e(TAG, "Could not write note", e);
            show(R.string.set_note_save_failed);
        }
    }

    private void loadNote(boolean showFeedback) {
        try (FileInputStream in = openFileInput(NOTE_FILE)) {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[1024];
            int read;
            while ((read = in.read(chunk)) != -1) {
                buffer.write(chunk, 0, read);
            }
            etNote.setText(new String(buffer.toByteArray(), StandardCharsets.UTF_8));
            if (showFeedback) show(R.string.set_note_loaded);
        } catch (FileNotFoundException e) {
            if (showFeedback) show(R.string.set_note_missing);
        } catch (IOException e) {
            Log.e(TAG, "Could not read note", e);
            if (showFeedback) show(R.string.set_note_load_failed);
        }
    }

    private void show(@StringRes int message) {
        Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_SHORT).show();
    }
}
