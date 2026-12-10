package com.example.iaulostfound;

import android.content.ContentValues;
import android.content.Context;


public final class ReportManagementDao {

    private final Context appContext;
    private final ReportDbHelper helper;

    public ReportManagementDao(Context context) {
        this.appContext = context.getApplicationContext();
        this.helper = ReportDbHelper.getInstance(appContext);
    }

    public boolean updateReport(long id, String title, String category, String description,
                                String date, String building, String specificLocation,
                                String collectionPoint) {
        ContentValues v = new ContentValues();
        v.put(ReportContract.COL_TITLE, title);
        v.put(ReportContract.COL_CATEGORY, category);
        v.put(ReportContract.COL_DESCRIPTION, description);
        v.put(ReportContract.COL_DATE, date);
        v.put(ReportContract.COL_BUILDING, building);
        v.put(ReportContract.COL_SPECIFIC_LOCATION, specificLocation);
        v.put(ReportContract.COL_COLLECTION_POINT, collectionPoint);
        v.put(ReportContract.COL_UPDATED_AT, System.currentTimeMillis());
        return update(id, v);
    }

    public boolean updateStatus(long id, String status) {
        ContentValues v = new ContentValues();
        v.put(ReportContract.COL_STATUS, status);
        v.put(ReportContract.COL_UPDATED_AT, System.currentTimeMillis());
        return update(id, v);
    }

    public boolean delete(long id) {
        int rows = helper.getWritableDatabase().delete(ReportContract.TABLE,
                ReportContract.COL_ID + "=?", new String[]{String.valueOf(id)});
        if (rows > 0) notifyChanged();
        return rows > 0;
    }

    private boolean update(long id, ContentValues values) {
        int rows = helper.getWritableDatabase().update(ReportContract.TABLE, values,
                ReportContract.COL_ID + "=?", new String[]{String.valueOf(id)});
        if (rows > 0) notifyChanged();
        return rows > 0;
    }

    private void notifyChanged() {
        appContext.getContentResolver().notifyChange(ReportContract.CONTENT_URI, null);
    }
}
