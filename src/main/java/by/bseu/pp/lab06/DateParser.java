package by.bseu.pp.lab06;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public final class DateParser {
    private static final DateTimeFormatter RU_STRICT = DateTimeFormatter.ofPattern("dd.MM.uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private DateParser() { }

    /** TODO 1. ISO uuuu-MM-dd или dd.MM.uuuu, без пробелов; невозможные даты запрещены. */
    public static LocalDate parseDate(String text) {
        if (text == null || text.isBlank()) {
            throw new DataFormatException("date: пустая дата");
        }
        try {
            if (text.matches("\\d{4}-\\d{2}-\\d{2}")) {
                return LocalDate.parse(text, DateTimeFormatter.ISO_LOCAL_DATE);
            }
            if (text.matches("\\d{2}\\.\\d{2}\\.\\d{4}")) {
                return LocalDate.parse(text, RU_STRICT);
            }
            throw new DataFormatException("date: неподдерживаемый формат " + text);
        } catch (DateTimeParseException ex) {
            throw new DataFormatException("date: некорректная дата " + text, ex);
        }
    }
}
