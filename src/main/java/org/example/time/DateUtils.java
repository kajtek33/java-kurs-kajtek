package org.example.time;

import org.example.product.InvalidPriceException;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;


public class DateUtils {
    private static boolean isBusinessDay(LocalDate day) {
        DayOfWeek dayOfWeek = day.getDayOfWeek();
        if (dayOfWeek.equals(DayOfWeek.SUNDAY) || dayOfWeek.equals(DayOfWeek.SATURDAY)) {
            return false;
        }
        return true;
    }

    public static int age(LocalDate birthDate, Clock clock) {
        LocalDate today = LocalDate.now(clock);
        Period period = (Period.between(birthDate, today));
        int years = period.getYears();
        return years;
    }

    public static LocalDate nextPayday(LocalDate from) {
        int days = from.lengthOfMonth();
        LocalDate last = from.withDayOfMonth(days);
        while (!isBusinessDay(last)) {
            last = last.minusDays(1);
        }
        return last;
    }

    public static long businessDaysBetween(LocalDate from, LocalDate to) {
        long days = from.datesUntil(to.plusDays(1))
                .filter(DateUtils::isBusinessDay)
                .count();
        return days;
    }

    public static ZonedDateTime convertTimezone(ZonedDateTime dt, String targetZone) {
        ZoneId id = ZoneId.of(targetZone);
        return dt.withZoneSameInstant(id);
    }

    public static String formatForLocale(LocalDateTime dt, String languageTag) {
        Locale locale = Locale.forLanguageTag(languageTag);
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", locale);
        String text = dt.format(dateTimeFormatter);
        return text;
    }

    public static List<LocalDate> fridays13(int year) {
        LocalDate start = LocalDate.of(year, 1, 1);
        return start.datesUntil(start.plusYears(1))
                .filter(n -> n.getDayOfMonth() == 13 && n.getDayOfWeek().equals(DayOfWeek.FRIDAY))
                .toList();
    }

    public static Map<Month, Long> businessDaysPerMonth(int year) {
        LocalDate start = LocalDate.of(year, 1, 1);
        return start.datesUntil(start.plusYears(1))
                .filter(DateUtils::isBusinessDay)
                .collect(Collectors.groupingBy(
                        LocalDate::getMonth,
                        () -> new EnumMap<>(Month.class),
                        Collectors.counting()
                ));
    }

    public static LocalDate nthWeekdayOfMonth(YearMonth month, DayOfWeek day, int n) {
        if (n <= 0 ) {
            throw new IllegalArgumentException("LICZBA MUSI BYĆ WIĘKSZA OD 0: " + n);
        }

        LocalDate first = month.atDay(1).with(TemporalAdjusters.firstInMonth(day));
        LocalDate result = first.plusWeeks(n - 1);

        if (!(YearMonth.from(result).equals(month))) {
            throw new IllegalArgumentException("W TYM MIESIĄCU, NIE MA TAKIEGO DNIA TYGODNIA: " + n + " " +  day);
        }
        return result;
    }

    public static String howLong(LocalDateTime from, LocalDateTime to) {
        LocalDate endDate = to.toLocalDate();
        if (to.toLocalTime().isBefore(from.toLocalTime())) {
            endDate = endDate.minusDays(1);
        }
        Period period = Period.between(from.toLocalDate(), endDate);
        Duration duration = Duration.between(from, to);
        String text = period.getYears() + " " + plural(period.getYears(), "rok", "lata", "lat") + " "
                + period.getMonths() + " " + plural(period.getMonths(), "miesiąc",	"miesiące",	"miesięcy") + " "
                + period.getDays() + " " + plural(period.getDays(), "dzień",	"dni",	"dni") + ", " + duration.toHoursPart()
                + " " + plural(duration.toHoursPart(), "godzina",	"godziny",	"godzin") + " " + duration.toMinutesPart()
                + " " + plural(duration.toMinutesPart(), "minuta",	"minuty",	"minut");
        return text;
    }

    private static String plural(int n, String one, String few, String many) {
        if (n == 1) {
            return one;
        }

        int lastDigit = n % 10;
        int lastTwo = n % 100;

        if (lastDigit >= 2 && lastDigit <= 4 && !(lastTwo >= 12 && lastTwo <= 14)) {
            return few;
        } else {
            return many;
        }
    }
}
