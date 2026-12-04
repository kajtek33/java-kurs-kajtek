package org.example.processor;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class SalesLoader {

    private int loadedCount;
    private int skippedCount;

    public int getLoadedCount() {
        return loadedCount;
    }

    public int getSkippedCount() {
        return skippedCount;
    }

    Optional<Sale> parseLine(String line, int lineNumber) {
       String[] parts = line.split(",");

       if (parts.length != 6) {
           System.err.println("LINIA: " + lineNumber + " ZŁA LICZBA PÓL");
           return Optional.empty();
       }

       LocalDate date;
       int quantity;
       int id;
       BigDecimal price;

       try {
           date = LocalDate.parse(parts[0]);
           quantity = Integer.parseInt(parts[4]);
           id = Integer.parseInt(parts[1]);
           price = new BigDecimal(parts[5]);
       } catch (DateTimeParseException e) {
           System.err.println("NUMER LINII: " + lineNumber + " - ZŁA DATA: " +  e.getMessage());
           return Optional.empty();
       } catch (NumberFormatException e) {
           System.err.println("ZŁA WARTOŚĆ LICZBOWA: " + lineNumber + " - " + e.getMessage());
           return Optional.empty();
       }
       return Optional.of(new Sale(date, id, parts[2], parts[3], quantity, price));
   }

   List<Sale> load(Path file) throws IOException {
       List<Sale> sales = new ArrayList<>();
       loadedCount = 0;
       skippedCount = 0;

       try (Stream<String> lines = Files.lines(file)) {
           List<String> dataLines = lines.skip(1).toList();
           for (int i = 0; i < dataLines.size(); i++) {
               String line = dataLines.get(i);
               int lineNumber = i + 2;
               Optional<Sale> result = parseLine(line, lineNumber);

               if (result.isPresent()) {
                   sales.add(result.get());
                   loadedCount++;
               } else {
                   skippedCount++;
               }
           }
       }
       return List.copyOf(sales);
   }
}
