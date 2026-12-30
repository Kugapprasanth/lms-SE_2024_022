
package lms.dao;

import lms.exception.DataAccessException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public final class Database {

    private Database() {
    }

    public static Connection getConnection() throws SQLException {

        String url = System.getProperty(
                "lms.db.url",
                "jdbc:sqlite:lms.db"
        );

        Connection connection =
                DriverManager.getConnection(url);

        try (PreparedStatement statement =
                     connection.prepareStatement(
                             "PRAGMA foreign_keys = ON")) {

            statement.execute();

            return connection;

        } catch (SQLException e) {
            connection.close();
            throw e;
        }
    }

    public static void init() {

        String createItems = """
                CREATE TABLE IF NOT EXISTS items (
                    id TEXT PRIMARY KEY,
                    type TEXT NOT NULL,
                    title TEXT NOT NULL,
                    detail TEXT NOT NULL
                )
                """;

        String createMembers = """
                CREATE TABLE IF NOT EXISTS members (
                    id TEXT PRIMARY KEY,
                    name TEXT NOT NULL,
                    type TEXT NOT NULL
                )
                """;

        String createLoans = """
                CREATE TABLE IF NOT EXISTS loans (
                    item_id TEXT NOT NULL,
                    borrowed_at TEXT NOT NULL,
                    member_id TEXT NOT NULL,
                    returned_at TEXT,
                    PRIMARY KEY (item_id, borrowed_at),
                    FOREIGN KEY (item_id) REFERENCES items(id),
                    FOREIGN KEY (member_id) REFERENCES members(id)
                )
                """;

        try (Connection connection = getConnection()) {

            try (PreparedStatement p =
                         connection.prepareStatement(createItems)) {
                p.execute();
            }

            try (PreparedStatement p =
                         connection.prepareStatement(createMembers)) {
                p.execute();
            }

            try (PreparedStatement p =
                         connection.prepareStatement(createLoans)) {
                p.execute();
            }

        } catch (SQLException e) {

            throw new DataAccessException(
                    "Could not initialize SQLite database", e);
        }
    }
}
