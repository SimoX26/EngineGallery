package it.SimoSW.model;

import java.time.LocalDateTime;

public record EngineIndexDocument(long id, long engineIndexId, String filename, LocalDateTime createdAt) {
    public long getId() { return id; }
    public String getFilename() { return filename; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
