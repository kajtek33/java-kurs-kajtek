package org.example.processor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class Main {
    public static void main(String[] args) throws IOException {

        List<String> csvLines = new ArrayList<>();

        csvLines.add("date,product_id,product_name,category,quantity,unit_price");
        csvLines.add("2026-11-03,12,LAPTOP,ELEKTRONIKA,2,3499.00");
        String[] categories = {"ELEKTRONIKA", "OWOCE", "UBRANIA", "WARZYWA", "AGD"};
        String[] dates = {"2026-11-03", "2025-12-14", "2024-11-10"};

        for (int i = 0; i < 30; i++) {
            String category = categories[i % categories.length];
            String date = dates[i % dates.length];
            csvLines.add(date + ",12,LAPTOP," + category + ",2,3499.00");
        }

        csvLines.add(10, "");
        csvLines.add("2026-11-03,12,LAPTOP,2,3499.00");
        csvLines.add("2025-12-14,11,GRUSZKA,OWOCE,DWA,2.99");
        csvLines.add("2026-13-32,9,SŁUCHAWKI,ELEKTRONIKA,2,999.00");

        try {
            Files.write(Path.of("sales.csv"), csvLines);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        SalesLoader loader = new SalesLoader();
        List<Sale> sales = loader.load(Path.of("sales.csv"));

        System.out.println("ROZMIAR LISTY: " + sales.size());
        System.out.println("WCZYTYWANE: " + loader.getLoadedCount());
        System.out.println("POMINIĘTE: " + loader.getSkippedCount());
        System.out.println("PIERWSZY ELEMENT: " + sales.get(0));

        SalesAnalyzer salesAnalyzer = new SalesAnalyzer();
        System.out.println(salesAnalyzer.totalRevenue(sales));


        List<Sale> top = salesAnalyzer.topByRevenue(sales, 3);
        System.out.println(top);

        System.out.println("PRZYCHÓD: " + salesAnalyzer.revenueByCategory(sales));
        System.out.println("ŚREDNIA CEN: " + salesAnalyzer.averagePriceByCategory(sales));
        System.out.println("NAJLEPSZY DZIEŃ: " + salesAnalyzer.bestSellingDay(sales));
        System.out.println(salesAnalyzer.categorySummaries(sales));

        Report report = new Report(LocalDate.now(), loader.getLoadedCount(), loader.getSkippedCount(), salesAnalyzer.totalRevenue(sales), salesAnalyzer.topByRevenue(sales, 3), salesAnalyzer.categorySummaries(sales));
        ReportExporter reportExporter = new ReportExporter();
        reportExporter.exportJson(report, Path.of("report.json"));
        System.out.println(report);

        //CategorySummary categorySummary = salesAnalyzer.categorySummaries(sales).get(0);
        //String line = categorySummary.category() + "," + categorySummary.itemCount() + "," + categorySummary.revenue() + "," + categorySummary.averagePrice();
        //System.out.println(line);

        //reportExporter.exportCsv(salesAnalyzer.categorySummaries(sales), Path.of("categories.csv"));

        Report loaded = reportExporter.loadReport(Path.of("report.json"));

        System.out.println("ZAPISANY: " + report.totalRevenue());
        System.out.println("WCZYTANY: " + loaded.totalRevenue());
        System.out.println("PORÓWNANIE: " + report.totalRevenue().compareTo(loaded.totalRevenue()));


        String text = """ 
                {
                   "status": "ok",
                   "meta": { "requestId": "abc-123", "durationMs": 42 },
                   "data": { 
                     "sales": [
                       {
                         "date": "2026-12-12",
                         "productId": 12, 
                         "productName": "MYSZKA",
                         "category": "ELEKTRONIKA",
                         "quantity": 9,
                         "unitPrice": 999.00
                       },                   
                       {
                         "date": "2026-10-03",
                         "productId": 43, 
                         "productName": "SŁUCHAWKI",
                         "category": "ELEKTRONIKA",
                         "quantity": 11,
                         "unitPrice": 499.00
                       },
                       {
                         "date": "2025-01-11",
                         "productId": 2, 
                         "productName": "KLAWIATURA",
                         "category": "ELEKTRONIKA",
                         "quantity": 2,
                         "unitPrice": 1599.00
                       }
                     ]
                   }
                 }
                """;
        Files.writeString(Path.of("api-response.json"), text);

        List<Sale> saleList = reportExporter.readFromApiResponse(Path.of("api-response.json"));
        System.out.println(saleList);
    }
}