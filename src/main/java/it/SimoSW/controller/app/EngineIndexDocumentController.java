package it.SimoSW.controller.app;

import it.SimoSW.model.EngineIndexDocument;
import it.SimoSW.model.dao.EngineIndexDocumentDAO;
import it.SimoSW.model.dao.EngineIndexDocumentDAO.DocumentContent;
import java.util.List;
import java.util.Optional;

public class EngineIndexDocumentController {
    public static final int MAX_BYTES = 10 * 1024 * 1024;
    private final EngineIndexDocumentDAO dao;

    public EngineIndexDocumentController(EngineIndexDocumentDAO dao) {
        this.dao = dao;
    }

    public List<EngineIndexDocument> documents(long entryId) {
        return dao.findByEntry(entryId);
    }

    public Optional<DocumentContent> content(long entryId, long documentId) {
        return dao.findContent(entryId, documentId);
    }

    public boolean create(long entryId, String name, byte[] content) {
        if (name == null || name.isBlank() || content == null || content.length == 0) {
            throw new IllegalArgumentException("Seleziona un documento.");
        }
        String filename = name.replace('\\', '/');
        filename = filename.substring(filename.lastIndexOf('/') + 1).strip();
        if (filename.isEmpty() || filename.codePointCount(0, filename.length()) > 255
                || filename.codePoints().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Il nome del documento non è valido.");
        }
        if (content.length > MAX_BYTES) {
            throw new IllegalArgumentException("Il documento supera il limite di 10 MB.");
        }
        return dao.create(entryId, filename, content);
    }

    public boolean delete(long entryId, long documentId) {
        return dao.delete(entryId, documentId);
    }
}
