package it.SimoSW.model.dao.database;

import it.SimoSW.model.EngineIndexPrice;
import it.SimoSW.model.dao.EngineIndexPriceDAO;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DatabaseEngineIndexPriceDAO implements EngineIndexPriceDAO {
    @Override
    public List<EngineIndexPrice> findByEntry(long entryId) {
        String sql = "SELECT id, work_description, price_eur FROM engine_index_prices WHERE engine_index_id = ? ORDER BY id";
        List<EngineIndexPrice> prices = new ArrayList<>();
        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, entryId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    prices.add(new EngineIndexPrice(rows.getLong("id"), rows.getString("work_description"),
                            rows.getBigDecimal("price_eur")));
                }
            }
        } catch (SQLException ex) {
            throw failure(ex);
        }
        return prices;
    }

    @Override
    public boolean create(long entryId, String description, BigDecimal price) {
        String sql = """
                INSERT INTO engine_index_prices (engine_index_id, work_description, price_eur)
                SELECT id, ?, ? FROM engine_index_entries WHERE id = ?
                """;
        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, description);
            statement.setBigDecimal(2, price);
            statement.setLong(3, entryId);
            return statement.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw failure(ex);
        }
    }

    @Override
    public boolean update(long entryId, long priceId, String description, BigDecimal price) {
        String sql = "UPDATE engine_index_prices SET work_description = ?, price_eur = ? WHERE engine_index_id = ? AND id = ?";
        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, description);
            statement.setBigDecimal(2, price);
            statement.setLong(3, entryId);
            statement.setLong(4, priceId);
            if (statement.executeUpdate() > 0) return true;
            try (PreparedStatement check = connection.prepareStatement(
                    "SELECT id FROM engine_index_prices WHERE engine_index_id = ? AND id = ?")) {
                check.setLong(1, entryId);
                check.setLong(2, priceId);
                try (ResultSet row = check.executeQuery()) {
                    return row.next();
                }
            }
        } catch (SQLException ex) {
            throw failure(ex);
        }
    }

    @Override
    public boolean delete(long entryId, long priceId) {
        String sql = "DELETE FROM engine_index_prices WHERE engine_index_id = ? AND id = ?";
        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, entryId);
            statement.setLong(2, priceId);
            return statement.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw failure(ex);
        }
    }

    private static Connection open() throws SQLException {
        return ConnectionFactory.getInstance().getConnection();
    }

    private static IllegalStateException failure(SQLException ex) {
        return new IllegalStateException("Errore di accesso al listino del motore.", ex);
    }
}
