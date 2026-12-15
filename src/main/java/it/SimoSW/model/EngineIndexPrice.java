package it.SimoSW.model;

import java.math.BigDecimal;

public record EngineIndexPrice(long id, String description, BigDecimal price) {
    public long getId() { return id; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
}
