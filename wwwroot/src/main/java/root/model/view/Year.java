package root.model.view;

import java.util.Arrays;
import java.util.List;

public record Year(int year, List<Month> months) {

    public Year(int year) {
        this(year, Arrays.stream(MonthName.values())
                .map(name -> new Month(year, name.ordinal()))
                .toList());
    }
}
