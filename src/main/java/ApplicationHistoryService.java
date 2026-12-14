import java.util.ArrayList;
import java.util.HashMap;

public class ApplicationHistoryService {

    public void show(int studentId) throws Exception {

        ArrayList<Application> applications =
                new ApplicationRepository().forStudent(studentId);

        if (applications.isEmpty()) {
            System.out.println("No applications found.");
            return;
        }

        HashMap<String, Integer> statusCount = new HashMap<>();

        System.out.println("\n--- Application History ---");

        applications.forEach(a -> {
            System.out.println(a);
            statusCount.merge(a.getStatus(), 1, (count, one) -> count + one);
        });

        System.out.println("\n--- Application Summary ---");

        System.out.println("Total Applications: " + applications.size());

        System.out.println("Applied: " +
                statusCount.getOrDefault(ApplicationStatus.APPLIED, 0));

        System.out.println("Shortlisted: " +
                statusCount.getOrDefault(ApplicationStatus.SHORTLISTED, 0));

        System.out.println("Selected: " +
                statusCount.getOrDefault(ApplicationStatus.SELECTED, 0));

        System.out.println("Rejected: " +
                statusCount.getOrDefault(ApplicationStatus.REJECTED, 0));
    }
}
