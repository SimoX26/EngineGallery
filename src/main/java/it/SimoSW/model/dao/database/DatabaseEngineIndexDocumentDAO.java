package it.SimoSW.model.dao.database;

import it.SimoSW.model.EngineIndexDocument;
import it.SimoSW.model.dao.EngineIndexDocumentDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DatabaseEngineIndexDocumentDAO implements EngineIndexDocumentDAO {
    @Override
    public List<EngineIndexDocument> findByEntry(long entryId) {
        String sql = "SELECT id, filename, created_at FROM engine_index_documents WHERE engine_index_id = ? ORDER BY created_at DESC, id DESC";
        List<EngineIndexDocument> documents = new ArrayList<>();
        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, entryId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    documents.add(new EngineIndexDocument(rows.getLong("id"), entryId, rows.getString("filename"),
                            rows.getTimestamp("created_at").toLocalDateTime()));
                }
            }
        } catch (SQLException ex) {
            throw failure(ex);
        }
        return documents;
    }

    @Override
    public Optional<DocumentContent> findContent(long entryId, long documentId) {
        String sql = "SELECT filename, content FROM engine_index_documents WHERE engine_index_id = ? AND id = ?";
        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, entryId);
            statement.setLong(2, documentId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(new DocumentContent(rows.getString("filename"), rows.getBytes("content")))
                        : Optional.empty();
            }
        } catch (SQLException ex) {
            throw failure(ex);
        }
    }

    @Override
    public boolean create(long entryId, String filename, byte[] content) {
        String sql = """
                INSERT INTO engine_index_documents (engine_index_id, filename, content)
                SELECT id, ?, ? FROM engine_index_entries WHERE id = ?
                """;
        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, filename);
            statement.setBytes(2, content);
            statement.setLong(3, entryId);
            return statement.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw failure(ex);
        }
    }

    @Override
    public boolean delete(long entryId, long documentId) {
        String sql = "DELETE FROM engine_index_documents WHERE engine_index_id = ? AND id = ?";
        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, entryId);
            statement.setLong(2, documentId);
            return statement.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw failure(ex);
        }
    }

    private static Connection open() throws SQLException {
        return ConnectionFactory.getInstance().getConnection();
    }

    private static IllegalStateException failure(SQLException ex) {
        return new IllegalStateException("Errore di accesso ai documenti del catalogo.", ex);
    }
}
