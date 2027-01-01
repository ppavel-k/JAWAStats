package root.model.aggregation;

import java.time.LocalDate;

public record DayOfYearBot(int year, int dayOfYear, int month, String bot) {

    public DayOfYearBot(int year, int dayOfYear, String bot) {
        this(year, dayOfYear, LocalDate.ofYearDay(year, dayOfYear).getMonthValue() - 1, bot);
    }
}
