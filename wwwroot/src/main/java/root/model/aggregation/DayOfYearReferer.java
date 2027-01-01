package root.model.aggregation;

import java.time.LocalDate;

public record DayOfYearReferer(int year, int dayOfYear, int month, String referer) {

    public DayOfYearReferer(int year, int dayOfYear, String referer) {
        this(year, dayOfYear, LocalDate.ofYearDay(year, dayOfYear).getMonthValue() - 1, referer);
    }
}
