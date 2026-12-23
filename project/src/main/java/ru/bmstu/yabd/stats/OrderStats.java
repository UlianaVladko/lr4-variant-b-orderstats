package ru.bmstu.yabd.stats;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Статистика заказов.
 *
 * <p>Предметная область взята из seminar2-demo (Order: product, quantity, price;
 * формула выручки из OrderService.stats(): price * quantity), но без Spring,
 * Kafka и HTTP: это обычный консольный расчёт.</p>
 *
 * <p>Правило проекта: один orderId учитывается один раз (оставляем первое
 * вхождение). Поэтому повторная загрузка тех же строк не меняет результат.</p>
 */
public final class OrderStats {

    /** Одна строка входного файла. */
    public record Order(String orderId, String product, int quantity, BigDecimal price) {

        /** Выручка заказа: цена * количество (как в OrderService.stats()). */
        public BigDecimal revenue() {
            return price.multiply(BigDecimal.valueOf(quantity));
        }
    }

    /** Итог расчёта: число уникальных заказов и их выручка. */
    public record Summary(int orders, BigDecimal revenue) {
    }

    private OrderStats() {
    }

    /**
     * Читает CSV с заголовком {@code orderId,product,quantity,price}.
     * Пустые строки пропускаются, лишние пробелы обрезаются.
     */
    public static List<Order> parseCsv(Reader reader) throws IOException {
        List<Order> orders = new ArrayList<>();
        try (BufferedReader in = new BufferedReader(reader)) {
            String header = in.readLine();
            if (header == null || !isExpectedHeader(header)) {
                throw new IllegalArgumentException(
                        "Ожидался заголовок orderId,product,quantity,price");
            }
            String line;
            int lineNo = 1;
            while ((line = in.readLine()) != null) {
                lineNo++;
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length != 4) {
                    throw new IllegalArgumentException(
                            "Строка " + lineNo + ": ожидалось 4 поля, получено " + parts.length);
                }
                String orderId = parts[0].trim();
                String product = parts[1].trim();
                if (orderId.isEmpty()) {
                    throw new IllegalArgumentException("Строка " + lineNo + ": пустой orderId");
                }
                int quantity = Integer.parseInt(parts[2].trim());
                if (quantity <= 0) {
                    throw new IllegalArgumentException(
                            "Строка " + lineNo + ": quantity должно быть больше 0");
                }
                BigDecimal price = new BigDecimal(parts[3].trim());
                if (price.signum() < 0) {
                    throw new IllegalArgumentException(
                            "Строка " + lineNo + ": price не может быть отрицательной");
                }
                orders.add(new Order(orderId, product, quantity, price));
            }
        }
        return orders;
    }

    /**
     * Считает число уникальных заказов и выручку.
     * Дубли по orderId отбрасываются: учитывается только первое вхождение.
     */
    public static Summary summarize(List<Order> rows) {
        // Правило проекта: один orderId учитывается один раз.
        Collection<Order> unique = deduplicate(rows);

        BigDecimal revenue = unique.stream()
                .map(Order::revenue)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        return new Summary(unique.size(), revenue);
    }

    private static Collection<Order> deduplicate(List<Order> rows) {
        Map<String, Order> uniqueById = new LinkedHashMap<>();
        for (Order order : rows) {
            uniqueById.putIfAbsent(order.orderId(), order);
        }
        return uniqueById.values();
    }

    private static boolean isExpectedHeader(String header) {
        String[] actual = header.trim().toLowerCase().split(",", -1);
        String[] expected = {"orderid", "product", "quantity", "price"};
        if (actual.length != expected.length) {
            return false;
        }
        for (int i = 0; i < expected.length; i++) {
            if (!expected[i].equals(actual[i].trim())) {
                return false;
            }
        }
        return true;
    }
}
