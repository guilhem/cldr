import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Executable examples for the proposed units. Input and output use the TSV's ASCII notation. */
class CheckDecimalTime {
    private static final long MILLIS_PER_DECIMAL_SECOND = 864;
    private static final Pattern CLOCK = Pattern.compile("(0?[0-9]):([0-9]{2})(?::([0-9]{2}))?");
    private static final DateTimeFormatter UTC_MILLIS =
            new DateTimeFormatterBuilder().appendInstant(3).toFormatter(Locale.ROOT);

    static String format(LocalTime civil, boolean includeSeconds) {
        long seconds = civil.toNanoOfDay() / 1_000_000 / MILLIS_PER_DECIMAL_SECOND;
        String hm = String.format(Locale.ROOT, "%d:%02d", seconds / 10_000, seconds / 100 % 100);
        return includeSeconds ? hm + String.format(Locale.ROOT, ":%02d", seconds % 100) : hm;
    }

    static String possibleInstants(String text, LocalDate date, ZoneId zone) {
        Matcher m = CLOCK.matcher(text);
        if (!m.matches()) {
            return "invalid";
        }
        int seconds = (Integer.parseInt(m.group(1)) * 100 + Integer.parseInt(m.group(2))) * 100;
        if (m.group(3) != null) {
            seconds += Integer.parseInt(m.group(3));
        }
        LocalTime time = LocalTime.ofNanoOfDay(seconds * MILLIS_PER_DECIMAL_SECOND * 1_000_000);
        LocalDateTime local = date.atTime(time);
        List<String> instants = new ArrayList<>();
        for (var offset : zone.getRules().getValidOffsets(local)) {
            instants.add(UTC_MILLIS.format(local.toInstant(offset)));
        }
        return instants.isEmpty() ? "gap" : String.join("|", instants);
    }

    public static void main(String[] args) throws Exception {
        List<String> rows = Files.readAllLines(Path.of(args[0]));
        for (String row : rows.subList(1, rows.size())) {
            String[] fields = row.split("\t");
            ZoneId zone = ZoneId.of(fields[1]);
            String input = fields[3];
            String actual = switch (fields[0]) {
                case "format-minute", "format-second" -> format(Instant.parse(input)
                        .atZone(zone).toLocalTime(), fields[0].equals("format-second"));
                case "parse" -> possibleInstants(input, LocalDate.parse(fields[2]), zone);
                default -> throw new IllegalArgumentException(row);
            };
            if (!actual.equals(fields[4])) {
                throw new AssertionError(row + " produced " + actual);
            }
        }
        System.out.println((rows.size() - 1) + " decimal-time examples passed");
    }
}
