
package lms.dao;

import lms.exception.DataAccessException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class LoanDAO {

    public record OpenLoan(
            String itemId,
            String memberId) {
    }

    public record HistoryRow(
            String borrowedAt,
            String itemTitle,
            String memberName,
            String returnedAt) {
    }

    public void recordLoan(String itemId, String memberId) {

        String sql = """
                INSERT INTO loans
                    (item_id, member_id, borrowed_at, returned_at)
                VALUES (?, ?, datetime('now'), NULL)
                """;

        try (Connection connection = Database.getConnection();
             PreparedStatement p =
                     connection.prepareStatement(sql)) {

            p.setString(1, itemId);
            p.setString(2, memberId);
            p.executeUpdate();

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Could not record the loan of " + itemId, e);
        }
    }

    public void recordReturn(String itemId) {

        String sql = """
                UPDATE loans
                SET returned_at = datetime('now')
                WHERE item_id = ?
                  AND returned_at IS NULL
                """;

        try (Connection connection = Database.getConnection();
             PreparedStatement p =
                     connection.prepareStatement(sql)) {

            p.setString(1, itemId);

            int updated = p.executeUpdate();

            if (updated != 1) {
                throw new DataAccessException(
                        "Expected exactly one open loan for "
                                + itemId + ", updated " + updated,
                        new SQLException("Incorrect active loan count"));
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Could not record return of " + itemId, e);
        }
    }

    public List<OpenLoan> findOpenLoans() {

        String sql = """
                SELECT item_id, member_id
                FROM loans
                WHERE returned_at IS NULL
                ORDER BY borrowed_at, item_id
                """;

        List<OpenLoan> result = new ArrayList<>();

        try (Connection connection = Database.getConnection();
             PreparedStatement p =
                     connection.prepareStatement(sql);
             ResultSet rows = p.executeQuery()) {

            while (rows.next()) {
                result.add(new OpenLoan(
                        rows.getString("item_id"),
                        rows.getString("member_id")));
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Could not load open loans", e);
        }

        return result;
    }

    public List<HistoryRow> history() {

        String sql = """
                SELECT
                    l.borrowed_at,
                    i.title AS item_title,
                    m.name AS member_name,
                    l.returned_at
                FROM loans l
                JOIN items i ON i.id = l.item_id
                JOIN members m ON m.id = l.member_id
                ORDER BY l.borrowed_at, l.item_id
                """;

        List<HistoryRow> result = new ArrayList<>();

        try (Connection connection = Database.getConnection();
             PreparedStatement p =
                     connection.prepareStatement(sql);
             ResultSet rows = p.executeQuery()) {

            while (rows.next()) {
                result.add(new HistoryRow(
                        rows.getString("borrowed_at"),
                        rows.getString("item_title"),
                        rows.getString("member_name"),
                        rows.getString("returned_at")));
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Could not load loan history", e);
        }

        return result;
    }

    public int countOverdue(int days) {

        if (days < 0) {
            throw new IllegalArgumentException(
                    "Days cannot be negative");
        }

        String sql = """
                SELECT COUNT(*)
                FROM loans
                WHERE returned_at IS NULL
                  AND borrowed_at < ?
                """;

        String cutoff = LocalDateTime.now(ZoneOffset.UTC)
                .minusDays(days)
                .format(DateTimeFormatter.ofPattern(
                        "yyyy-MM-dd HH:mm:ss"));

        try (Connection connection = Database.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, cutoff);

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt(1) : 0;
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Could not count overdue loans", e);
        }
    }
}
