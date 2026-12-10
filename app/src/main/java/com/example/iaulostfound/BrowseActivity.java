package com.example.iaulostfound;

import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BrowseActivity extends AppCompatActivity {

    private static final String FILTER_ALL = "All";

    private ReportListFragment reportListFragment;
    private PowerConnectionReceiver powerReceiver;

    private TextInputEditText editSearch;
    private TabLayout browseTabs;
    private MaterialAutoCompleteTextView dropdownCategory;
    private MaterialAutoCompleteTextView dropdownBuilding;

    private String allCategories;
    private String allBuildings;

    private int currentTab = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_browse);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);

                    return insets;
                });

        allCategories = getString(R.string.filter_all_categories);
        allBuildings = getString(R.string.filter_all_buildings);

        editSearch = findViewById(R.id.editSearch);
        browseTabs = findViewById(R.id.browseTabs);
        dropdownCategory = findViewById(R.id.dropdownCategory);
        dropdownBuilding = findViewById(R.id.dropdownBuilding);

        findViewById(R.id.btnBack)
                .setOnClickListener(v -> finish());

        setupDropdowns();

        if (savedInstanceState != null) {

            editSearch.setText(
                    savedInstanceState.getString("keyword", ""));

            dropdownCategory.setText(
                    savedInstanceState.getString(
                            "category", allCategories), false);

            dropdownBuilding.setText(
                    savedInstanceState.getString(
                            "building", allBuildings), false);

            int selectedTab =
                    savedInstanceState.getInt("selectedTab", 0);

            TabLayout.Tab tab =
                    browseTabs.getTabAt(selectedTab);

            if (tab != null) {
                tab.select();
            }

            reportListFragment = (ReportListFragment)
                    getSupportFragmentManager()
                            .findFragmentById(
                                    R.id.browseFragmentContainer);

            if (reportListFragment instanceof LostItemsFragment) {
                currentTab = 1;
            } else if (reportListFragment instanceof FoundItemsFragment) {
                currentTab = 2;
            } else if (reportListFragment != null) {
                currentTab = 0;
            }
        }

        setupListeners();
        switchFragment(browseTabs.getSelectedTabPosition());
    }

    private void setupDropdowns() {

        List<String> categories = new ArrayList<>();
        categories.add(allCategories);
        categories.addAll(Arrays.asList(
                getResources().getStringArray(R.array.categories)));

        ArrayAdapter<String> categoryAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_dropdown_item_1line,
                        categories);

        dropdownCategory.setAdapter(categoryAdapter);
        dropdownCategory.setText(allCategories, false);

        List<String> buildings = new ArrayList<>();
        buildings.add(allBuildings);
        buildings.addAll(Arrays.asList(
                getResources().getStringArray(R.array.buildings)));

        ArrayAdapter<String> buildingAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_dropdown_item_1line,
                        buildings);

        dropdownBuilding.setAdapter(buildingAdapter);
        dropdownBuilding.setText(allBuildings, false);
    }

    private void setupListeners() {

        editSearch.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start,
                    int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start,
                    int before, int count) {

                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        browseTabs.addOnTabSelectedListener(
                new TabLayout.OnTabSelectedListener() {

                    @Override
                    public void onTabSelected(TabLayout.Tab tab) {
                        switchFragment(tab.getPosition());
                    }

                    @Override
                    public void onTabUnselected(TabLayout.Tab tab) {
                    }

                    @Override
                    public void onTabReselected(TabLayout.Tab tab) {
                    }
                });

        dropdownCategory.setOnItemClickListener(
                (parent, view, position, id) -> applyFilters());

        dropdownBuilding.setOnItemClickListener(
                (parent, view, position, id) -> applyFilters());

        findViewById(R.id.btnClearFilters)
                .setOnClickListener(v -> clearFilters());
    }

    private void switchFragment(int selectedTab) {

        if (selectedTab < 0) {
            selectedTab = 0;
        }

        if (reportListFragment != null
                && currentTab == selectedTab) {

            applyFilters();
            return;
        }

        currentTab = selectedTab;

        if (selectedTab == 1) {
            reportListFragment = new LostItemsFragment();
        } else if (selectedTab == 2) {
            reportListFragment = new FoundItemsFragment();
        } else {
            reportListFragment = new ReportListFragment();
        }

        applyFilters();

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.browseFragmentContainer,
                        reportListFragment)
                .commit();
    }

    private void applyFilters() {

        if (reportListFragment == null) {
            return;
        }

        String keyword = editSearch.getText() == null
                ? "" : editSearch.getText().toString();

        String type = FILTER_ALL;

        int selectedTab = browseTabs.getSelectedTabPosition();

        if (selectedTab == 1) {
            type = Report.TYPE_LOST;
        } else if (selectedTab == 2) {
            type = Report.TYPE_FOUND;
        }

        String category = dropdownCategory.getText().toString();

        if (allCategories.equals(category)) {
            category = FILTER_ALL;
        }

        String building = dropdownBuilding.getText().toString();

        if (allBuildings.equals(building)) {
            building = FILTER_ALL;
        }

        reportListFragment.updateFilters(
                keyword, type, category, building);
    }

    private void clearFilters() {

        editSearch.setText("");
        dropdownCategory.setText(allCategories, false);
        dropdownBuilding.setText(allBuildings, false);

        TabLayout.Tab allTab = browseTabs.getTabAt(0);

        if (allTab != null) {
            allTab.select();
        }

        applyFilters();
        editSearch.clearFocus();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        super.onSaveInstanceState(outState);

        outState.putString("keyword",
                editSearch.getText() == null
                        ? "" : editSearch.getText().toString());

        outState.putString("category",
                dropdownCategory.getText().toString());

        outState.putString("building",
                dropdownBuilding.getText().toString());

        outState.putInt("selectedTab",
                browseTabs.getSelectedTabPosition());
    }

    @Override
    protected void onStart() {
        super.onStart();

        powerReceiver = new PowerConnectionReceiver();

        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_POWER_CONNECTED);
        filter.addAction(Intent.ACTION_POWER_DISCONNECTED);

        ContextCompat.registerReceiver(
                this,
                powerReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
        );
    }

    @Override
    protected void onStop() {

        if (powerReceiver != null) {
            unregisterReceiver(powerReceiver);
            powerReceiver = null;
        }

        super.onStop();
    }
}



