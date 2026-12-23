package ru.bmstu.yabd.stats;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * Точка входа. Читает CSV, печатает итог в формате
 * {@code orders=2 revenue=150.00} и завершается.
 *
 * <p>Без аргументов обрабатывает контрольный пример sample-orders.csv из
 * ресурсов класса; путь к другому файлу можно передать первым аргументом.</p>
 */
public final class OrderStatsApp {

    private static final String DEFAULT_RESOURCE = "sample-orders.csv";

    private OrderStatsApp() {
    }

    public static void main(String[] args) {
        try {
            OrderStats.Summary summary = run(args);
            System.out.printf(Locale.ROOT, "orders=%d revenue=%.2f%n",
                    summary.orders(), summary.revenue());
        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
            System.exit(1);
        }
    }

    static OrderStats.Summary run(String[] args) throws IOException {
        List<OrderStats.Order> orders;
        if (args.length > 0) {
            try (Reader reader = Files.newBufferedReader(Path.of(args[0]), StandardCharsets.UTF_8)) {
                orders = OrderStats.parseCsv(reader);
            }
        } else {
            try (InputStream in = OrderStatsApp.class.getClassLoader()
                    .getResourceAsStream(DEFAULT_RESOURCE)) {
                if (in == null) {
                    throw new IllegalStateException("Ресурс " + DEFAULT_RESOURCE + " не найден");
                }
                try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                    orders = OrderStats.parseCsv(reader);
                }
            }
        }
        return OrderStats.summarize(orders);
    }
}
