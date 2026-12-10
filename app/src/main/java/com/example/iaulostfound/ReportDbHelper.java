package com.example.iaulostfound;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.Cursor;
import java.util.ArrayList;
import java.util.List;

public class ReportDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "iau_lost_found.db";
    private static final int DB_VERSION = 1;

    private static ReportDbHelper instance;
    private final Context appContext;

    public static synchronized ReportDbHelper getInstance(Context context) {
        if (instance == null) {
            instance = new ReportDbHelper(context.getApplicationContext());
        }
        return instance;
    }

    private ReportDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.appContext = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + ReportContract.TABLE + " ("
                + ReportContract.COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + ReportContract.COL_TYPE + " TEXT NOT NULL, "
                + ReportContract.COL_TITLE + " TEXT NOT NULL, "
                + ReportContract.COL_CATEGORY + " TEXT NOT NULL, "
                + ReportContract.COL_DESCRIPTION + " TEXT NOT NULL, "
                + ReportContract.COL_DATE + " TEXT NOT NULL, "
                + ReportContract.COL_BUILDING + " TEXT NOT NULL, "
                + ReportContract.COL_SPECIFIC_LOCATION + " TEXT NOT NULL, "
                + ReportContract.COL_STATUS + " TEXT NOT NULL, "
                + ReportContract.COL_CREATED_AT + " INTEGER NOT NULL, "
                + ReportContract.COL_UPDATED_AT + " INTEGER NOT NULL, "
                + ReportContract.COL_COLLECTION_POINT + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Development only: rebuild.
        db.execSQL("DROP TABLE IF EXISTS " + ReportContract.TABLE);
        onCreate(db);
    }

    /** @return new row id, or -1 if the insert failed. */
    public long insertReport(Report r) {
        long now = System.currentTimeMillis();
        ContentValues v = new ContentValues();
        v.put(ReportContract.COL_TYPE, r.getType());
        v.put(ReportContract.COL_TITLE, r.getTitle());
        v.put(ReportContract.COL_CATEGORY, r.getCategory());
        v.put(ReportContract.COL_DESCRIPTION, r.getDescription());
        v.put(ReportContract.COL_DATE, r.getDate());
        v.put(ReportContract.COL_BUILDING, r.getBuilding());
        v.put(ReportContract.COL_SPECIFIC_LOCATION, r.getSpecificLocation());
        v.put(ReportContract.COL_STATUS, r.getStatus());
        v.put(ReportContract.COL_CREATED_AT, now);
        v.put(ReportContract.COL_UPDATED_AT, now);
        v.put(ReportContract.COL_COLLECTION_POINT, r.getCollectionPoint());

        long id = getWritableDatabase().insert(ReportContract.TABLE, null, v);
        if (id != -1) {
            appContext.getContentResolver().notifyChange(ReportContract.CONTENT_URI, null);
        }
        return id;
    }


    // Convert a database row into a Report object.
    private Report cursorToReport(Cursor cursor) {
        Report report = new Report(
                cursor.getString(cursor.getColumnIndexOrThrow(ReportContract.COL_TYPE)),
                cursor.getString(cursor.getColumnIndexOrThrow(ReportContract.COL_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(ReportContract.COL_CATEGORY)),
                cursor.getString(cursor.getColumnIndexOrThrow(ReportContract.COL_DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(ReportContract.COL_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(ReportContract.COL_BUILDING)),
                cursor.getString(cursor.getColumnIndexOrThrow(ReportContract.COL_SPECIFIC_LOCATION)),
                cursor.getString(cursor.getColumnIndexOrThrow(ReportContract.COL_STATUS)),
                cursor.getString(cursor.getColumnIndexOrThrow(ReportContract.COL_COLLECTION_POINT))
        );

        report.setId(
                cursor.getLong(cursor.getColumnIndexOrThrow(ReportContract.COL_ID))
        );

        return report;
    }


    // Retrieve all reports, newest first.
    public List<Report> getAllReports() {
        List<Report> reports = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.query(
                ReportContract.TABLE,
                null,
                null,
                null,
                null,
                null,
                ReportContract.COL_CREATED_AT + " DESC, "
                        + ReportContract.COL_ID + " DESC"
        )) {
            while (cursor.moveToNext()) {
                reports.add(cursorToReport(cursor));
            }
        }

        return reports;
    }


    // Retrieve a single report by its ID.
    public Report getReportById(long id) {
        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.query(
                ReportContract.TABLE,
                null,
                ReportContract.COL_ID + " = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        )) {
            if (cursor.moveToFirst()) {
                return cursorToReport(cursor);
            }
        }

        return null;
    }


    // Search and filter reports.
    public List<Report> searchReports(String keyword, String type,
                                      String category, String building) {

        List<Report> reports = new ArrayList<>();
        List<String> args = new ArrayList<>();
        StringBuilder selection = new StringBuilder("1=1");

        // Search by item title or description.
        if (keyword != null && !keyword.trim().isEmpty()) {
            selection.append(" AND (")
                    .append(ReportContract.COL_TITLE)
                    .append(" LIKE ? OR ")
                    .append(ReportContract.COL_DESCRIPTION)
                    .append(" LIKE ?)");

            String pattern = "%" + keyword.trim() + "%";
            args.add(pattern);
            args.add(pattern);
        }

        // Filter by report type.
        if (type != null && !type.isEmpty()
                && !type.equalsIgnoreCase("All")) {

            selection.append(" AND ")
                    .append(ReportContract.COL_TYPE)
                    .append(" = ?");

            args.add(type);
        }

        // Filter by category.
        if (category != null && !category.isEmpty()
                && !category.equalsIgnoreCase("All")) {

            selection.append(" AND ")
                    .append(ReportContract.COL_CATEGORY)
                    .append(" = ?");

            args.add(category);
        }

        // Filter by building.
        if (building != null && !building.isEmpty()
                && !building.equalsIgnoreCase("All")) {

            selection.append(" AND ")
                    .append(ReportContract.COL_BUILDING)
                    .append(" = ?");

            args.add(building);
        }

        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.query(
                ReportContract.TABLE,
                null,
                selection.toString(),
                args.toArray(new String[0]),
                null,
                null,
                ReportContract.COL_CREATED_AT + " DESC, "
                        + ReportContract.COL_ID + " DESC"
        )) {
            while (cursor.moveToNext()) {
                reports.add(cursorToReport(cursor));
            }
        }

        return reports;
    }




}