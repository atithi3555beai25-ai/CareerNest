import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class CompanyRepository {

    // Fetch all companies from database
    public ArrayList<Company> all() throws Exception {
        ArrayList<Company> list = new ArrayList<>();

        String sql = "SELECT id, name FROM companies";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Company company = new Company(
                    rs.getInt("id"),
                    rs.getString("name")
                );

                list.add(company);
            }
        }

        return list;
    }

    // Find company using ID
    public Company find(int id) throws Exception {

        String sql = "SELECT id, name FROM companies WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Company(
                        rs.getInt("id"),
                        rs.getString("name")
                    );
                }
            }
        }

        return null;
    }

    // Save company in database
    public void save(Company company) throws Exception {

        if (company == null) {
            throw new Exception("Company cannot be null");
        }

        int id = company.getId();
        String name = company.getName();

        if (id <= 0) {
            throw new Exception("Invalid Company ID");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new Exception("Company name is required");
        }

        if (find(id) != null) {
            throw new Exception("Company ID already exists");
        }

        String sql = "INSERT INTO companies (id, name) VALUES (?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setString(2, name.trim());

            ps.executeUpdate();
        }
    }

    // Sort companies alphabetically
    public ArrayList<Company> sortedCompanies() throws Exception {

        ArrayList<Company> list = new ArrayList<>();

        String sql = "SELECT id, name FROM companies ORDER BY LOWER(name)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Company(
                    rs.getInt("id"),
                    rs.getString("name")
                ));
            }
        }

        return list;
    }
}