import java.sql.*;
import java.util.ArrayList;

public class StudentRepository {

    // 1. Fetch all students from MySQL
    public ArrayList<Student> all() throws Exception {

        ArrayList<Student> list = new ArrayList<>();

        String sql = "SELECT * FROM students";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Student s = new Student(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("branch"),
                    rs.getDouble("cgpa"),
                    rs.getInt("backlogs")
                );

                list.add(s);
            }
        }

        return list;
    }

    // 2. Find a student using ID
    public Student find(int id) throws Exception {

        String sql = "SELECT * FROM students WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("branch"),
                        rs.getDouble("cgpa"),
                        rs.getInt("backlogs")
                    );
                }
            }
        }

        return null;
    }

    // 3. Save a new student into MySQL
    public void save(Student item) throws Exception {

        RecordValidator.id(item.getId());

        if (find(item.getId()) != null)
            throw new IllegalArgumentException("ID already exists");

        RecordValidator.text(item.getName());
        RecordValidator.text(item.getBranch());

        if (!new InputValidator().cgpa(item.getCgpa())
                || item.getBacklogs() < 0) {
            throw new IllegalArgumentException("Invalid CGPA or backlogs");
        }

        String sql = "INSERT INTO students (id, name, branch, cgpa, backlogs) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, item.getId());
            ps.setString(2, item.getName());
            ps.setString(3, item.getBranch());
            ps.setDouble(4, item.getCgpa());
            ps.setInt(5, item.getBacklogs());

            ps.executeUpdate();
        }
    }
}