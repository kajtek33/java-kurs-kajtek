package org.example.processor;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

public class ReportExporter {

    private final ObjectMapper mapper = new ObjectMapper();

    public ReportExporter() {
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
    }

    void exportJson(Report report, Path file) throws IOException {
        mapper.writeValue(file.toFile(), report);
    }

    void exportCsv(List<CategorySummary> summaries, Path file) throws IOException {
        String text = summaries.stream()
                .map(s -> s.category() + "," + s.itemCount() + "," + s.revenue() + "," + s.averagePrice())
                .collect(Collectors.joining("\n"));

        String header = "category,itemCount,revenue,averagePrice";
        String all = header + "\n" + text;
        Files.writeString(file, all);
    }

    Report loadReport(Path file) throws IOException {
        return mapper.readValue(file.toFile(), Report.class);
    }

    List<Sale> readFromApiResponse(Path file) throws IOException {
        JsonNode root = mapper.readTree(file.toFile());
        String status = root.path("status").asText();

        if (!status.equals("ok")) {
            throw new IllegalStateException("ZŁY STATUS: " + status);
        }

        JsonNode dataSales = root.path("data").path("sales");
        return mapper.convertValue(dataSales, new TypeReference<List<Sale>>() {});
    }
}
