package com.example.iaulostfound;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointBackward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class MyReportsActivity extends AppCompatActivity implements MyReportsAdapter.Listener {

    private static final String TAG = "MyReportsActivity";

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private ReportDbHelper db;
    private ReportManagementDao dao;
    private MyReportsAdapter adapter;
    private TextView tvEmpty;

    private final BroadcastReceiver statusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String status = intent.getStringExtra(StatusBroadcast.EXTRA_NEW_STATUS);
            loadReports();
            Snackbar.make(findViewById(android.R.id.content),
                    getString(R.string.mr_status_updated, statusLabel(status)),
                    Snackbar.LENGTH_SHORT).show();
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_reports);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(R.string.mr_title);
        toolbar.setNavigationOnClickListener(v -> finish());

        db = ReportDbHelper.getInstance(this);
        dao = new ReportManagementDao(this);
        tvEmpty = findViewById(R.id.tvEmpty);

        RecyclerView rv = findViewById(R.id.rvReports);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MyReportsAdapter(this);
        rv.setAdapter(adapter);
    }

    @Override
    protected void onStart() {
        super.onStart();
        ContextCompat.registerReceiver(this, statusReceiver,
                new IntentFilter(StatusBroadcast.ACTION_STATUS_CHANGED),
                ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReports();
    }

    @Override
    protected void onStop() {
        unregisterReceiver(statusReceiver);
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        io.shutdownNow();
        super.onDestroy();
    }


    private void loadReports() {
        io.execute(() -> {
            List<Report> loaded = null;
            try {
                loaded = db.getAllReports();
            } catch (RuntimeException e) {
                Log.e(TAG, "Could not load reports", e);
            }
            final List<Report> result = loaded;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (result == null) {
                    showMessage(R.string.mr_load_failed);
                    return;
                }
                adapter.submit(result);
                tvEmpty.setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
            });
        });
    }

    @Override
    public void onOpen(Report report) {
        // Screen owned by Package B. Navigator shows "not available yet" if it is missing.
        Navigator.openWithReportId(this, Navigator.ITEM_DETAILS, report.getId());
    }

    @Override
    public void onMarkReturned(Report report) {
        final long id = report.getId();
        io.execute(() -> {
            boolean ok = false;
            try {
                ok = dao.updateStatus(id, Report.STATUS_RETURNED);
            } catch (RuntimeException e) {
                Log.e(TAG, "updateStatus failed", e);
            }
            if (ok) {
                StatusBroadcast.send(getApplicationContext(), id, Report.STATUS_RETURNED);
            } else {
                runOnUiThread(() -> showMessage(R.string.mr_status_failed));
            }
        });
    }

    @Override
    public void onDelete(Report report) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.mr_delete_title)
                .setMessage(getString(R.string.mr_delete_message, report.getTitle()))
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.mr_delete, (d, w) -> deleteReport(report))
                .show();
    }

    private void deleteReport(Report report) {
        final long id = report.getId();
        io.execute(() -> {
            boolean ok = false;
            try {
                ok = dao.delete(id);
            } catch (RuntimeException e) {
                Log.e(TAG, "delete failed", e);
            }
            final boolean deleted = ok;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                showMessage(deleted ? R.string.mr_deleted : R.string.mr_delete_failed);
                if (deleted) loadReports();
            });
        });
    }

    @Override
    public void onEdit(Report report) {
        showEditDialog(report);
    }

    private void showEditDialog(final Report report) {
        View form = getLayoutInflater().inflate(R.layout.dialog_edit_report, null);

        final TextInputLayout tilName = form.findViewById(R.id.tilEditName);
        final TextInputLayout tilCategory = form.findViewById(R.id.tilEditCategory);
        final TextInputLayout tilDescription = form.findViewById(R.id.tilEditDescription);
        final TextInputLayout tilDate = form.findViewById(R.id.tilEditDate);
        final TextInputLayout tilBuilding = form.findViewById(R.id.tilEditBuilding);
        final TextInputLayout tilLocation = form.findViewById(R.id.tilEditLocation);
        final TextInputLayout tilCollection = form.findViewById(R.id.tilEditCollection);

        final TextInputEditText etName = form.findViewById(R.id.etEditName);
        final TextInputEditText etDescription = form.findViewById(R.id.etEditDescription);
        final TextInputEditText etDate = form.findViewById(R.id.etEditDate);
        final TextInputEditText etLocation = form.findViewById(R.id.etEditLocation);
        final TextInputEditText etCollection = form.findViewById(R.id.etEditCollection);
        final MaterialAutoCompleteTextView acCategory = form.findViewById(R.id.acEditCategory);
        final MaterialAutoCompleteTextView acBuilding = form.findViewById(R.id.acEditBuilding);

        final boolean isFound = Report.TYPE_FOUND.equals(report.getType());
        final int dateLabel = isFound ? R.string.label_date_found : R.string.label_date_last_seen;

        // Pre-fill. Items are attached first, then the text is set without filtering.
        etName.setText(report.getTitle());
        acCategory.setSimpleItems(R.array.categories);
        acCategory.setText(report.getCategory(), false);
        etDescription.setText(report.getDescription());
        tilDate.setHint(getString(dateLabel) + " *");
        etDate.setText(report.getDate());
        acBuilding.setSimpleItems(R.array.buildings);
        acBuilding.setText(report.getBuilding(), false);
        etLocation.setText(report.getSpecificLocation());
        tilCollection.setVisibility(isFound ? View.VISIBLE : View.GONE);
        if (report.getCollectionPoint() != null) {
            etCollection.setText(report.getCollectionPoint());
        }

        clearErrorOnChange(tilName, etName);
        clearErrorOnChange(tilCategory, acCategory);
        clearErrorOnChange(tilDescription, etDescription);
        clearErrorOnChange(tilDate, etDate);
        clearErrorOnChange(tilBuilding, acBuilding);
        clearErrorOnChange(tilLocation, etLocation);

        final Long[] selectedDate = new Long[]{ReportDates.parseUtc(report.getDate())};
        View.OnClickListener pickDate = v -> {
            CalendarConstraints constraints = new CalendarConstraints.Builder()
                    .setValidator(DateValidatorPointBackward.before(
                            ReportDates.todayUtcMidnightMillis()))
                    .build();
            MaterialDatePicker.Builder<Long> builder = MaterialDatePicker.Builder.datePicker()
                    .setTitleText(dateLabel)
                    .setCalendarConstraints(constraints);
            if (selectedDate[0] != null) builder.setSelection(selectedDate[0]);
            MaterialDatePicker<Long> picker = builder.build();
            picker.addOnPositiveButtonClickListener(selection -> {
                selectedDate[0] = selection;
                etDate.setText(ReportDates.formatUtc(selection));
            });
            picker.show(getSupportFragmentManager(), "edit_date_picker");
        };
        etDate.setOnClickListener(pickDate);
        tilDate.setEndIconOnClickListener(pickDate);

        final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.mr_edit_title)
                .setView(form)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.mr_save, null)
                .create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            boolean ok = true;
            ok &= require(tilName, etName);
            ok &= require(tilCategory, acCategory);
            ok &= require(tilDescription, etDescription);
            ok &= require(tilBuilding, acBuilding);
            ok &= require(tilLocation, etLocation);
            if (selectedDate[0] == null) {
                tilDate.setError(getString(R.string.error_required));
                ok = false;
            } else if (selectedDate[0] > ReportDates.todayUtcMidnightMillis()) {
                tilDate.setError(getString(R.string.error_future_date));
                ok = false;
            }
            if (!ok) return;

            String collection = text(etCollection);
            saveEdits(report.getId(),
                    text(etName), text(acCategory), text(etDescription),
                    ReportDates.formatUtc(selectedDate[0]),
                    text(acBuilding), text(etLocation),
                    isFound ? (collection.isEmpty() ? null : collection)
                            : report.getCollectionPoint());
            dialog.dismiss();
        });
    }

    private void saveEdits(final long id, final String title, final String category,
                           final String description, final String date, final String building,
                           final String location, final String collectionPoint) {
        io.execute(() -> {
            boolean ok = false;
            try {
                ok = dao.updateReport(id, title, category, description, date,
                        building, location, collectionPoint);
            } catch (RuntimeException e) {
                Log.e(TAG, "update failed", e);
            }
            final boolean saved = ok;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                showMessage(saved ? R.string.mr_saved : R.string.mr_save_failed);
                if (saved) loadReports();
            });
        });
    }


    private boolean require(TextInputLayout layout, TextView field) {
        if (text(field).isEmpty()) {
            layout.setError(getString(R.string.error_required));
            return false;
        }
        layout.setError(null);
        return true;
    }

    private static String text(TextView view) {
        return view.getText() == null ? "" : view.getText().toString().trim();
    }

    private static void clearErrorOnChange(final TextInputLayout layout, TextView field) {
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) { layout.setError(null); }
        });
    }

    private String statusLabel(String status) {
        if (Report.STATUS_FOUND.equals(status)) return getString(R.string.status_found);
        if (Report.STATUS_RETURNED.equals(status)) return getString(R.string.status_returned);
        if (Report.STATUS_PENDING.equals(status)) return getString(R.string.status_pending);
        return getString(R.string.status_lost);
    }

    private void showMessage(@StringRes int message) {
        Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_SHORT).show();
    }
}
