package com.minisiem.service;

import static org.junit.jupiter.api.Assertions.*;

import com.minisiem.model.Alert;
import com.minisiem.model.Severity;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReportServiceTest {

    private final ReportService service = new ReportService();

    private Alert alert(String description) {
        return new Alert("XSS", Severity.MOYENNE, "10.0.0.1", LocalDateTime.now(), description, null);
    }

    @Test
    void csvContainsHeaderAndRows(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("r.csv");
        service.exportCsv(List.of(alert("test normal")), file);
        String content = Files.readString(file, StandardCharsets.UTF_8);
        assertTrue(content.contains("Date"));
        assertTrue(content.contains("test normal"));
        assertTrue(content.contains("10.0.0.1"));
    }

    @Test
    void csvNeutralizesFormulas(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("r.csv");
        service.exportCsv(List.of(alert("=HYPERLINK(\"http://evil.test\")")), file);
        String content = Files.readString(file, StandardCharsets.UTF_8);
        assertTrue(content.contains("'=HYPERLINK"));
    }

    @Test
    void csvSafeLeavesNormalTextAlone() {
        assertEquals("normal", ReportService.csvSafe("normal"));
        assertEquals("", ReportService.csvSafe(null));
        assertEquals("'+cmd", ReportService.csvSafe("+cmd"));
        assertEquals("'@x", ReportService.csvSafe("@x"));
    }

    @Test
    void pdfIsCreatedEvenWithStrangeCharacters(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("r.pdf");
        service.exportPdf(List.of(alert("€ 日本語 \u0000 tab\t newline\n é à")), file, "admin");
        byte[] bytes = Files.readAllBytes(file);
        assertTrue(bytes.length > 100);
        assertEquals("%PDF", new String(bytes, 0, 4, StandardCharsets.US_ASCII));
    }

    @Test
    void pdfWithNoAlertsAndWithManyAlerts(@TempDir Path dir) throws Exception {
        service.exportPdf(List.of(), dir.resolve("empty.pdf"), "admin");
        assertTrue(Files.size(dir.resolve("empty.pdf")) > 100);

        List<Alert> many = java.util.stream.IntStream.range(0, 200).mapToObj(i -> alert("alerte " + i)).toList();
        service.exportPdf(many, dir.resolve("many.pdf"), "admin"); // several pages
        assertTrue(Files.size(dir.resolve("many.pdf")) > 1000);
    }
}
