package root.model.aggregation;

import java.time.LocalDate;

public record DayOfYearHost(int year, int dayOfYear, int month, String host) {

    public DayOfYearHost(int year, int dayOfYear, String host) {
        this(year, dayOfYear, LocalDate.ofYearDay(year, dayOfYear).getMonthValue() - 1, host);
    }
}
