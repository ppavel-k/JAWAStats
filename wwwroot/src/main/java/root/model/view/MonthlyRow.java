package root.model.view;

/** One month's aggregated totals, precomputed in Java for the monthly table. */
public record MonthlyRow(MonthName monthName, long pageHits, long uniqueHosts, long totalHits,
                         long botHits, long assetHits, long uniqueAllHosts) {
}
