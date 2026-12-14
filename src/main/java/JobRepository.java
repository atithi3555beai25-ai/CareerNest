import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashSet;

public class JobRepository {

    // Fetch all jobs from database
    public ArrayList<Job> all() throws Exception {

        ArrayList<Job> list = new ArrayList<>();

        String sql = "SELECT * FROM jobs";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Job job = new Job(
                    rs.getInt("id"),
                    rs.getInt("company_id"),
                    rs.getString("title"),
                    rs.getString("branch"),
                    rs.getDouble("min_cgpa"),
                    rs.getInt("max_backlogs")
                );

                list.add(job);
            }
        }

        return list;
    }

    // Find job using ID
    public Job find(int id) throws Exception {

        String sql = "SELECT * FROM jobs WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Job(
                        rs.getInt("id"),
                        rs.getInt("company_id"),
                        rs.getString("title"),
                        rs.getString("branch"),
                        rs.getDouble("min_cgpa"),
                        rs.getInt("max_backlogs")
                    );
                }
            }
        }

        return null;
    }

    // Save job in database
    public void save(Job item) throws Exception {

        RecordValidator.id(item.getId());

        if (find(item.getId()) != null) {
            throw new IllegalArgumentException("ID already exists");
        }

        RecordValidator.text(item.getTitle());
        RecordValidator.text(item.getBranch());

        if (new CompanyRepository().find(item.getCompanyId()) == null) {
            throw new IllegalArgumentException("Company not found");
        }

        if (!new InputValidator().cgpa(item.getMinCgpa())
                || item.getMaxBacklogs() < 0) {
            throw new IllegalArgumentException("Invalid eligibility limits");
        }

        String sql = "INSERT INTO jobs "
                + "(id, company_id, title, branch, min_cgpa, max_backlogs) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, item.getId());
            ps.setInt(2, item.getCompanyId());
            ps.setString(3, item.getTitle());
            ps.setString(4, item.getBranch());
            ps.setDouble(5, item.getMinCgpa());
            ps.setInt(6, item.getMaxBacklogs());

            ps.executeUpdate();
        }
    }

    // Get unique branches
    public HashSet<String> getUniqueBranches() throws Exception {

        HashSet<String> branches = new HashSet<>();

        for (Job item : all()) {

            String branch = item.getBranch();

            if (branch != null && !branch.trim().isEmpty()) {
                branches.add(branch.trim().toUpperCase());
            }
        }

        return branches;
    }
}