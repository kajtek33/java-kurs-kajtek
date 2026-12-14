package org.example.time;

import java.time.*;

public class DateUtilsDemo {
    public static void main(String[] args) {
        Clock clock = Clock.fixed(Instant.parse("2025-05-14T10:00:00Z"), ZoneId.of("UTC"));
        ZoneId warsaw = ZoneId.of("Europe/Warsaw");
        ZonedDateTime inWarsaw = ZonedDateTime.of(2025, 1, 10, 12, 0, 0, 0, warsaw);


        System.out.println("WIEK PRZED URODZINAMI, OCZEKIWANO 24: " + DateUtils.age(LocalDate.of(2000, 5, 15), clock));
        System.out.println("WIEK W DNIU URODZIN, OCZEKIWANO 25: " + DateUtils.age(LocalDate.of(2000, 5, 14), clock));
        System.out.println("WYPŁATA, WEEKEND, OCZEKIWANO 2024-06-28: " + DateUtils.nextPayday(LocalDate.of(2024, 6, 10)));
        System.out.println("WYPŁATA, DZIEŃ ROBOCZY, OCZEKIWANO 2025-03-31: " + DateUtils.nextPayday(LocalDate.of(2025, 3, 7)));
        System.out.println("DNI ROBOCZE, TYDZIEŃ, OCZEKIWANO 5: " + DateUtils.businessDaysBetween(LocalDate.of(2025, 3, 3), LocalDate.of(2025, 3, 7)));
        System.out.println("DNI ROBOCZE, TA SAMA DATA, OCZEKIWANO 1: " + DateUtils.businessDaysBetween(LocalDate.of(2025, 3, 5), LocalDate.of(2025, 3, 5)));
        System.out.println("STREFA CZASOWA, OCZEKIWANO 20:00 W TOKIO: " + DateUtils.convertTimezone(inWarsaw, "Asia/Tokyo"));
        System.out.println("FORMAT PL, OCZEKIWANO 10 STYCZNIA 2025: " + DateUtils.formatForLocale(LocalDateTime.of(2025, 1, 10, 12, 0), "pl"));
        System.out.println("FORMAT EN, OCZEKIWANO 10 JANUARY 2025: " + DateUtils.formatForLocale(LocalDateTime.of(2025, 1, 10, 12, 0), "en"));
        System.out.println("PIĄTKI TRZYNASTEGO 2026, OCZEKIWANO 2026-02-13, 2026-03-13, 2026-11-13: " + DateUtils.fridays13(2026));
        System.out.println("DNI ROBOCZE 2026, OCZEKIWANO JANUARY=22, FEBRUARY=20, MARCH=22: " + DateUtils.businessDaysPerMonth(2026));
        System.out.println("TRZECI CZWARTEK LISTOPADA 2024, OCZEKIWANO 2024-11-21: " + DateUtils.nthWeekdayOfMonth(YearMonth.of(2024, 11), DayOfWeek.THURSDAY, 3));
        System.out.println("HOW LONG, OCZEKIWANO 2 LATA 3 MIESIĄCE 14 DNI, 4 GODZINY 30 MINUT: " + DateUtils.howLong(LocalDateTime.of(2020, 1, 1, 8, 0), LocalDateTime.of(2022, 4, 15, 12, 30)).toUpperCase());
        System.out.println("HOW LONG, OCZEKIWANO 1 ROK 0 MIESIĘCY 1 DZIEŃ, 1 GODZINA 1 MINUTA: "
                + DateUtils.howLong(LocalDateTime.of(2020, 1, 1, 8, 0), LocalDateTime.of(2021, 1, 2, 9, 1)).toUpperCase());
        System.out.println("HOW LONG, OCZEKIWANO 0 LAT 0 MIESIĘCY 0 DNI, 14 GODZIN 0 MINUT: "
                + DateUtils.howLong(LocalDateTime.of(2020, 1, 1, 20, 0), LocalDateTime.of(2020, 1, 2, 10, 0)).toUpperCase());
        System.out.println("TRZECI CZWARTEK LISTOPADA 2024, OCZEKIWANO 2024-11-21: "
                + DateUtils.nthWeekdayOfMonth(YearMonth.of(2024, 11), DayOfWeek.THURSDAY, 3));
        System.out.println("PIATA SOBOTA LISTOPADA 2024, OCZEKIWANO 2024-11-30: "
                + DateUtils.nthWeekdayOfMonth(YearMonth.of(2024, 11), DayOfWeek.SATURDAY, 5));
        //System.out.println("N = 0, OCZEKIWANO WYJĄTEK: "
        //        + DateUtils.nthWeekdayOfMonth(YearMonth.of(2024, 11), DayOfWeek.THURSDAY, 0));
        //System.out.println("PIĄTY CZWARTEK LISTOPADA 2024, OCZEKIWANO WYJĄTEK: "
        //        + DateUtils.nthWeekdayOfMonth(YearMonth.of(2024, 11), DayOfWeek.THURSDAY, 5));
        }
}
