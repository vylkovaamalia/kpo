package orders;

import orders.domain.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {
    @Test
    void startsAsNew() {
        var order = Order.create("student1", 30000, "Book");
        assertEquals(Order.Status.NEW, order.status());
        assertEquals(30000, order.amount());
    }

    @Test
    void eachPurchaseHasItsOwnId() {
        var first = Order.create("a", 100, "Book");
        var second = Order.create("a", 100, "Book");
        assertNotEquals(first.id(), second.id());
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    void rejectsNonPositiveAmount(long amount) {
        assertThrows(IllegalArgumentException.class, () -> Order.create("a", amount, "Book"));
    }

    @Test
    void requiresDescriptionAndUser() {
        assertThrows(IllegalArgumentException.class, () -> Order.create("a", 100, " "));
        assertThrows(IllegalArgumentException.class, () -> Order.create("", 100, "Book"));
    }
}
