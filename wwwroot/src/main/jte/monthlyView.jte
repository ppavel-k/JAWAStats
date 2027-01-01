@import root.model.view.OverviewView
@import root.model.view.MonthlyRow

@param OverviewView overview

<table class="monthlyView">
    <thead>
    <tr>
        <td></td>
        @for (MonthlyRow row : overview.monthlyRows())
            <th>${row.monthName().getShortName()}</th>
        @endfor
    </tr>
    </thead>
    <tr>
        <td>Page hits:</td>
        @for (MonthlyRow row : overview.monthlyRows())
            <td>${row.pageHits()}</td>
        @endfor
    </tr>
    <tr>
        <td>Unique hosts (w/o bots):</td>
        @for (MonthlyRow row : overview.monthlyRows())
            <td>${row.uniqueHosts()}</td>
        @endfor
    </tr>
    <tr>
        <td>Total hits:</td>
        @for (MonthlyRow row : overview.monthlyRows())
            <td>${row.totalHits()}</td>
        @endfor
    </tr>
    <tr>
        <td>Bot hits:</td>
        @for (MonthlyRow row : overview.monthlyRows())
            <td>${row.botHits()}</td>
        @endfor
    </tr>
    <tr>
        <td>Asset hits:</td>
        @for (MonthlyRow row : overview.monthlyRows())
            <td>${row.assetHits()}</td>
        @endfor
    </tr>
    <tr>
        <td>Unique hosts (incl. bots):</td>
        @for (MonthlyRow row : overview.monthlyRows())
            <td>${row.uniqueAllHosts()}</td>
        @endfor
    </tr>
</table>
