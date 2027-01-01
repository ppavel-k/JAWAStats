package root.unit.model;

import org.junit.jupiter.api.Test;
import root.model.aggregation.DayOfYear;
import root.model.view.Month;
import root.model.view.MonthName;
import root.model.view.WeekDayName;
import root.model.view.Year;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CalendarModelTest {

    @Test
    void monthFirstWeekStartsOnMonday() {
        Month january = new Month(2026, 0);
        assertEquals(LocalDate.of(2025, 12, 29), january.monthWeeks().getFirst().getFirst());
        assertEquals(1, january.firstWeekNumber());
    }

    @Test
    void decemberStartingOnMondayHasNoPadding() {
        Month december = new Month(2025, 11);
        assertEquals(LocalDate.of(2025, 12, 1), december.monthWeeks().getFirst().getFirst());
        assertEquals(7, december.monthWeeks().getFirst().size());
    }

    @Test
    void leapFebruaryContainsFeb29AndStartsOnMonday() {
        Month february = new Month(2024, 1);
        List<LocalDate> allDays = february.monthWeeks().stream().flatMap(List::stream).toList();
        assertTrue(allDays.contains(LocalDate.of(2024, 2, 29)));
        assertEquals(LocalDate.of(2024, 1, 29), february.monthWeeks().getFirst().getFirst());
        assertEquals(7, february.monthWeeks().getFirst().size());
    }

    @Test
    void yearHasTwelveFrenchMonths() {
        Year year = new Year(2025);
        assertEquals(12, year.months().size());
        assertEquals(MonthName.JANVIER, year.months().getFirst().monthName());
        assertEquals(MonthName.DECEMBRE, year.months().getLast().monthName());
        assertEquals("janv.", MonthName.JANVIER.getShortName());
        assertEquals("décembre", MonthName.DECEMBRE.getFullName());
    }

    @Test
    void dayOfYearDerivesMonthWeekdayAndFrenchWeek() {
        DayOfYear leapDay = new DayOfYear(2024, 60);
        assertEquals(LocalDate.of(2024, 2, 29), leapDay.date());
        assertEquals(1, leapDay.month());
        assertEquals(DayOfWeek.THURSDAY, leapDay.dayOfWeek());
        assertEquals(9, leapDay.weekNumber());

        DayOfYear decFirst = new DayOfYear(2025, 335);
        assertEquals(LocalDate.of(2025, 12, 1), decFirst.date());
        assertEquals(11, decFirst.month());
    }

    @Test
    void weekdayNamesAreFrenchAndMondayFirst() {
        assertEquals("lun.", WeekDayName.LUNDI.getShortName());
        assertEquals("dimanche", WeekDayName.DIMANCHE.getFullName());
        assertEquals(0, WeekDayName.LUNDI.ordinal());
    }
}
