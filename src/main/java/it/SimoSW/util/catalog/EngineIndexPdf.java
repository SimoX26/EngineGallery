package it.SimoSW.util.catalog;

import it.SimoSW.model.EngineIndexEntry;
import it.SimoSW.model.EngineIndexEntry.Values;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class EngineIndexPdf {
    private static final PDRectangle A4 = PDRectangle.A4;
    private static final float MARGIN = 5 * 72 / 25.4f;
    private static final float WIDTH = A4.getWidth() - 2 * MARGIN;
    private static final float HEIGHT = A4.getHeight() - 2 * MARGIN;
    private static final float MIN_FONT = 7;
    private static final float MAX_FONT = 15;
    private static final float MULTIPAGE_FONT = 10;
    private static final float INSET = 4;
    private static final float[] WIDTHS = {0.17f, 0.25f, 0.16f, 0.14f, 0.28f};
    private static final List<String> HEADINGS = List.of(
            "Diametro cilindro\n(mm)", "Modello motore", "Cilindrata\n(cm³)", "Numero\nvalvole", "Codice motore");
    private static final Color HEADER = new Color(0x20354B);
    private static final Color ALTERNATE = new Color(0xEDF2F7);

    private final PDFontMetrics regular;
    private final PDFontMetrics bold;

    private EngineIndexPdf(PDDocument document) throws IOException {
        regular = new PDFontMetrics(loadFont(document, "/fonts/DejaVuSans.ttf"));
        bold = new PDFontMetrics(loadFont(document, "/fonts/DejaVuSans-Bold.ttf"));
    }

    public static byte[] generate(List<EngineIndexEntry> entries, boolean singlePage) throws IOException {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            EngineIndexPdf table = new EngineIndexPdf(document);
            if (singlePage) {
                table.drawSinglePage(document, entries);
            } else {
                table.drawMultiplePages(document, entries);
            }
            document.save(bytes);
            return bytes.toByteArray();
        }
    }

    private void drawSinglePage(PDDocument document, List<EngineIndexEntry> entries) throws IOException {
        if ((entries.size() + 2L) * lineHeight(MIN_FONT) > HEIGHT) {
            throw new SinglePageOverflowException();
        }
        Layout best = layout(entries, MIN_FONT);
        if (best.height() > HEIGHT) {
            throw new SinglePageOverflowException();
        }
        float upper = headingFontLimit();
        for (int i = 0; i < 9; i++) {
            Layout candidate = layout(entries, (best.fontSize() + upper) / 2);
            if (candidate.height() <= HEIGHT) {
                best = candidate;
            } else {
                upper = candidate.fontSize();
            }
        }

        float extra = entries.isEmpty() ? 0 : (HEIGHT - best.height()) / entries.size();
        PDPage page = addPage(document);
        try (PDPageContentStream content = new PDPageContentStream(document, page)) {
            float y = drawRow(content, best.header(), A4.getHeight() - MARGIN,
                    best.header().height(), best.fontSize(), HEADER, true);
            for (int i = 0; i < best.rows().size(); i++) {
                Row row = best.rows().get(i);
                y = drawRow(content, row, y, row.height() + extra, best.fontSize(), band(i), false);
            }
        }
    }

    private void drawMultiplePages(PDDocument document, List<EngineIndexEntry> entries) throws IOException {
        Layout layout = layout(entries, MULTIPAGE_FONT);
        List<PrintedRow> pageRows = new ArrayList<>();
        float bodyHeight = HEIGHT - layout.header().height();
        float remaining = bodyHeight;

        for (int i = 0; i < layout.rows().size(); i++) {
            Row row = layout.rows().get(i);
            if (row.height() > remaining && !pageRows.isEmpty()) {
                drawPage(document, layout.header(), pageRows);
                pageRows.clear();
                remaining = bodyHeight;
            }
            while (row.height() > bodyHeight) {
                int lines = (int) ((bodyHeight - padding(MULTIPAGE_FONT)) / lineHeight(MULTIPAGE_FONT));
                pageRows.add(new PrintedRow(row.slice(0, lines, MULTIPAGE_FONT), i));
                drawPage(document, layout.header(), pageRows);
                pageRows.clear();
                row = row.slice(lines, row.lineCount(), MULTIPAGE_FONT);
            }
            pageRows.add(new PrintedRow(row, i));
            remaining -= row.height();
        }
        if (!pageRows.isEmpty() || entries.isEmpty()) {
            drawPage(document, layout.header(), pageRows);
        }
    }

    private void drawPage(PDDocument document, Row header, List<PrintedRow> rows) throws IOException {
        PDPage page = addPage(document);
        try (PDPageContentStream content = new PDPageContentStream(document, page)) {
            float y = drawRow(content, header, A4.getHeight() - MARGIN, header.height(), MULTIPAGE_FONT, HEADER, true);
            for (PrintedRow printed : rows) {
                Row row = printed.row();
                y = drawRow(content, row, y, row.height(), MULTIPAGE_FONT, band(printed.index()), false);
            }
        }
    }

    private Layout layout(List<EngineIndexEntry> entries, float fontSize) throws IOException {
        Row header = wrapRow(HEADINGS, fontSize, true);
        List<Row> rows = new ArrayList<>(entries.size());
        float height = header.height();
        for (EngineIndexEntry entry : entries) {
            Values values = entry.values();
            String code = Objects.toString(values.engineCode(), "").replaceAll("(?U)\\s*\\R\\s*", " / ");
            Row row = wrapRow(List.of(values.cylinderDiameterMm().toPlainString().replace('.', ','),
                    Objects.toString(values.engineModel(), "").replaceAll("(?U)\\s+", " "),
                    Objects.toString(values.displacementCc(), ""), Objects.toString(values.valveCount(), ""), code),
                    fontSize, false);
            rows.add(row);
            height += row.height();
        }
        return new Layout(header, rows, fontSize, height);
    }

    private Row wrapRow(List<String> values, float fontSize, boolean heading) throws IOException {
        List<List<Line>> cells = new ArrayList<>(values.size());
        for (int i = 0; i < values.size(); i++) {
            PDFontMetrics font = font(heading, i);
            float maxWidth = WIDTH * WIDTHS[i] - 2 * INSET;
            cells.add(wrap(values.get(i), font, fontSize, maxWidth));
        }
        return Row.create(cells, fontSize);
    }

    private float headingFontLimit() throws IOException {
        float limit = MAX_FONT;
        for (int i = 0; i < HEADINGS.size(); i++) {
            float width = WIDTH * WIDTHS[i] - 2 * INSET;
            for (String word : HEADINGS.get(i).split("\\s+")) {
                limit = Math.min(limit, width / bold.measure(word).width());
            }
        }
        return limit;
    }

    private static List<Line> wrap(String text, PDFontMetrics font, float fontSize, float maxWidth) throws IOException {
        List<Line> lines = new ArrayList<>();
        for (String paragraph : text.split("\\R", -1)) {
            StringBuilder line = new StringBuilder();
            float accumulated = 0;
            for (String word : paragraph.strip().split("(?U)\\s+")) {
                Line next = font.measure(word);
                float space = line.isEmpty() ? 0 : font.measure(" ").width();
                if (line.length() > 0 && (accumulated + space + next.width()) * fontSize > maxWidth) {
                    lines.add(new Line(line.toString(), accumulated));
                    line.setLength(0);
                    accumulated = 0;
                    space = 0;
                }
                if (next.width() * fontSize <= maxWidth) {
                    if (space > 0) {
                        line.append(' ');
                    }
                    line.append(next.text());
                    accumulated += space + next.width();
                } else {
                    for (int point : next.text().codePoints().toArray()) {
                        Line glyph = font.glyph(point);
                        if ((accumulated + glyph.width()) * fontSize > maxWidth && !line.isEmpty()) {
                            lines.add(new Line(line.toString(), accumulated));
                            line.setLength(0);
                            accumulated = 0;
                        }
                        line.append(glyph.text());
                        accumulated += glyph.width();
                    }
                }
            }
            lines.add(new Line(line.toString(), accumulated));
        }
        return lines;
    }

    private float drawRow(PDPageContentStream content, Row row, float top, float height, float fontSize,
                          Color background, boolean heading) throws IOException {
        content.setNonStrokingColor(background);
        content.addRect(MARGIN, top - height, WIDTH, height);
        content.fill();
        content.setNonStrokingColor(heading ? Color.WHITE : HEADER);
        float x = MARGIN;
        for (int column = 0; column < WIDTHS.length; column++) {
            float width = WIDTH * WIDTHS[column];
            List<Line> lines = row.cells().get(column);
            float step = lineHeight(fontSize);
            float baseline = top - (height - lines.size() * step) / 2 - fontSize;
            for (Line line : lines) {
                if (!line.text().isEmpty()) {
                    float offset = column == 1 ? INSET : (width - line.width() * fontSize) / 2;
                    content.beginText();
                    content.setFont(font(heading, column).font, fontSize);
                    content.newLineAtOffset(x + offset, baseline);
                    content.showText(line.text());
                    content.endText();
                }
                baseline -= step;
            }
            x += width;
        }
        return top - height;
    }

    private PDFontMetrics font(boolean heading, int column) {
        return heading || column == 0 ? bold : regular;
    }

    private static PDType0Font loadFont(PDDocument document, String resource) throws IOException {
        try (InputStream input = EngineIndexPdf.class.getResourceAsStream(resource)) {
            if (input == null) {
                throw new IOException("Carattere per il PDF non disponibile: " + resource);
            }
            return PDType0Font.load(document, input);
        }
    }

    private static PDPage addPage(PDDocument document) {
        PDPage page = new PDPage(A4);
        document.addPage(page);
        return page;
    }

    private static Color band(int index) {
        return index % 2 == 0 ? Color.WHITE : ALTERNATE;
    }

    private static float lineHeight(float fontSize) {
        return fontSize * 1.21f;
    }

    private static float padding(float fontSize) {
        return fontSize * 0.42f;
    }

    private static final class PDFontMetrics {
        private final PDType0Font font;
        private final Map<Integer, Line> glyphs = new HashMap<>();

        private PDFontMetrics(PDType0Font font) {
            this.font = font;
        }

        private Line measure(String value) throws IOException {
            StringBuilder text = new StringBuilder();
            float width = 0;
            for (int point : value.codePoints().toArray()) {
                Line glyph = glyph(point);
                text.append(glyph.text());
                width += glyph.width();
            }
            return new Line(text.toString(), width);
        }

        private Line glyph(int point) throws IOException {
            Line cached = glyphs.get(point);
            if (cached == null) {
                String text = Character.toString(point);
                try {
                    cached = new Line(text, font.getStringWidth(text) / 1000);
                } catch (IllegalArgumentException ex) {
                    cached = new Line("□", font.getStringWidth("□") / 1000);
                }
                glyphs.put(point, cached);
            }
            return cached;
        }
    }

    private record Line(String text, float width) { }

    private record Row(List<List<Line>> cells, int lineCount, float height) {
        private static Row create(List<List<Line>> cells, float fontSize) {
            int lines = cells.stream().mapToInt(List::size).max().orElse(1);
            return new Row(cells, lines, lines * lineHeight(fontSize) + padding(fontSize));
        }

        private Row slice(int start, int end, float fontSize) {
            return create(cells.stream().map(lines ->
                    lines.subList(Math.min(start, lines.size()), Math.min(end, lines.size()))).toList(), fontSize);
        }
    }

    private record Layout(Row header, List<Row> rows, float fontSize, float height) { }

    private record PrintedRow(Row row, int index) { }

    public static final class SinglePageOverflowException extends IllegalArgumentException {
        public SinglePageOverflowException() {
            super("L’intervallo è troppo esteso per una pagina leggibile. Riduci l’intervallo o scegli più pagine.");
        }
    }
}
