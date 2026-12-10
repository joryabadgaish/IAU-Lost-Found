package com.example.iaulostfound;

import android.content.Context;
import android.content.Intent;

public final class StatusBroadcast {

    private StatusBroadcast() {}

    public static final String ACTION_STATUS_CHANGED =
            "com.example.iaulostfound.ACTION_REPORT_STATUS_CHANGED";
    public static final String EXTRA_NEW_STATUS = "extra_new_status";

    public static void send(Context context, long reportId, String newStatus) {
        Intent intent = new Intent(ACTION_STATUS_CHANGED);
        intent.setPackage(context.getPackageName());
        intent.putExtra(Report.EXTRA_REPORT_ID, reportId);
        intent.putExtra(EXTRA_NEW_STATUS, newStatus);
        context.sendBroadcast(intent);
    }
}
