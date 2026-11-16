package lab6.task15;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        ZoneId berlin = ZoneId.of("Europe/Berlin");
        ZoneId novosibirsk = ZoneId.of("Asia/Novosibirsk");
        Schedule schedule = new Schedule(LocalDate.of(2024, 2, 22), LocalTime.of(10, 0), berlin,
            Period.ofWeeks(1), Duration.ofMinutes(90), 7);
        List<ZonedDateTime> starts = schedule.starts();
        System.out.println("Високосный день: " + starts.get(1).toLocalDate());
        check(starts.get(1).toLocalDate().equals(LocalDate.of(2024, 2, 29)), "29 февраля пропущено");
        for (ZonedDateTime start : starts) {
            ZonedDateTime local = start.withZoneSameInstant(novosibirsk);
            System.out.println(start + " → " + local + " — " + local.plus(schedule.length()).toLocalTime());
        }
        long hours = Duration.between(starts.get(5), starts.get(6)).toHours();
        System.out.println("Неделя через весенний перевод часов: " + hours + " ч.");
        check(hours == 167 && starts.get(6).toLocalTime().equals(LocalTime.of(10, 0)), "Нарушено время организатора");

        LocalDateTime gap = LocalDateTime.of(2024, 3, 31, 2, 30);
        expectInvalid(() -> Schedule.resolve(gap, berlin));
        LocalDateTime overlap = LocalDateTime.of(2024, 10, 27, 2, 30);
        check(Schedule.resolve(overlap, berlin).getOffset().equals(ZoneOffset.ofHours(2)), "Неверный offset при повторе часа");
        System.out.println("Повторённое время: " + Schedule.resolve(overlap, berlin));
        ZonedDateTime crossing = Schedule.resolve(gap.minusHours(1), berlin).plus(schedule.length());
        check(crossing.toLocalTime().equals(LocalTime.of(4, 0)), "Длительность на переходе DST изменилась");

        Currency usd = Currency.getInstance("USD");
        Currency jpy = Currency.getInstance("JPY");
        Instant deadline = Instant.parse("2024-02-20T09:00:00Z");
        Instant firstStart = starts.getFirst().toInstant();
        RoundingMode rounding = RoundingMode.HALF_UP;
        Webinar webinar = new Webinar(schedule, new Price(new BigDecimal("100"), usd), deadline, new BigDecimal("0.10"));
        Booking early = webinar.book(deadline.minusNanos(1), usd, rounding);
        check(early.paid().amount().equals(new BigDecimal("90.00")), "Скидка до срока не применена");
        check(webinar.book(deadline, usd, rounding).paid().amount().equals(new BigDecimal("100.00")), "В момент срока скидка уже закончилась");
        check(webinar.book(deadline.plusNanos(1), usd, rounding).paid().amount().equals(new BigDecimal("100.00")), "Скидка после срока");
        System.out.println("До границы: " + early.paid() + ", на границе: " + webinar.book(deadline, usd, rounding).paid());

        check(early.refund(firstStart.minusNanos(1), rounding).equals(early.paid()), "До первого занятия нужен полный возврат");
        Price refund = early.refund(firstStart, rounding);
        check(refund.equals(new Price(new BigDecimal("77.14"), usd)), "Неверный возврат USD за 6 из 7 занятий");
        check(early.refund(starts.getLast().toInstant(), rounding).amount().signum() == 0, "Занятий не осталось");
        Webinar webinarJpy = new Webinar(schedule, new Price(new BigDecimal("100"), jpy), deadline, new BigDecimal("0.10"));
        Price refundJpy = webinarJpy.book(deadline, jpy, rounding).refund(firstStart, rounding);
        check(refundJpy.equals(new Price(new BigDecimal("86"), jpy)), "JPY округляется до целой единицы");
        expectInvalid(() -> webinar.book(deadline, jpy, rounding));
        System.out.println("Возврат за 6 из 7 занятий: " + refund + " и " + refundJpy + " для разных покупок.");

        System.out.println("LocalDate хранит учебную дату с 29 февраля. Period задаёт календарный шаг занятий.");
        System.out.println("ZonedDateTime задаёт время в зоне организатора и позволяет показать тот же момент в зоне слушателя.");
        System.out.println("Duration задаёт прошедшие минуты. Instant сравнивает сроки и начала занятий независимо от зоны.");
        System.out.println("BigDecimal точно хранит десятичную цену. Возврат считаем от реально уплаченной суммы и округляем один раз до разрядов валюты.");
        System.out.println("Начавшееся занятие не возвращается. Пропущенное при DST время отклоняется, в повторённом часе выбирается первый offset.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void expectInvalid(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return;
        }
        throw new AssertionError("Ожидался отказ");
    }
}

record Schedule(LocalDate firstDate, LocalTime time, ZoneId organizerZone, Period interval, Duration length, int lessons) {
    Schedule {
        if (lessons < 1 || interval.isZero() || interval.isNegative() || length.isZero() || length.isNegative()) {
            throw new IllegalArgumentException("Нужно положительное расписание");
        }
    }

    List<ZonedDateTime> starts() {
        List<ZonedDateTime> result = new ArrayList<>();
        LocalDate date = firstDate;
        for (int i = 0; i < lessons; i++) {
            result.add(resolve(date.atTime(time), organizerZone));
            date = date.plus(interval);
        }
        return List.copyOf(result);
    }

    static ZonedDateTime resolve(LocalDateTime time, ZoneId zone) {
        List<ZoneOffset> offsets = zone.getRules().getValidOffsets(time);
        if (offsets.isEmpty()) {
            throw new IllegalArgumentException("Несуществующее время занятия: " + time + " " + zone);
        }
        return ZonedDateTime.ofStrict(time, offsets.getFirst(), zone);
    }
}

record Price(BigDecimal amount, Currency currency) {
    Price {
        int scale = currency.getDefaultFractionDigits();
        if (scale < 0 || amount.signum() < 0) {
            throw new IllegalArgumentException("Некорректная цена");
        }
        amount = amount.setScale(scale, RoundingMode.UNNECESSARY);
    }

    @Override
    public String toString() {
        return amount.toPlainString() + " " + currency;
    }
}

record Webinar(Schedule schedule, Price price, Instant earlyBirdUntil, BigDecimal discount) {
    Webinar {
        if (discount.signum() < 0 || discount.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("Скидка должна быть от 0 до 1");
        }
    }

    Booking book(Instant now, Currency currency, RoundingMode rounding) {
        if (!price.currency().equals(currency)) {
            throw new IllegalArgumentException("Оплата возможна только в валюте курса");
        }
        Price paid = price;
        if (now.isBefore(earlyBirdUntil)) {
            BigDecimal discounted = price.amount().multiply(BigDecimal.ONE.subtract(discount));
            paid = new Price(discounted.setScale(currency.getDefaultFractionDigits(), rounding), currency);
        }
        List<Instant> starts = schedule.starts().stream().map(ZonedDateTime::toInstant).toList();
        return new Booking(starts, paid);
    }
}

record Booking(List<Instant> starts, Price paid) {
    Booking {
        starts = List.copyOf(starts);
        if (starts.isEmpty()) {
            throw new IllegalArgumentException("Нет занятий");
        }
    }

    Price refund(Instant now, RoundingMode rounding) {
        long remaining = starts.stream().filter(start -> start.isAfter(now)).count();
        BigDecimal amount = paid.amount().multiply(BigDecimal.valueOf(remaining))
            .divide(BigDecimal.valueOf(starts.size()), paid.amount().scale(), rounding);
        return new Price(amount, paid.currency());
    }
}
