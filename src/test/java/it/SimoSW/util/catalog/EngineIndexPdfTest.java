package it.SimoSW.util.catalog;

import it.SimoSW.model.EngineIndexEntry;
import it.SimoSW.model.EngineIndexEntry.Values;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class EngineIndexPdfTest {

    @Test
    void longValuesRemainOnOneLineInBothPrintModes() throws Exception {
        String model = "Modello lungo ".repeat(8).strip();
        String code = "CODICE1234567890".repeat(50);
        var entry = new EngineIndexEntry(1,
                new Values(new BigDecimal("75.5"), model, 1500, 8, code));

        for (boolean singlePage : List.of(true, false)) {
            try (var pdf = Loader.loadPDF(EngineIndexPdf.generate(List.of(entry), singlePage))) {
                List<TextPosition> positions = new ArrayList<>();
                PDFTextStripper reader = new PDFTextStripper() {
                    @Override
                    protected void processTextPosition(TextPosition text) {
                        positions.add(text);
                        super.processTextPosition(text);
                    }
                };
                String text = reader.getText(pdf);
                assertTrue(text.contains(model));
                assertTrue(text.contains(code));
                float lastX = 0;
                float baseline = -1;
                for (TextPosition position : positions) {
                    if (position.getUnicode().equals("C") && position.getXDirAdj() > 350) {
                        baseline = position.getYDirAdj();
                    }
                    if (position.getXDirAdj() > 350 && baseline >= 0
                            && Math.abs(position.getYDirAdj() - baseline) < 1) {
                        lastX = Math.max(lastX, position.getXDirAdj() + position.getWidthDirAdj());
                    }
                }
                assertTrue(baseline >= 0);
                assertTrue(lastX < PDRectangle.A4.getWidth() - 14);
            }
        }
    }

    @Test
    void singlePageUsesA4AlternatingBandsAndPreservesCodesAndAccents() throws Exception {
        var rows = List.of(
                new EngineIndexEntry(1, new Values(new BigDecimal("75.5"), "Modèle × 2", 1500, 8, "00015\nB02")),
                new EngineIndexEntry(2, new Values(new BigDecimal("82"), null, null, null, null)));
        try (var pdf = Loader.loadPDF(EngineIndexPdf.generate(rows, true))) {
            assertEquals(1, pdf.getNumberOfPages());
            assertEquals(PDRectangle.A4.getWidth(), pdf.getPage(0).getMediaBox().getWidth(), 0.1);
            assertEquals(PDRectangle.A4.getHeight(), pdf.getPage(0).getMediaBox().getHeight(), 0.1);
            String text = new PDFTextStripper().getText(pdf);
            assertTrue(text.contains("75,50"));
            assertTrue(text.contains("Modèle × 2"));
            assertTrue(text.contains("00015 / B02"));
            assertTrue(text.contains("Cilindrata"));
            assertTrue(text.contains("Numero"));
            assertTrue(text.contains("valvole"));
            assertTrue(text.contains("cm³"));
            var image = new PDFRenderer(pdf).renderImage(0);
            assertEquals(Color.WHITE.getRGB(), image.getRGB(4, 20));
            assertEquals(0xFF20354B, image.getRGB(18, 18));
            assertEquals(0xFFEDF2F7, image.getRGB(18, 800));
        }
    }

    @Test
    void multiplePagesRepeatHeadersAndSinglePageRejectsUnreadableDensity() throws Exception {
        var rows = IntStream.rangeClosed(1, 120)
                .mapToObj(i -> new EngineIndexEntry(i, new Values(new BigDecimal("81.5"), "Diesel", 2000, 16,
                        "CODICE-%03d".formatted(i))))
                .toList();
        assertThrows(EngineIndexPdf.SinglePageOverflowException.class, () -> EngineIndexPdf.generate(rows, true));
        try (var pdf = Loader.loadPDF(EngineIndexPdf.generate(rows, false))) {
            assertTrue(pdf.getNumberOfPages() > 1);
            for (int page = 1; page <= pdf.getNumberOfPages(); page++) {
                PDFTextStripper reader = new PDFTextStripper();
                reader.setStartPage(page);
                reader.setEndPage(page);
                assertTrue(reader.getText(pdf).contains("Codice motore"));
            }
            String text = new PDFTextStripper().getText(pdf);
            for (int i = 1; i <= rows.size(); i++) {
                assertTrue(text.contains("CODICE-%03d".formatted(i)));
            }
        }
    }
}
