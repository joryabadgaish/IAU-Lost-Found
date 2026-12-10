package com.example.iaulostfound;

import android.content.Context;
import android.location.Location;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class CollectionPointsAdapter extends RecyclerView.Adapter<CollectionPointsAdapter.VH> {

    public interface Listener {
        void onOpenMap(CollectionPoint point);

        default void onSelect(CollectionPoint point) {}
    }

    private final List<CollectionPoint> items;
    private final Listener listener;
    @Nullable private Location userLocation;

    public CollectionPointsAdapter(List<CollectionPoint> items, Listener listener) {
        this.items = items;
        this.listener = listener;
    }

    public void setUserLocation(@Nullable Location location) {
        this.userLocation = location;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_collection_point, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final CollectionPoint p = items.get(position);
        Context context = h.itemView.getContext();

        h.name.setText(p.name);
        h.building.setText(p.building);
        h.example.setVisibility(p.example ? View.VISIBLE : View.GONE);
        h.instructions.setText(p.instructions);

        if (userLocation == null) {
            h.distance.setVisibility(View.GONE);
        } else {
            float[] result = new float[1];
            Location.distanceBetween(userLocation.getLatitude(), userLocation.getLongitude(),
                    p.latitude, p.longitude, result);
            h.distance.setText(context.getString(R.string.cp_distance,
                    formatDistance(context, result[0])));
            h.distance.setVisibility(View.VISIBLE);
        }

        h.itemView.setOnClickListener(v -> listener.onSelect(p));
        h.openMap.setOnClickListener(v -> listener.onOpenMap(p));
    }

    private static String formatDistance(Context context, float meters) {
        if (meters < 1000f) {
            return String.format(Locale.getDefault(), "%d m", Math.round(meters));
        }
        return String.format(Locale.getDefault(), "%.1f km", meters / 1000f);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static final class VH extends RecyclerView.ViewHolder {
        final TextView name, building, example, instructions, distance;
        final View openMap;

        VH(@NonNull View v) {
            super(v);
            name = v.findViewById(R.id.cpName);
            building = v.findViewById(R.id.cpBuilding);
            example = v.findViewById(R.id.cpExample);
            instructions = v.findViewById(R.id.cpInstructions);
            distance = v.findViewById(R.id.cpDistance);
            openMap = v.findViewById(R.id.cpBtnMap);
        }
    }
}
