package root.model.view;

import java.util.List;

public record MonthCalendar(MonthName monthName, List<CalendarWeek> weeks) {
}
