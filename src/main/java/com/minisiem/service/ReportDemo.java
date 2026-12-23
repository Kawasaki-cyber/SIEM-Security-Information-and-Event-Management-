package com.minisiem.service;

import com.minisiem.model.Alert;
import com.minisiem.model.Severity;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Generates a sample CSV and PDF from fake alerts. Delete once the real export button exists. */
public class ReportDemo {
    public static void main(String[] args) throws Exception {
        List<Alert> alerts = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now().withNano(0);
        alerts.add(new Alert("BRUTE_FORCE", Severity.HAUTE, "192.168.1.10", now,
                "20 échecs de connexion en 2 minutes", null));
        alerts.add(new Alert("SQL_INJECTION", Severity.HAUTE, "10.0.0.5", now.minusMinutes(3),
                "Motif UNION SELECT dans l'URL /products?id=1 UNION SELECT password FROM users", null));
        alerts.add(new Alert("XSS", Severity.MOYENNE, "172.16.0.9", now.minusMinutes(8),
                "Balise <script> détectée dans la requête", null));
        alerts.add(new Alert("BLACKLIST", Severity.CRITIQUE, "203.0.113.7", now.minusMinutes(12),
                "=HYPERLINK(\"http://evil.test\",\"clic\") requête d'une IP bannie", null));
        for (int i = 0; i < 40; i++) {
            alerts.add(new Alert("PORT_SCAN", Severity.MOYENNE, "198.51.100." + i, now.minusHours(i),
                    "Connexions vers 50 ports distincts en 10 secondes", null));
        }

        Path dir = Files.createTempDirectory("siem-report");
        ReportService service = new ReportService();
        service.exportCsv(alerts, dir.resolve("rapport.csv"));
        service.exportPdf(alerts, dir.resolve("rapport.pdf"), "admin");
        System.out.println("Fichiers générés dans : " + dir);
    }
}
