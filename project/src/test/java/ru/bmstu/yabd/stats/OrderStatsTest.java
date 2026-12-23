package ru.bmstu.yabd.stats;

import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderStatsTest {

    /** Контрольный пример: заказ A встречается дважды, B — один раз. */
    private static final String CSV = """
            orderId,product,quantity,price
            A,Laptop,1,100
            A,Laptop,1,100
            B,Mouse,1,50
            """;

    @Test
    void duplicateOrderIdIsCountedOnce() throws Exception {
        OrderStats.Summary summary = OrderStats.summarize(OrderStats.parseCsv(new StringReader(CSV)));

        // assertAll выводит обе ошибки сразу: и число заказов, и выручку.
        assertAll("дубль orderId A не должен учитываться дважды",
                () -> assertEquals(2, summary.orders(),
                        "число уникальных заказов: A и B"),
                () -> assertEquals(new BigDecimal("150.00"), summary.revenue(),
                        "выручка уникальных заказов: 100 + 50"));
    }

    @Test
    void revenueIsPriceTimesQuantity() throws Exception {
        String csv = """
                orderId,product,quantity,price
                A,Laptop,2,75.00
                B,Mouse,1,50.00
                """;
        OrderStats.Summary summary = OrderStats.summarize(OrderStats.parseCsv(new StringReader(csv)));

        assertEquals(2, summary.orders());
        assertEquals(new BigDecimal("200.00"), summary.revenue(),
                "2 * 75.00 + 1 * 50.00 = 200.00");
    }

    @Test
    void rerunDoesNotChangeResult() throws Exception {
        OrderStats.Summary first = OrderStats.summarize(OrderStats.parseCsv(new StringReader(CSV)));
        OrderStats.Summary second = OrderStats.summarize(OrderStats.parseCsv(new StringReader(CSV)));

        assertEquals(first, second,
                "повторная обработка тех же строк должна давать тот же результат");
        assertEquals(2, second.orders());
        assertEquals(new BigDecimal("150.00"), second.revenue());
    }
}
