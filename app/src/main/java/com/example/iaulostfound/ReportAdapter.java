package com.example.iaulostfound;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ReportAdapter extends
        RecyclerView.Adapter<ReportAdapter.ReportViewHolder> {

    private final List<Report> reports = new ArrayList<>();
    private final OnReportClickListener listener;

    public interface OnReportClickListener {
        void onReportClick(Report report);
    }

    public ReportAdapter(OnReportClickListener listener) {
        this.listener = listener;
    }

    // Update the displayed reports.
    public void setReports(List<Report> newReports) {
        reports.clear();
        reports.addAll(newReports);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recent_report, parent, false);

        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ReportViewHolder holder, int position) {

        Report report = reports.get(position);

        holder.title.setText(report.getTitle());
        holder.location.setText(report.getBuilding());
        holder.date.setText(report.getDate());

        StatusChip.apply(holder.status, report.getStatus());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onReportClick(report);
            }
        });
    }

    @Override
    public int getItemCount() {
        return reports.size();
    }

    static class ReportViewHolder extends RecyclerView.ViewHolder {

        final TextView title;
        final TextView status;
        final TextView location;
        final TextView date;

        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);

            title = itemView.findViewById(R.id.itemTitle);
            status = itemView.findViewById(R.id.itemStatus);
            location = itemView.findViewById(R.id.itemLocation);
            date = itemView.findViewById(R.id.itemDate);
        }
    }
}

