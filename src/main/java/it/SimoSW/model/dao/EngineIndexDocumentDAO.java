package it.SimoSW.model.dao;

import it.SimoSW.model.EngineIndexDocument;
import java.util.List;
import java.util.Optional;

public interface EngineIndexDocumentDAO {
    List<EngineIndexDocument> findByEntry(long entryId);
    Optional<DocumentContent> findContent(long entryId, long documentId);
    boolean create(long entryId, String filename, byte[] content);
    boolean delete(long entryId, long documentId);

    record DocumentContent(String filename, byte[] content) { }
}
