package com.minisiem.service;

import com.minisiem.model.Alert;
import com.minisiem.model.Severity;
import com.opencsv.CSVWriter;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

/**
 * Alert report export: CSV (OpenCSV) and PDF (Apache PDFBox).
 * Alert descriptions can contain text copied from attacker-controlled logs, so every
 * exported value is sanitized (CSV formula injection, characters PDF fonts cannot show).
 */
public class ReportService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    // ---------------------------------------------------------------- CSV

    public void exportCsv(List<Alert> alerts, Path target) throws IOException {
        try (Writer writer = Files.newBufferedWriter(target, StandardCharsets.UTF_8)) {
            writer.write('\uFEFF'); // BOM so Excel reads the accents correctly
            // ';' as separator: what French Excel expects
            try (CSVWriter csv = new CSVWriter(writer, ';', CSVWriter.DEFAULT_QUOTE_CHARACTER,
                    CSVWriter.DEFAULT_ESCAPE_CHARACTER, CSVWriter.DEFAULT_LINE_END)) {
                csv.writeNext(new String[] {"Date", "Sévérité", "Type", "IP source", "Description"});
                for (Alert a : alerts) {
                    csv.writeNext(new String[] {
                            a.detectedAt() == null ? "" : a.detectedAt().format(FMT),
                            a.severity() == null ? "" : a.severity().name(),
                            csvSafe(a.ruleType()),
                            csvSafe(a.sourceIp()),
                            csvSafe(a.description())});
                }
            }
        }
    }

    /** A cell starting with = + - @ would be run as a formula by Excel: neutralize it. */
    static String csvSafe(String s) {
        if (s == null) return "";
        String clean = s.replace('\r', ' ').replace('\n', ' ');
        if (!clean.isEmpty() && "=+-@\t".indexOf(clean.charAt(0)) >= 0) {
            return "'" + clean;
        }
        return clean;
    }

    // ---------------------------------------------------------------- PDF

    public void exportPdf(List<Alert> alerts, Path target, String generatedBy) throws IOException {
        try (PDDocument doc = new PDDocument()) {
            Pager pager = new Pager(doc);
            pager.text(pager.bold, 16, 40, "Rapport d'alertes - Mini-SIEM");
            pager.down(22);
            pager.text(pager.font, 10, 40, "Généré le " + LocalDateTime.now().format(FMT)
                    + " par " + (generatedBy == null ? "?" : generatedBy));
            pager.down(16);
            pager.text(pager.font, 10, 40, summary(alerts));
            pager.down(24);

            pager.header();
            if (alerts.isEmpty()) {
                pager.text(pager.font, 10, 40, "Aucune alerte.");
            }
            for (Alert a : alerts) {
                pager.row(a);
            }
            pager.close();
            doc.save(target.toFile());
        }
    }

    private static String summary(List<Alert> alerts) {
        long critique = alerts.stream().filter(a -> a.severity() == Severity.CRITIQUE).count();
        long haute = alerts.stream().filter(a -> a.severity() == Severity.HAUTE).count();
        long moyenne = alerts.stream().filter(a -> a.severity() == Severity.MOYENNE).count();
        return "Nombre d'alertes : " + alerts.size() + "  (critique : " + critique
                + ", haute : " + haute + ", moyenne : " + moyenne + ")";
    }

    /** Standard PDF fonts only show Latin-1 characters; anything else becomes '?'. */
    static String pdfSafe(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length());
        for (char c : s.toCharArray()) {
            boolean ok = (c >= 32 && c <= 126) || (c >= 160 && c <= 255);
            sb.append(ok ? c : '?');
        }
        return sb.toString();
    }

    /** Small helper that writes lines and starts a new page when the current one is full. */
    private static final class Pager {
        private static final float MARGIN = 40;
        private static final PDRectangle PAGE =
                new PDRectangle(PDRectangle.A4.getHeight(), PDRectangle.A4.getWidth()); // landscape
        // column x positions: date, severity, type, ip, description
        private static final float[] X = {40, 155, 220, 325, 420};

        final PDType1Font font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
        final PDType1Font bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

        private final PDDocument doc;
        private PDPageContentStream stream;
        private float y;
        private boolean headerDrawn;

        Pager(PDDocument doc) throws IOException {
            this.doc = doc;
            newPage();
        }

        private void newPage() throws IOException {
            if (stream != null) stream.close();
            PDPage page = new PDPage(PAGE);
            doc.addPage(page);
            stream = new PDPageContentStream(doc, page);
            y = PAGE.getHeight() - MARGIN;
            if (headerDrawn) header();
        }

        void down(float h) throws IOException {
            y -= h;
            if (y < MARGIN) newPage();
        }

        void text(PDType1Font f, float size, float x, String t) throws IOException {
            stream.beginText();
            stream.setFont(f, size);
            stream.newLineAtOffset(x, y);
            stream.showText(pdfSafe(t));
            stream.endText();
        }

        void header() throws IOException {
            headerDrawn = true;
            String[] titles = {"Date", "Sévérité", "Type", "IP source", "Description"};
            for (int i = 0; i < titles.length; i++) text(bold, 10, X[i], titles[i]);
            line(y - 4);
            y -= 18;
        }

        void row(Alert a) throws IOException {
            if (y < MARGIN + 14) newPage();
            float descWidth = PAGE.getWidth() - MARGIN - X[4];
            text(font, 9, X[0], a.detectedAt() == null ? "" : a.detectedAt().format(FMT));
            text(font, 9, X[1], a.severity() == null ? "" : a.severity().name());
            text(font, 9, X[2], fit(a.ruleType(), X[3] - X[2] - 6));
            text(font, 9, X[3], fit(a.sourceIp(), X[4] - X[3] - 6));
            text(font, 9, X[4], fit(a.description(), descWidth));
            line(y - 4);
            y -= 16;
        }

        /** Cuts the text with "..." so it fits in the column. */
        private String fit(String raw, float maxWidth) throws IOException {
            String t = pdfSafe(raw);
            if (width(t) <= maxWidth) return t;
            while (t.length() > 1 && width(t + "...") > maxWidth) {
                t = t.substring(0, t.length() - 1);
            }
            return t + "...";
        }

        private float width(String t) throws IOException {
            return font.getStringWidth(t) / 1000f * 9;
        }

        private void line(float atY) throws IOException {
            stream.setLineWidth(0.4f);
            stream.moveTo(MARGIN, atY);
            stream.lineTo(PAGE.getWidth() - MARGIN, atY);
            stream.stroke();
        }

        void close() throws IOException {
            stream.close();
        }
    }
}
