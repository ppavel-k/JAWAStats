@import root.model.view.OverviewView

@param OverviewView overview

@template.mainLayout(
centralViewPort = @`

    <div class="col s12">
        <h5 style="text-align: right; padding-right: 4%;">Last processed date ${overview.lastProcessed()}</h5>
    </div>

    <div class="container" style="margin-left: 3%;">
        <div class="masonry row">
            <h2>Site(s): ${String.join(", ", overview.hosts())}</h2>
            <hr/>
            Available years:
            <table>
                <tr>
                    @for(Integer year : overview.availableYears())
                        <td><a href="/year/${year}">${year}</a></td>
                    @endfor
                </tr>
            </table>

            <br/><br/><br/>

            @template.monthlyView(overview = overview)

            <br/><br/><br/>
            @template.weeklyView(overview = overview)

            <br/><br/><br/>
            @template.refererView(overview = overview)

        </div>
    </div>

`
)
