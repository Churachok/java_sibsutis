package lab6.task14;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Objects;

public class Main {
    public static void main(String[] args) {
        Currency rub = Currency.getInstance("RUB");
        RoundingMode rounding = RoundingMode.HALF_UP;
        Money price = Money.of(new BigDecimal("100"), rub, rounding);
        Money discount = price.percentage(new BigDecimal("12.345"), rounding);
        Money discounted = price.subtract(discount);
        System.out.println("Цена: " + price + ", скидка: " + discount + ", к оплате: " + discounted);
        System.out.println("Цены 100 и 100.00 равны: " + price.equals(new Money(new BigDecimal("100.00"), rub)));

        List<Money> installments = price.allocate(3);
        Money sum = new Money(BigDecimal.ZERO, rub);
        for (Money part : installments) {
            sum = sum.add(part);
        }
        System.out.println("Доли: " + installments + ", сумма: " + sum);
        if (!sum.equals(price)) {
            throw new AssertionError("Доли не дают исходную сумму");
        }

        try {
            price.add(new Money(new BigDecimal("10"), Currency.getInstance("USD")));
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}

record Money(BigDecimal amount, Currency currency) {
    Money {
        amount = amount.setScale(scale(currency), RoundingMode.UNNECESSARY);
    }

    static Money of(BigDecimal amount, Currency currency, RoundingMode rounding) {
        return new Money(amount.setScale(scale(currency), rounding), currency);
    }

    private static int scale(Currency currency) {
        int digits = Objects.requireNonNull(currency).getDefaultFractionDigits();
        if (digits < 0) {
            throw new IllegalArgumentException("Валюта не задаёт дробные разряды");
        }
        return digits;
    }

    Money add(Money other) {
        requireSameCurrency(other);
        return new Money(amount.add(other.amount), currency);
    }

    Money subtract(Money other) {
        requireSameCurrency(other);
        return new Money(amount.subtract(other.amount), currency);
    }

    Money percentage(BigDecimal percent, RoundingMode rounding) {
        return of(amount.multiply(percent).movePointLeft(2), currency, rounding);
    }

    List<Money> allocate(int parts) {
        if (parts < 1) {
            throw new IllegalArgumentException("Нужна хотя бы одна доля");
        }
        BigInteger[] division = amount.unscaledValue().divideAndRemainder(BigInteger.valueOf(parts));
        int extraParts = division[1].abs().intValueExact();
        BigInteger extraUnit = BigInteger.valueOf(division[1].signum());
        List<Money> result = new ArrayList<>();
        for (int i = 0; i < parts; i++) {
            BigInteger units = i < extraParts ? division[0].add(extraUnit) : division[0];
            result.add(new Money(new BigDecimal(units, amount.scale()), currency));
        }
        return List.copyOf(result);
    }

    private void requireSameCurrency(Money other) {
        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException("Нельзя смешивать валюты");
        }
    }

    @Override
    public String toString() {
        return amount.toPlainString() + " " + currency;
    }
}
