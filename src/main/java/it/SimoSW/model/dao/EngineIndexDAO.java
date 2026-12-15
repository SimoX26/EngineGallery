package it.SimoSW.model.dao;

import it.SimoSW.model.EngineIndexEntry;
import it.SimoSW.model.EngineIndexEntry.Values;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface EngineIndexDAO {
    List<EngineIndexEntry> findInRange(BigDecimal min, BigDecimal max);

    long countInRange(BigDecimal min, BigDecimal max);

    Optional<EngineIndexEntry> findById(long id);

    void create(Values values);

    boolean update(long id, Values values);

    boolean delete(long id);

    class DuplicateEntryException extends RuntimeException {
        public DuplicateEntryException() {
            super("Un motore con gli stessi dati è già presente nell’indice.");
        }
    }
}
