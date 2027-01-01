package root.model.view;

import java.util.List;

/**
 * Fully sanitized, non-null view model for the index page.
 * All aggregation and formatting happens in {@code ReportService}; templates only iterate.
 */
public record OverviewView(
        int year,
        String lastProcessed,
        List<String> hosts,
        List<Integer> availableYears,
        List<MonthlyRow> monthlyRows,
        List<MonthCalendar> months,
        List<RefererRow> referers
) {
    public record RefererRow(MonthName monthName, List<RefererEntry> entries) {
    }

    public record RefererEntry(String referer, int hits) {
    }
}
