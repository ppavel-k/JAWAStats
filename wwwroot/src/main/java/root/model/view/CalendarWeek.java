package root.model.view;

import java.time.LocalDate;
import java.util.List;

/** A calendar week: its days (may span two months) and the precomputed bars. */
public record CalendarWeek(int weekNumber, List<LocalDate> days, List<DayBar> bars) {
}
