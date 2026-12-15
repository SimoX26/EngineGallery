package it.SimoSW.model.dao;

import it.SimoSW.model.EngineIndexPrice;
import java.math.BigDecimal;
import java.util.List;

public interface EngineIndexPriceDAO {
    List<EngineIndexPrice> findByEntry(long entryId);
    boolean create(long entryId, String description, BigDecimal price);
    boolean update(long entryId, long priceId, String description, BigDecimal price);
    boolean delete(long entryId, long priceId);
}
