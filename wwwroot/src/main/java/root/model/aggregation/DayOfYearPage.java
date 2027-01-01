package root.model.aggregation;

import java.time.LocalDate;

public record DayOfYearPage(int year, int dayOfYear, int month, String page) {

    public DayOfYearPage(int year, int dayOfYear, String page) {
        this(year, dayOfYear, LocalDate.ofYearDay(year, dayOfYear).getMonthValue() - 1, page);
    }
}
