package com.example.iaulostfound;

public class LostItemsFragment extends ReportListFragment {

    @Override
    public void updateFilters(String keyword, String type,
                              String category, String building) {

        super.updateFilters(
                keyword,
                Report.TYPE_LOST,
                category,
                building);
    }
}
