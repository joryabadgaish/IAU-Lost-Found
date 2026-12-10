
package com.example.iaulostfound;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ReportListFragment extends Fragment {

    private static final String FILTER_ALL = "All";

    private ReportAdapter adapter;
    private RecyclerView recyclerReports;
    private TextView txtEmptyReports;
    private ReportDbHelper dbHelper;

    private String keyword = "";
    private String type = FILTER_ALL;
    private String category = FILTER_ALL;
    private String building = FILTER_ALL;

    public ReportListFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_report_list,
                container, false);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        recyclerReports = view.findViewById(R.id.recyclerReports);
        txtEmptyReports = view.findViewById(R.id.txtEmptyReports);

        dbHelper = ReportDbHelper.getInstance(requireContext());

        recyclerReports.setLayoutManager(
                new LinearLayoutManager(requireContext()));

        adapter = new ReportAdapter(report ->
                Navigator.openWithReportId(
                        requireActivity(),
                        Navigator.ITEM_DETAILS,
                        report.getId()));

        recyclerReports.setAdapter(adapter);

        loadReports();
    }

    public void updateFilters(String keyword, String type,
                              String category, String building) {

        this.keyword = keyword;
        this.type = type;
        this.category = category;
        this.building = building;

        if (getView() != null && adapter != null) {
            loadReports();
        }
    }

    private void loadReports() {

        List<Report> reports = dbHelper.searchReports(
                keyword, type, category, building);

        adapter.setReports(reports);

        boolean isEmpty = reports.isEmpty();

        txtEmptyReports.setVisibility(
                isEmpty ? View.VISIBLE : View.GONE);

        recyclerReports.setVisibility(
                isEmpty ? View.GONE : View.VISIBLE);

        TextView resultsCount = requireActivity()
                .findViewById(R.id.txtResultsCount);

        if (resultsCount != null) {

            int count = reports.size();

            resultsCount.setText(
                    getResources().getQuantityString(
                            R.plurals.browse_results_count,
                            count,
                            count));
        }
    }

    @Override
    public void onResume() {
        super.onResume();

        if (adapter != null && getView() != null) {
            loadReports();
        }
    }

    @Override
    public void onDestroyView() {
        recyclerReports.setAdapter(null);
        recyclerReports = null;
        txtEmptyReports = null;
        adapter = null;

        super.onDestroyView();
    }
}

