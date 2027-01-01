@import root.model.view.OverviewView
@import root.model.view.OverviewView.RefererRow
@import root.model.view.OverviewView.RefererEntry

@param OverviewView overview

Referer view
<table class="refererView">
    @for (RefererRow row : overview.referers())
        <tr>
            <td>
                <br/><br/><br/>
                ${row.monthName().getFullName()}
            </td>
        </tr>
        <tr>
            <td>
                @for (RefererEntry entry : row.entries())
                    ${entry.referer()} : ${entry.hits()}<br/>
                @endfor
            </td>
        </tr>
    @endfor
</table>
