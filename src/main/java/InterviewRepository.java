import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class InterviewRepository {

    // Fetch all interviews
    public ArrayList<Interview> all() throws Exception {

        ArrayList<Interview> list = new ArrayList<>();

        String sql = "SELECT application_id, interview_date, result FROM interviews";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Interview interview = new Interview(
                    rs.getInt("application_id"),
                    rs.getString("interview_date"),
                    rs.getString("result")
                );

                list.add(interview);
            }
        }

        return list;
    }

    // Save interview
    public void save(Interview item) throws Exception {

        if (new ApplicationRepository().find(item.getApplicationId()) == null) {
            throw new IllegalArgumentException("Application not found");
        }

        RecordValidator.text(item.getDate());
        RecordValidator.text(item.getResult());

        String sql = "INSERT INTO interviews (application_id, interview_date, result) VALUES (?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, item.getApplicationId());
            ps.setString(2, item.getDate());
            ps.setString(3, item.getResult());

            ps.executeUpdate();
        }
    }

    // Print all interviews
    public void printAll() throws Exception {

        int id = 1;

        for (Interview item : all()) {

            System.out.println(
                id++ + " | Application: "
                + item.getApplicationId()
                + " | " + item.getDate()
                + " | " + item.getResult()
            );
        }
    }
}