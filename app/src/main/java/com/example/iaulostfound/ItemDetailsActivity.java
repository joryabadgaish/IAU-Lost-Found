package com.example.iaulostfound;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ItemDetailsActivity extends AppCompatActivity {

    private Report report;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_item_details);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);

                    return insets;
                });

        findViewById(R.id.btnBack)
                .setOnClickListener(v -> finish());

        long reportId = getIntent().getLongExtra(
                Report.EXTRA_REPORT_ID, -1);

        report = ReportDbHelper.getInstance(this)
                .getReportById(reportId);

        if (report == null) {
            Toast.makeText(this,
                    R.string.error_report_not_found,
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }

        displayReport();

        findViewById(R.id.btnShareReport)
                .setOnClickListener(v -> shareReport());
    }

    private void displayReport() {

        TextView title = findViewById(R.id.txtDetailTitle);
        TextView status = findViewById(R.id.txtDetailStatus);
        TextView type = findViewById(R.id.txtDetailType);
        TextView category = findViewById(R.id.txtDetailCategory);
        TextView description = findViewById(
                R.id.txtDetailDescription);

        title.setText(report.getTitle());
        type.setText(getString(
                R.string.share_type, getTypeLabel()));
        category.setText(report.getCategory());
        description.setText(report.getDescription());

        StatusChip.apply(status, report.getStatus());
    }

    private String getTypeLabel() {

        if (Report.TYPE_LOST.equals(report.getType())) {
            return getString(R.string.status_lost);
        }

        if (Report.TYPE_FOUND.equals(report.getType())) {
            return getString(R.string.status_found);
        }

        return report.getType();
    }

    private void shareReport() {

        StringBuilder message = new StringBuilder();

        message.append(getString(R.string.app_name))
                .append("\n\n")
                .append(getString(R.string.share_item,
                        report.getTitle()))
                .append("\n")
                .append(getString(R.string.share_type,
                        getTypeLabel()))
                .append("\n")
                .append(getString(R.string.share_status,
                        report.getStatus()))
                .append("\n")
                .append(getString(R.string.share_category,
                        report.getCategory()))
                .append("\n")
                .append(getString(R.string.share_date,
                        report.getDate()))
                .append("\n")
                .append(getString(R.string.share_building,
                        report.getBuilding()));

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, message.toString());

        try {
            startActivity(Intent.createChooser(
                    intent,
                    getString(R.string.action_share_report)));

        } catch (ActivityNotFoundException e) {

            Toast.makeText(
                    this,
                    R.string.error_no_share_app,
                    Toast.LENGTH_SHORT).show();
        }
    }
}

