package com.finflow.shared.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

class MoneyTest {

    private static final Currency EUR = Currency.getInstance("EUR");

    @Test
    void shouldNormalizeAmountScale() {
        Money money = Money.of("100", "EUR");

        assertEquals(new BigDecimal("100.00"), money.amount());
        assertEquals(EUR, money.currency());
    }

    @Test
    void shouldAddAmountsPrecisely() {
        Money first = Money.of("0.1", "EUR");
        Money second = Money.of("0.2", "EUR");

        Money result = first.add(second);

        assertEquals(Money.of("0.30", "EUR"), result);
    }

    @Test
    void shouldSubtractAmounts() {
        Money first = Money.of("100", "EUR");
        Money second = Money.of("40", "EUR");

        Money result = first.subtract(second);

        assertEquals(Money.of("60.00", "EUR"), result);
    }

    @Test
    void shouldRejectInvalidPrecision() {
        assertThrows(
                ArithmeticException.class,
                () -> Money.of("10.123", "EUR")
        );
    }

    @Test
    void shouldRejectAdditionWithDifferentCurrencies() {
        Money euros = Money.of("10", "EUR");
        Money dollars = Money.of("10", "USD");

        assertThrows(
                IllegalArgumentException.class,
                () -> euros.add(dollars)
        );
    }

    @Test
    void shouldRejectSubtractionWithDifferentCurrencies() {
        Money euros = Money.of("10", "EUR");
        Money dollars = Money.of("10", "USD");

        assertThrows(
                IllegalArgumentException.class,
                () -> euros.subtract(dollars)
        );
    }

    @Test
    void shouldRejectNullAmount() {
        assertThrows(
                NullPointerException.class,
                () -> new Money(null, EUR)
        );
    }

    @Test
    void shouldRejectNullCurrency() {
        assertThrows(
                NullPointerException.class,
                () -> new Money(BigDecimal.TEN, null)
        );
    }

    @Test
    void shouldRejectNullOperand() {
        Money money = Money.of("10", "EUR");

        assertThrows(
                NullPointerException.class,
                () -> money.add(null)
        );
    }

    @Test
    void shouldHaveValueBasedEquality() {
        Money first = Money.of("10", "EUR");
        Money second = Money.of("10.00", "EUR");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void shouldNotBeEqualWithDifferentCurrencies() {
        Money euros = Money.of("10", "EUR");
        Money dollars = Money.of("10", "USD");

        assertNotEquals(euros, dollars);
    }

    @Test
    void shouldSupportNegativeAmounts() {
        Money result = Money.of("10", "EUR")
                .subtract(Money.of("20", "EUR"));

        assertEquals(Money.of("-10.00", "EUR"), result);
        assertTrue(result.isNegative());
    }

    @Test
    void shouldIdentifyPositiveAmounts() {
        Money money = Money.of("10", "EUR");

        assertTrue(money.isPositive());
        assertFalse(money.isNegative());
        assertFalse(money.isZero());
    }

    @Test
    void shouldCreateZeroAmount() {
        Money money = Money.zero(EUR);

        assertEquals(new BigDecimal("0.00"), money.amount());
        assertTrue(money.isZero());
        assertFalse(money.isPositive());
        assertFalse(money.isNegative());
    }

    @Test
    void shouldRemainImmutableAfterAddition() {
        Money original = Money.of("100", "EUR");

        Money result = original.add(Money.of("50", "EUR"));

        assertEquals(Money.of("100", "EUR"), original);
        assertEquals(Money.of("150", "EUR"), result);
        assertNotSame(original, result);
    }

    @Test
    void shouldRespectCurrencyScale() {
        Money yen = Money.of("100", "JPY");

        assertEquals(new BigDecimal("100"), yen.amount());

        assertThrows(
                ArithmeticException.class,
                () -> Money.of("100.50", "JPY")
        );
    }

    @Test
    void shouldRejectCurrencyWithoutDefinedScale() {
        assertThrows(
                IllegalArgumentException.class,
                () -> Money.of("100", "XXX")
        );
    }
}