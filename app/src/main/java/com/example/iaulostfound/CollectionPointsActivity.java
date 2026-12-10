package com.example.iaulostfound;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Locale;

public class CollectionPointsActivity extends AppCompatActivity
        implements CollectionPointsAdapter.Listener {

    private static final String TAG = "CollectionPointsAct";
    private static final int MAX_SEARCH_RESULTS = 5;

    private final List<CollectionPoint> points = CollectionPoint.samples();

    private CollectionPointsAdapter adapter;
    private TextInputEditText etSearch;
    private MaterialButton btnSearch;
    private MaterialButton btnDirections;
    private LinearProgressIndicator progress;
    private TextView tvInfoTitle;
    private TextView tvInfoDetail;
    private TextView tvLocation;

    @Nullable private GeocodeSearchTask searchTask;
    @Nullable private Location lastUserLocation;
    @Nullable private Double selectedLatitude;
    @Nullable private Double selectedLongitude;
    private boolean searchRunning;

    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {
                        boolean granted =
                                Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION))
                                        || Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION));

                        if (granted) {
                            showCurrentLocation();
                        } else {
                            onPermissionDenied();
                        }
                    });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_collection_points);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(R.string.cp_title);
        toolbar.setNavigationOnClickListener(v -> finish());

        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        btnDirections = findViewById(R.id.btnDirections);
        progress = findViewById(R.id.progress);
        tvInfoTitle = findViewById(R.id.tvInfoTitle);
        tvInfoDetail = findViewById(R.id.tvInfoDetail);
        tvLocation = findViewById(R.id.tvLocation);

        RecyclerView rvPoints = findViewById(R.id.rvPoints);
        rvPoints.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CollectionPointsAdapter(points, this);
        rvPoints.setAdapter(adapter);

        btnDirections.setEnabled(false);

        btnSearch.setOnClickListener(v -> startSearch());
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                startSearch();
                return true;
            }
            return false;
        });

        findViewById(R.id.btnLocate).setOnClickListener(v -> onLocateClicked());
        findViewById(R.id.btnReset).setOnClickListener(v -> resetSelection());

        btnDirections.setOnClickListener(v -> {
            if (selectedLatitude == null || selectedLongitude == null) {
                showMessage(R.string.cp_directions_none);
            } else {
                openDirections(selectedLatitude, selectedLongitude);
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (searchTask != null) {
            searchTask.cancel(true);
            searchTask = null;
        }
        super.onDestroy();
    }

    @Override
    public void onSelect(CollectionPoint point) {
        selectPlace(
                point.name,
                point.building + "\n" + point.instructions,
                point.latitude,
                point.longitude
        );
    }

    @Override
    public void onOpenMap(CollectionPoint point) {
        openDirections(point.latitude, point.longitude);
    }

    private void selectPlace(String name, String detail, double latitude, double longitude) {
        selectedLatitude = latitude;
        selectedLongitude = longitude;
        tvInfoTitle.setText(name);
        tvInfoDetail.setText(detail);
        btnDirections.setEnabled(true);
    }

    /**
     * Opens the selected destination in Google Maps (or another maps app).
     * This uses an ordinary Android ACTION_VIEW intent and does not need a Maps API key.
     */
    private void openDirections(double latitude, double longitude) {
        String destination = String.format(Locale.US, "%.6f,%.6f", latitude, longitude);
        Uri uri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=" + destination);
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);

        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            // Fallback to a geo URI for another installed maps application.
            Uri geoUri = Uri.parse("geo:" + destination + "?q=" + destination);
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, geoUri));
            } catch (ActivityNotFoundException ignored) {
                showMessage(R.string.cp_no_map_app);
            }
        }
    }

    private void openLocationInMaps(double latitude, double longitude) {
        String coordinates = String.format(Locale.US, "%.6f,%.6f", latitude, longitude);
        Uri uri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" + coordinates);
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (ActivityNotFoundException e) {
            showMessage(R.string.cp_no_map_app);
        }
    }

    private void onLocateClicked() {
        if (hasLocationPermission()) {
            showCurrentLocation();
        } else {
            permissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void showCurrentLocation() {
        LocationManager locationManager =
                (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        if (locationManager == null) {
            tvLocation.setText(R.string.cp_location_unavailable);
            return;
        }

        Location bestLocation = null;
        try {
            for (String provider : locationManager.getProviders(true)) {
                Location candidate = locationManager.getLastKnownLocation(provider);
                if (candidate != null &&
                        (bestLocation == null || candidate.getAccuracy() < bestLocation.getAccuracy())) {
                    bestLocation = candidate;
                }
            }
        } catch (SecurityException e) {
            onPermissionDenied();
            return;
        }

        if (bestLocation == null) {
            tvLocation.setText(R.string.cp_location_unavailable);
            showMessage(R.string.cp_location_unavailable);
            return;
        }

        lastUserLocation = bestLocation;
        adapter.setUserLocation(bestLocation);

        double latitude = bestLocation.getLatitude();
        double longitude = bestLocation.getLongitude();
        String coordinates = formatCoordinates(latitude, longitude);

        tvLocation.setText(getString(R.string.cp_your_location, coordinates));
        selectPlace(
                getString(R.string.cp_tapped_title),
                getString(R.string.cp_your_location, coordinates),
                latitude,
                longitude
        );

        // Open the user's current location in the external maps application.
        openLocationInMaps(latitude, longitude);
    }

    private void onPermissionDenied() {
        tvLocation.setText(R.string.cp_permission_denied);
        Snackbar.make(findViewById(android.R.id.content),
                        R.string.cp_permission_denied, Snackbar.LENGTH_LONG)
                .show();
    }

    private void startSearch() {
        String query = etSearch.getText() == null
                ? "" : etSearch.getText().toString().trim();

        if (query.isEmpty()) {
            showMessage(R.string.cp_search_empty);
            return;
        }
        if (searchRunning) return;

        hideKeyboard();
        searchTask = new GeocodeSearchTask(this);
        searchTask.execute(query);
    }

    private void onSearchStarted() {
        searchRunning = true;
        btnSearch.setEnabled(false);
        progress.setVisibility(View.VISIBLE);
    }

    private void onSearchFinished(GeocodeSearchTask task, SearchResult result) {
        if (isFinishing() || isDestroyed() || task != searchTask) return;

        searchTask = null;
        searchRunning = false;
        btnSearch.setEnabled(true);
        progress.setVisibility(View.INVISIBLE);

        if (result.error) {
            showMessage(R.string.cp_search_error);
            return;
        }

        if (result.addresses == null || result.addresses.isEmpty()) {
            Snackbar.make(findViewById(android.R.id.content),
                    getString(R.string.cp_search_no_results, result.query),
                    Snackbar.LENGTH_SHORT).show();
            return;
        }

        Address firstAddress = null;
        for (Address address : result.addresses) {
            if (address.hasLatitude() && address.hasLongitude()) {
                firstAddress = address;
                break;
            }
        }

        if (firstAddress == null) {
            Snackbar.make(findViewById(android.R.id.content),
                    getString(R.string.cp_search_no_results, result.query),
                    Snackbar.LENGTH_SHORT).show();
            return;
        }

        double latitude = firstAddress.getLatitude();
        double longitude = firstAddress.getLongitude();
        String addressText = describe(firstAddress);
        if (addressText == null || addressText.isEmpty()) {
            addressText = result.query;
        }

        selectPlace(
                result.query,
                addressText + "\n" + formatCoordinates(latitude, longitude),
                latitude,
                longitude
        );

        // Search resolves the place with Android Geocoder. The map itself opens
        // only when the user presses the "Open map / directions" button.
    }

    private static final class SearchResult {
        final String query;
        @Nullable final List<Address> addresses;
        final boolean error;

        SearchResult(String query, @Nullable List<Address> addresses, boolean error) {
            this.query = query;
            this.addresses = addresses;
            this.error = error;
        }
    }

    @SuppressWarnings("deprecation")
    private static final class GeocodeSearchTask extends AsyncTask<String, Void, SearchResult> {
        private final WeakReference<CollectionPointsActivity> activityReference;
        private final Context appContext;

        GeocodeSearchTask(CollectionPointsActivity activity) {
            activityReference = new WeakReference<>(activity);
            appContext = activity.getApplicationContext();
        }

        @Override
        protected void onPreExecute() {
            CollectionPointsActivity activity = activityReference.get();
            if (activity != null) activity.onSearchStarted();
        }

        @Override
        protected SearchResult doInBackground(String... queries) {
            String query = queries[0];
            try {
                if (!Geocoder.isPresent()) {
                    return new SearchResult(query, null, true);
                }
                Geocoder geocoder = new Geocoder(appContext, Locale.getDefault());
                List<Address> addresses =
                        geocoder.getFromLocationName(query, MAX_SEARCH_RESULTS);
                return new SearchResult(query, addresses, false);
            } catch (IOException | IllegalArgumentException e) {
                Log.w(TAG, "Location search failed", e);
                return new SearchResult(query, null, true);
            }
        }

        @Override
        protected void onPostExecute(SearchResult result) {
            CollectionPointsActivity activity = activityReference.get();
            if (activity != null) activity.onSearchFinished(this, result);
        }
    }

    @Nullable
    private static String describe(Address address) {
        if (address.getMaxAddressLineIndex() >= 0 && address.getAddressLine(0) != null) {
            return address.getAddressLine(0);
        }

        StringBuilder builder = new StringBuilder();
        append(builder, address.getFeatureName());
        append(builder, address.getLocality());
        append(builder, address.getCountryName());
        return builder.length() == 0 ? null : builder.toString();
    }

    private static void append(StringBuilder builder, @Nullable String part) {
        if (part == null || part.isEmpty()) return;
        if (builder.length() > 0) builder.append(", ");
        builder.append(part);
    }

    private static String formatCoordinates(double latitude, double longitude) {
        return String.format(Locale.US, "%.5f, %.5f", latitude, longitude);
    }

    private void resetSelection() {
        if (searchTask != null) {
            searchTask.cancel(true);
            searchTask = null;
        }
        searchRunning = false;
        btnSearch.setEnabled(true);
        progress.setVisibility(View.INVISIBLE);

        etSearch.setText("");
        selectedLatitude = null;
        selectedLongitude = null;
        btnDirections.setEnabled(false);

        tvInfoTitle.setText(R.string.cp_info_title_default);
        tvInfoDetail.setText(R.string.cp_info_detail_default);
        tvLocation.setText(R.string.cp_location_hint);
    }

    private void hideKeyboard() {
        InputMethodManager inputMethodManager =
                (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (inputMethodManager != null) {
            inputMethodManager.hideSoftInputFromWindow(etSearch.getWindowToken(), 0);
        }
    }

    private void showMessage(@androidx.annotation.StringRes int message) {
        Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_SHORT).show();
    }
}
