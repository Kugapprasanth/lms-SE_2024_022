
package lms.dao;

import lms.exception.DataAccessException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ItemDAO {

    public void insert(LibraryItem item) {

        String sql =
                "INSERT INTO items (id, type, title, detail) "
                        + "VALUES (?, ?, ?, ?)";

        String detail;

        if (item instanceof Book book) {

            detail = book.getAuthor();

        } else if (item instanceof DVD dvd) {

            detail = String.valueOf(
                    dvd.getDurationMinutes());

        } else if (item instanceof Magazine magazine) {

            detail = String.valueOf(
                    magazine.getIssueNumber());

        } else {

            throw new IllegalArgumentException(
                    "Unsupported item type: "
                            + item.getClass().getName());
        }

        try (Connection connection = Database.getConnection();
             PreparedStatement p =
                     connection.prepareStatement(sql)) {

            p.setString(1, item.getId());

            p.setString(2,
                    item.getClass().getSimpleName());

            p.setString(3, item.getTitle());

            p.setString(4, detail);

            p.executeUpdate();

        } catch (SQLException e) {

            throw new DataAccessException(
                    "Could not save item " + item.getId(), e);
        }
    }

    public List<LibraryItem> findAll() {

        String sql =
                "SELECT id, type, title, detail "
                        + "FROM items ORDER BY rowid";

        List<LibraryItem> result = new ArrayList<>();

        try (Connection connection = Database.getConnection();
             PreparedStatement p =
                     connection.prepareStatement(sql);
             ResultSet rows = p.executeQuery()) {

            while (rows.next()) {

                String id = rows.getString("id");

                String title = rows.getString("title");

                String detail = rows.getString("detail");

                LibraryItem item = switch (rows.getString("type")) {

                    case "Book" ->
                            new Book(id, title, detail);

                    case "DVD" ->
                            new DVD(
                                    id,
                                    title,
                                    Integer.parseInt(detail)
                            );

                    case "Magazine" ->
                            new Magazine(
                                    id,
                                    title,
                                    Integer.parseInt(detail)
                            );

                    default ->
                            throw new IllegalArgumentException(
                                    "Unknown item type in database: "
                                            + rows.getString("type"));
                };

                result.add(item);
            }

        } catch (SQLException e) {

            throw new DataAccessException(
                    "Could not load items", e);
        }

        return result;
    }
}
