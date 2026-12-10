package com.example.iaulostfound;

import android.content.res.ColorStateList;
import android.view.Gravity;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

public final class StatusChip {

    private StatusChip() {}

    public static void apply(TextView chip, String status) {
        int label;
        int background;
        int textColor;
        int icon;

        if (Report.STATUS_FOUND.equals(status)) {
            label = R.string.status_found;
            background = R.drawable.bg_chip_found;
            textColor = R.color.colorFound;
            icon = R.drawable.ic_chip_check;
        } else if (Report.STATUS_RETURNED.equals(status)) {
            label = R.string.status_returned;
            background = R.drawable.bg_chip_returned;
            textColor = R.color.colorReturned;
            icon = R.drawable.ic_chip_refresh;
        } else if (Report.STATUS_PENDING.equals(status)) {
            label = R.string.status_pending;
            background = R.drawable.bg_chip_pending;
            textColor = R.color.colorTextSecondary;
            icon = R.drawable.ic_chip_clock;
        } else { // LOST (default)
            label = R.string.status_lost;
            background = R.drawable.bg_chip_lost;
            textColor = R.color.colorLost;
            icon = R.drawable.ic_chip_alert;
        }

        int color = ContextCompat.getColor(chip.getContext(), textColor);
        chip.setText(label);
        chip.setBackgroundResource(background);
        chip.setTextColor(color);

        // Icon + text, both in the status color (team style guide)
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setCompoundDrawablesRelativeWithIntrinsicBounds(icon, 0, 0, 0);
        chip.setCompoundDrawableTintList(ColorStateList.valueOf(color));
        chip.setCompoundDrawablePadding(
                Math.round(4 * chip.getResources().getDisplayMetrics().density));
    }
}
