package it.SimoSW.controller.app;

import it.SimoSW.model.EngineIndexEntry;
import it.SimoSW.model.EngineIndexEntry.Values;
import it.SimoSW.model.dao.EngineIndexDAO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class EngineIndexController {
    private final EngineIndexDAO dao;

    public EngineIndexController(EngineIndexDAO dao) {
        this.dao = dao;
    }

    public List<EngineIndexEntry> entries(DiameterRange range) {
        return dao.findInRange(range.min(), range.max());
    }

    public long count(DiameterRange range) {
        return dao.countInRange(range.min(), range.max());
    }

    public Optional<EngineIndexEntry> findById(long id) {
        return id > 0 ? dao.findById(id) : Optional.empty();
    }

    public void create(Values values) {
        dao.create(values);
    }

    public boolean update(long id, Values values) {
        return dao.update(id, values);
    }

    public boolean delete(long id) {
        return dao.delete(id);
    }

    public static Values parseValues(String diameter, String model, String displacement, String valves, String code) {
        return new Values(EngineIndexEntry.parseDiameter(diameter), model, parseInteger(displacement, "Cilindrata"),
                parseInteger(valves, "Numero di valvole"), code);
    }

    private static Integer parseInteger(String text, String label) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(text.strip());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(label + ": inserisci un numero intero positivo.");
        }
    }

    public record DiameterRange(BigDecimal min, BigDecimal max) {
        public static final DiameterRange ALL = new DiameterRange(null, null);

        public DiameterRange {
            if (min != null && min.signum() != 0) {
                min = EngineIndexEntry.validateDiameter(min);
            }
            if (max != null && max.signum() != 0) {
                max = EngineIndexEntry.validateDiameter(max);
            }
            if (min != null && max != null && min.compareTo(max) > 0) {
                throw new IllegalArgumentException("Il diametro minimo deve essere minore o uguale al massimo.");
            }
        }

        public static DiameterRange parse(boolean all, String min, String max) {
            return all ? ALL : new DiameterRange(EngineIndexEntry.parseDiameter(min), EngineIndexEntry.parseDiameter(max));
        }
    }
}
