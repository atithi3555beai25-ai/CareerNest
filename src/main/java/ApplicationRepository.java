import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;

public class ApplicationRepository {

    // Fetch all applications
    public ArrayList<Application> all() throws Exception {

        ArrayList<Application> list = new ArrayList<>();

        String sql = "SELECT * FROM applications";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                list.add(new Application(
                    rs.getInt("id"),
                    rs.getInt("student_id"),
                    rs.getInt("job_id"),
                    rs.getString("status")
                ));
            }
        }

        return list;
    }

    // Find application using ID
    public Application find(int id) throws Exception {

        String sql = "SELECT * FROM applications WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Application(
                        rs.getInt("id"),
                        rs.getInt("student_id"),
                        rs.getInt("job_id"),
                        rs.getString("status")
                    );
                }
            }
        }

        return null;
    }

    // Check duplicate application
    public boolean exists(int studentId, int jobId) throws Exception {

        String sql = "SELECT id FROM applications WHERE student_id = ? AND job_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, jobId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Save application
    public void save(int studentId, int jobId) throws Exception {

        if (exists(studentId, jobId)) {
            throw new DuplicateApplicationException(
                "Already applied for this job"
            );
        }

        String sql = "INSERT INTO applications (student_id, job_id, status) VALUES (?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, studentId);
            ps.setInt(2, jobId);
            ps.setString(3, ApplicationStatus.APPLIED);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    System.out.println("Application ID: " + rs.getInt(1));
                }
            }

        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            throw new DuplicateApplicationException(
                "Invalid student/job ID or duplicate application"
            );
        }
    }

    // Fetch applications of a particular student
    public ArrayList<Application> forStudent(int studentId) throws Exception {

        ArrayList<Application> result = new ArrayList<>();

        String sql = "SELECT * FROM applications WHERE student_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    result.add(new Application(
                        rs.getInt("id"),
                        rs.getInt("student_id"),
                        rs.getInt("job_id"),
                        rs.getString("status")
                    ));
                }
            }
        }

        return result;
    }

    // Print all applications
    public void printAll() throws Exception {

        ArrayList<Application> list = all();

        if (list.isEmpty()) {
            System.out.println("No applications found");
        }

        for (Application a : list) {
            System.out.println(a);
        }
    }

    // Update application status
    public void updateStatus(int id, String status) throws Exception {

        if (!ApplicationStatus.SHORTLISTED.equals(status)
                && !ApplicationStatus.SELECTED.equals(status)
                && !ApplicationStatus.REJECTED.equals(status)) {

            throw new IllegalArgumentException("Invalid status");
        }

        String sql = "UPDATE applications SET status = ? WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, id);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new IllegalArgumentException("Application not found");
            }
        }
    }
}