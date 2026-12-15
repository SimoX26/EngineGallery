package it.SimoSW.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;

public record EngineIndexEntry(long id, Values values) {

    public record Values(BigDecimal cylinderDiameterMm, String engineModel, Integer displacementCc,
                         Integer valveCount, String engineCode) {

        public static final int MODEL_LIMIT = 120;
        public static final int CODE_LIMIT = 1000;

        public Values {
            if (cylinderDiameterMm == null) {
                throw new IllegalArgumentException("Il diametro cilindro è obbligatorio.");
            }
            cylinderDiameterMm = validateDiameter(cylinderDiameterMm);
            engineModel = optionalText(engineModel, MODEL_LIMIT, "Il modello motore");
            displacementCc = positiveInteger(displacementCc, "La cilindrata");
            valveCount = positiveInteger(valveCount, "Il numero di valvole");
            engineCode = optionalText(engineCode, CODE_LIMIT, "Il codice motore");
        }

        public String duplicateKey() {
            return String.join("\u0000", cylinderDiameterMm.toPlainString(), normalizedKey(engineModel),
                    Objects.toString(displacementCc, ""), Objects.toString(valveCount, ""), normalizedKey(engineCode));
        }

        private static String normalizedKey(String value) {
            return value == null ? "" : value.replaceAll("(?U)\\s+", " ").strip().toLowerCase(Locale.ROOT);
        }

        private static Integer positiveInteger(Integer value, String label) {
            if (value != null && value <= 0) {
                throw new IllegalArgumentException(label + " deve essere un intero positivo.");
            }
            return value;
        }

        private static String optionalText(String value, int limit, String label) {
            if (value == null || value.isBlank()) {
                return null;
            }
            String text = Normalizer.normalize(value.replace("\r\n", "\n").replace('\r', '\n'), Normalizer.Form.NFC)
                    .strip();
            if (text.codePointCount(0, text.length()) > limit) {
                throw new IllegalArgumentException(label + " può contenere al massimo " + limit + " caratteri.");
            }
            if (text.codePoints().anyMatch(c -> Character.isISOControl(c) && c != '\n' && c != '\t')) {
                throw new IllegalArgumentException(label + " contiene caratteri non validi.");
            }
            return text;
        }
    }

    public static BigDecimal parseDiameter(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String decimal = Normalizer.normalize(text, Normalizer.Form.NFKC).strip();
        if (decimal.length() <= 30) {
            if (decimal.matches("[0-9]{1,3}(\\.[0-9]{3})+,[0-9]+")) {
                decimal = decimal.replace(".", "");
            } else if (decimal.matches("[0-9]{1,3}(,[0-9]{3})+\\.[0-9]+")) {
                decimal = decimal.replace(",", "");
            }
            if (decimal.matches("[0-9]+([.,][0-9]+)?")) {
                return new BigDecimal(decimal.replace(',', '.'));
            }
        }
        throw new IllegalArgumentException("Inserisci un diametro valido in millimetri.");
    }

    public static BigDecimal validateDiameter(BigDecimal value) {
        if (value.signum() <= 0 || value.compareTo(new BigDecimal("9999.99")) > 0) {
            throw new IllegalArgumentException("Il diametro deve essere compreso tra 0,01 e 9.999,99 mm.");
        }
        try {
            return value.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Il diametro deve avere al massimo due cifre decimali.");
        }
    }
}
