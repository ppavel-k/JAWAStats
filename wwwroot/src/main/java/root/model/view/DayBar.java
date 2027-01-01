package root.model.view;

/** One day in a weekly bar chart. {@code heightPx} is precomputed in Java. */
public record DayBar(int dayOfWeekNumber, int value, int heightPx, String color) {
}
