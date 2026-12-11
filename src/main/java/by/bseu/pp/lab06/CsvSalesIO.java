package by.bseu.pp.lab06;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class CsvSalesIO {
    public static final String HEADER = "id;date;customer;category;amount";
    private static final String AMOUNT_PATTERN = "[0-9]+(?:\\.[0-9]+)?(?:[eE][+-]?[0-9]+)?";

    private CsvSalesIO() { }

    /** TODO 2. Ровно пять полей. split с -1 сохраняет пустое последнее поле. */
    public static Sale parseLine(String line, int lineNumber) {
        if (line == null || line.isBlank()) {
            throw new DataFormatException("CSV строка " + lineNumber + ": пустая строка");
        }
        String[] parts = line.split(";", -1);
        if (parts.length != 5) {
            throw new DataFormatException("CSV строка " + lineNumber + ": ожидалось 5 полей, получено " + parts.length);
        }

        String id = parts[0];
        String dateRaw = parts[1];
        String customer = parts[2];
        String category = parts[3];
        String amountRaw = parts[4];

        if (!amountRaw.matches(AMOUNT_PATTERN)) {
            throw new DataFormatException("CSV строка " + lineNumber + ": amount: некорректная сумма " + amountRaw);
        }

        double amount;
        try {
            amount = Double.parseDouble(amountRaw);
        } catch (NumberFormatException ex) {
            throw new DataFormatException("CSV строка " + lineNumber + ": amount: некорректная сумма " + amountRaw, ex);
        }

        try {
            LocalDate date = DateParser.parseDate(dateRaw);
            return new Sale(id, date, customer, category, amount);
        } catch (IllegalArgumentException ex) {
            throw new DataFormatException("CSV строка " + lineNumber + ": " + ex.getMessage(), ex);
        }
    }

    /** TODO 3. UTF-8, обязательный заголовок, BOM допустим только перед заголовком.
     * Пустые строки пропускаются. При ошибке импорт целиком отклоняется. */
    public static List<Sale> read(Path path) throws IOException {
        Checks.path(path);
        List<Sale> result = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new DataFormatException("CSV строка 1: файл пуст, отсутствует заголовок");
            }
            if (headerLine.startsWith("\uFEFF")) {
                headerLine = headerLine.substring(1);
            }
            if (!HEADER.equals(headerLine)) {
                throw new DataFormatException("CSV строка 1: неверный заголовок: " + headerLine);
            }

            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                result.add(parseLine(line, lineNumber));
            }
        }
        return result;
    }

    /** TODO 4. Проверки до открытия файла. Создать папки, перезаписать файл в UTF-8.
     * Дата ISO, сумма через Double.toString, порядок и повторы сохраняются. */
    public static void write(Path path, List<Sale> sales) throws IOException {
        Checks.path(path);
        Checks.sales(sales);

        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write(HEADER);
            writer.newLine();
            for (Sale sale : sales) {
                writer.write(String.join(";",
                        sale.getId(),
                        sale.getDate().toString(),
                        sale.getCustomer(),
                        sale.getCategory(),
                        Double.toString(sale.getAmount())
                ));
                writer.newLine();
            }
        }
    }
}
