package com.example.iaulostfound;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class ReportInfoFragment extends Fragment {

    public ReportInfoFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_report_info,
                container, false);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        long reportId = requireActivity().getIntent()
                .getLongExtra(Report.EXTRA_REPORT_ID, -1);

        if (reportId < 0) {
            return;
        }

        Report report = ReportDbHelper
                .getInstance(requireContext())
                .getReportById(reportId);

        if (report == null) {
            return;
        }

        TextView date = view.findViewById(R.id.txtInfoDate);
        TextView building = view.findViewById(R.id.txtInfoBuilding);
        TextView location = view.findViewById(R.id.txtInfoLocation);

        date.setText(report.getDate());
        building.setText(report.getBuilding());
        location.setText(report.getSpecificLocation());

        View collectionRow =
                view.findViewById(R.id.rowCollectionPoint);

        TextView collectionPoint =
                view.findViewById(R.id.txtInfoCollectionPoint);

        String point = report.getCollectionPoint();

        if (point != null && !point.trim().isEmpty()) {
            collectionPoint.setText(point);
            collectionRow.setVisibility(View.VISIBLE);
        } else {
            collectionRow.setVisibility(View.GONE);
        }
    }
}

