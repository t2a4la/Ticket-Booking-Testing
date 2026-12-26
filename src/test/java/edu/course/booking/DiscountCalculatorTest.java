package edu.course.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DiscountCalculatorTest {

    private final DiscountCalculator calculator = new DiscountCalculator();

@ParameterizedTest
@CsvSource({
        "NEW, 5, true, 7",
        "NEW, 5, false, 5",
        "REGULAR, 5, true, 10",
        "REGULAR, 10, false, 13",
        "PREMIUM, 5, false, 10",
        "PREMIUM, 10, true, 15"
})
void shouldCalculateDiscountForPairwiseCases(
        CustomerType customerType,
        int totalOrdersInLastYear,
        boolean subscribedToNewsletter,
        int expectedDiscount) {

    int actualDiscount = calculator.calculateDiscount(
            customerType,
            totalOrdersInLastYear,
            subscribedToNewsletter
    );

    assertEquals(expectedDiscount, actualDiscount);
}
@Test
void shouldRejectNullCustomerType() {
    assertThrows(IllegalArgumentException.class,
            () -> calculator.calculateDiscount(null, 5, false));
}
@Test
void shouldRejectNegativeOrderCount() {
    assertThrows(IllegalArgumentException.class,
            () -> calculator.calculateDiscount(
                    CustomerType.REGULAR, -1, false));
}
@Test
void shouldRejectInfeasibleCombination() {
    assertThrows(IllegalArgumentException.class,
            () -> calculator.calculateDiscount(
                    CustomerType.NEW, 10, false));
}
@Test
void shouldCapDiscountAtFifteenPercent() {

    int actualDiscount = calculator.calculateDiscount(
            CustomerType.PREMIUM, 10, true);

    assertEquals(15, actualDiscount);
}

}