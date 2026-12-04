package org.example.processor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class SalesAnalyzer {

    BigDecimal totalRevenue(List<Sale> sales) {
        return sales.stream()
                .map(Sale::revenue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    List<Sale> topByRevenue(List<Sale> sales, int limit) {
        return sales.stream()
                .sorted(Comparator.comparing(Sale::revenue).reversed())
                .limit(limit)
                .toList();
    }

    Map<String, BigDecimal> revenueByCategory(List<Sale> sales) {

        Map<String, BigDecimal> grouped = sales.stream()
                .collect(Collectors.groupingBy(Sale::category, Collectors.reducing(BigDecimal.ZERO, Sale::revenue, BigDecimal::add)));

        Map<String, BigDecimal> sortedByRevenue = grouped.entrySet().stream().
                sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));

        return sortedByRevenue;
    }

    Map<String, BigDecimal> averagePriceByCategory(List<Sale> sales) {
        Map<String, BigDecimal> group =  sales.stream()
                .collect(Collectors.groupingBy(Sale::category, Collectors.reducing(BigDecimal.ZERO, Sale::unitPrice, BigDecimal::add)));

        Map<String, Long> count = sales.stream()
                .collect(Collectors.groupingBy(Sale::category, Collectors.counting()));

        Map<String, BigDecimal> average = group.entrySet().stream()
                .collect(Collectors.toMap(
                        e -> e.getKey(),
                        e -> {
                            BigDecimal sum = e.getValue();
                            BigDecimal number = BigDecimal.valueOf(count.get(e.getKey()));
                            return sum.divide(number, 2, RoundingMode.HALF_UP);
                        }
                ));
        return average;
    }

    Optional<LocalDate> bestSellingDay(List<Sale> sales) {
        Map<LocalDate, BigDecimal> best = sales.stream()
                .collect(Collectors.groupingBy(Sale::date, Collectors.reducing(BigDecimal.ZERO, Sale::revenue, BigDecimal::add)));

        return best.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);
    }

    List<CategorySummary> categorySummaries(List<Sale> sales) {
        Map<String, BigDecimal> revenue = revenueByCategory(sales);
        Map<String, BigDecimal> average = averagePriceByCategory(sales);
        Map<String, Long> numbers = sales.stream()
                .collect(Collectors.groupingBy(Sale::category, Collectors.counting()));

        return revenue.entrySet().stream()
                .map(e -> new CategorySummary(e.getKey(), numbers.get(e.getKey()), e.getValue(), average.get(e.getKey())))
                .toList();
    }
}
