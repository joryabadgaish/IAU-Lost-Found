package com.example.iaulostfound;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;


public class MyReportsAdapter extends RecyclerView.Adapter<MyReportsAdapter.VH> {

    public interface Listener {
        void onOpen(Report report);
        void onEdit(Report report);
        void onDelete(Report report);
        void onMarkReturned(Report report);
    }

    private final List<Report> items = new ArrayList<>();
    private final Listener listener;

    public MyReportsAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Report> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_my_report, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final Report r = items.get(position);

        h.title.setText(r.getTitle());
        h.location.setText(h.itemView.getContext().getString(
                R.string.mr_location_fmt, r.getBuilding(), r.getSpecificLocation()));
        h.date.setText(h.itemView.getContext().getString(R.string.mr_date_fmt,
                h.itemView.getContext().getString(Report.TYPE_FOUND.equals(r.getType())
                        ? R.string.mr_type_found : R.string.mr_type_lost),
                r.getDate()));
        StatusChip.apply(h.status, r.getStatus());

        // Already returned reports cannot be marked again.
        h.returned.setEnabled(!Report.STATUS_RETURNED.equals(r.getStatus()));

        h.itemView.setOnClickListener(v -> listener.onOpen(r));
        h.edit.setOnClickListener(v -> listener.onEdit(r));
        h.delete.setOnClickListener(v -> listener.onDelete(r));
        h.returned.setOnClickListener(v -> listener.onMarkReturned(r));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static final class VH extends RecyclerView.ViewHolder {
        final TextView title, status, location, date;
        final MaterialButton edit, delete, returned;

        VH(@NonNull View v) {
            super(v);
            title = v.findViewById(R.id.mrTitle);
            status = v.findViewById(R.id.mrStatus);
            location = v.findViewById(R.id.mrLocation);
            date = v.findViewById(R.id.mrDate);
            edit = v.findViewById(R.id.mrBtnEdit);
            delete = v.findViewById(R.id.mrBtnDelete);
            returned = v.findViewById(R.id.mrBtnReturned);
        }
    }
}
