package it.SimoSW.model.dao.database;

import it.SimoSW.model.EngineIndexEntry;
import it.SimoSW.model.EngineIndexEntry.Values;
import it.SimoSW.model.dao.EngineIndexDAO;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DatabaseEngineIndexDAO implements EngineIndexDAO {

    @Override
    public Optional<EngineIndexEntry> findById(long id) {
        String sql = "SELECT id, cylinder_diameter_mm, engine_model, displacement_cc, valve_count, engine_code FROM engine_index_entries WHERE id = ?";
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet row = statement.executeQuery()) {
                if (!row.next()) return Optional.empty();
                return Optional.of(new EngineIndexEntry(row.getLong("id"), new Values(
                        row.getBigDecimal("cylinder_diameter_mm"), row.getString("engine_model"),
                        row.getObject("displacement_cc", Integer.class),
                        row.getObject("valve_count", Integer.class), row.getString("engine_code"))));
            }
        } catch (SQLException ex) {
            throw databaseError(ex);
        }
    }

    private static final String INSERT = """
            INSERT INTO engine_index_entries
                (cylinder_diameter_mm, engine_model, displacement_cc, valve_count, engine_code, duplicate_key)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
    private static final String UPDATE = """
            UPDATE engine_index_entries
            SET cylinder_diameter_mm = ?, engine_model = ?, displacement_cc = ?, valve_count = ?,
                engine_code = ?, duplicate_key = ?
            WHERE id = ?
            """;

    @Override
    public List<EngineIndexEntry> findInRange(BigDecimal min, BigDecimal max) {
        String sql = """
                SELECT id, cylinder_diameter_mm, engine_model, displacement_cc, valve_count, engine_code
                FROM engine_index_entries
                """ + rangeCondition(min, max) + """
                ORDER BY cylinder_diameter_mm, displacement_cc IS NULL, displacement_cc,
                         valve_count IS NULL, valve_count, id
                """;
        List<EngineIndexEntry> entries = new ArrayList<>();
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindRange(statement, min, max);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    entries.add(new EngineIndexEntry(rows.getLong("id"), new Values(
                            rows.getBigDecimal("cylinder_diameter_mm"), rows.getString("engine_model"),
                            rows.getObject("displacement_cc", Integer.class),
                            rows.getObject("valve_count", Integer.class), rows.getString("engine_code"))));
                }
            }
        } catch (SQLException ex) {
            throw databaseError(ex);
        }
        return entries;
    }

    @Override
    public long countInRange(BigDecimal min, BigDecimal max) {
        String sql = "SELECT COUNT(*) FROM engine_index_entries " + rangeCondition(min, max);
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindRange(statement, min, max);
            try (ResultSet rows = statement.executeQuery()) {
                rows.next();
                return rows.getLong(1);
            }
        } catch (SQLException ex) {
            throw databaseError(ex);
        }
    }

    @Override
    public void create(Values values) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT)) {
            bindValues(statement, values);
            statement.executeUpdate();
        } catch (SQLException ex) {
            if (isDuplicate(ex)) {
                throw new DuplicateEntryException();
            }
            throw databaseError(ex);
        }
    }

    @Override
    public boolean update(long id, Values values) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE)) {
            bindValues(statement, values);
            statement.setLong(7, id);
            if (statement.executeUpdate() > 0) {
                return true;
            }
            try (PreparedStatement check = connection.prepareStatement("SELECT id FROM engine_index_entries WHERE id = ?")) {
                check.setLong(1, id);
                try (ResultSet rows = check.executeQuery()) {
                    return rows.next();
                }
            }
        } catch (SQLException ex) {
            if (isDuplicate(ex)) {
                throw new DuplicateEntryException();
            }
            throw databaseError(ex);
        }
    }

    @Override
    public boolean delete(long id) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM engine_index_entries WHERE id = ?")) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw databaseError(ex);
        }
    }

    private static Connection openConnection() throws SQLException {
        return ConnectionFactory.getInstance().getConnection();
    }

    private static String rangeCondition(BigDecimal min, BigDecimal max) {
        if (min != null && max != null) {
            return "WHERE cylinder_diameter_mm BETWEEN ? AND ? ";
        }
        if (min != null) {
            return "WHERE cylinder_diameter_mm >= ? ";
        }
        return max == null ? "" : "WHERE cylinder_diameter_mm <= ? ";
    }

    private static void bindRange(PreparedStatement statement, BigDecimal min, BigDecimal max) throws SQLException {
        if (min != null) {
            statement.setBigDecimal(1, min);
        }
        if (max != null) {
            statement.setBigDecimal(min == null ? 1 : 2, max);
        }
    }

    private static void bindValues(PreparedStatement statement, Values values) throws SQLException {
        statement.setBigDecimal(1, values.cylinderDiameterMm());
        statement.setString(2, values.engineModel());
        statement.setObject(3, values.displacementCc(), Types.INTEGER);
        statement.setObject(4, values.valveCount(), Types.INTEGER);
        statement.setString(5, values.engineCode());
        statement.setBytes(6, hash(values.duplicateKey()));
    }

    private static byte[] hash(String key) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(key.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static boolean isDuplicate(SQLException ex) {
        return ex.getErrorCode() == 1062;
    }

    private static IllegalStateException databaseError(SQLException ex) {
        return new IllegalStateException("Errore di accesso all’indice motori.", ex);
    }
}
