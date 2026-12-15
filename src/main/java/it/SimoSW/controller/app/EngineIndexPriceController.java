package it.SimoSW.controller.app;

import it.SimoSW.model.EngineIndexPrice;
import it.SimoSW.model.dao.EngineIndexPriceDAO;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class EngineIndexPriceController {
    private final EngineIndexPriceDAO dao;

    public EngineIndexPriceController(EngineIndexPriceDAO dao) {
        this.dao = dao;
    }

    public List<EngineIndexPrice> prices(long entryId) {
        return dao.findByEntry(entryId);
    }

    public boolean save(long entryId, Long priceId, String description, String amount) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Inserisci la lavorazione.");
        }
        String work = description.strip();
        if (work.codePointCount(0, work.length()) > 200 || work.codePoints().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("La lavorazione deve contenere al massimo 200 caratteri validi.");
        }
        BigDecimal price;
        try {
            if (amount == null || !amount.strip().matches("[0-9]{1,8}([.,][0-9]{1,2})?")) {
                throw new IllegalArgumentException("Inserisci un prezzo valido con al massimo due decimali.");
            }
            price = new BigDecimal(amount.strip().replace(',', '.')).setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Inserisci un prezzo valido con al massimo due decimali.");
        }
        return priceId == null ? dao.create(entryId, work, price) : dao.update(entryId, priceId, work, price);
    }

    public boolean delete(long entryId, long priceId) {
        return dao.delete(entryId, priceId);
    }
}
