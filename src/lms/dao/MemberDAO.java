
package lms.dao;

import lms.exception.DataAccessException;
import lms.model.Member;
import lms.model.Staff;
import lms.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {

    public void insert(Member member) {

        String type;

        if (member instanceof Student) {

            type = "STUDENT";

        } else if (member instanceof Staff) {

            type = "STAFF";

        } else {

            throw new IllegalArgumentException(
                    "Only Student or Staff can be saved");
        }

        String sql =
                "INSERT INTO members (id, name, type) "
                        + "VALUES (?, ?, ?)";

        try (Connection connection = Database.getConnection();
             PreparedStatement p =
                     connection.prepareStatement(sql)) {

            p.setString(1, member.getMemberId());
            p.setString(2, member.getName());
            p.setString(3, type);

            p.executeUpdate();

        } catch (SQLException e) {

            throw new DataAccessException(
                    "Could not save member "
                            + member.getMemberId(), e);
        }
    }

    public List<Member> findAll() {

        String sql =
                "SELECT id, name, type "
                        + "FROM members ORDER BY rowid";

        List<Member> result = new ArrayList<>();

        try (Connection connection = Database.getConnection();
             PreparedStatement p =
                     connection.prepareStatement(sql);
             ResultSet rows = p.executeQuery()) {

            while (rows.next()) {

                String id = rows.getString("id");
                String name = rows.getString("name");

                Member member = switch (rows.getString("type")) {

                    case "STUDENT" ->
                            new Student(id, name);

                    case "STAFF" ->
                            new Staff(id, name);

                    default ->
                            throw new IllegalArgumentException(
                                    "Unknown member type in database: "
                                            + rows.getString("type"));
                };

                result.add(member);
            }

        } catch (SQLException e) {

            throw new DataAccessException(
                    "Could not load members", e);
        }

        return result;
    }
}
