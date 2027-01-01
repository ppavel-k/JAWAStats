@import root.model.view.OverviewView
@import root.model.view.CalendarWeek
@import root.model.view.DayBar
@import java.time.LocalDate

@param OverviewView overview

Weekly view
<table class="weeklyView">
    @for (root.model.view.MonthCalendar month : overview.months())
        <tr>
            <td colspan="7">
                <hr/>
                <h2>${month.monthName().getFullName()}</h2>
            </td>
        </tr>
        @for (CalendarWeek week : month.weeks())
            <tr>
                @for (DayBar bar : week.bars())
                    <td style="vertical-align:bottom; text-align: center;">
                        @if (bar.value() != 0)
                            ${bar.value()}
                        @endif
                        <div style="height:${bar.heightPx()}px; background-color:${bar.color()}; color:white; display:block; width:50px; margin:0px; padding-bottom: 2px; text-align:center; font-family:Arial"></div>
                    </td>
                @endfor
            </tr>
            <tr>
                @for (LocalDate day : week.days())
                    <td align="right">
                        @if (day.getMonth().getValue() - 1 == month.monthName().ordinal())
                            <strong>${day.getDayOfMonth()}</strong>
                        @else
                            <span style="color: lightgrey">${day.getDayOfMonth()}</span>
                        @endif
                    </td>
                @endfor
            </tr>
        @endfor
    @endfor
</table>
