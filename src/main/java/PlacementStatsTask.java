import java.util.ArrayList;
import java.util.HashMap;

public class PlacementStatsTask extends Thread {

    private String report = "";
    private String executedByThread = "";
    private String errorMessage = null;

    public PlacementStatsTask() {
        super("PlacementStats-Worker");
    }

    @Override
    public void run() {
        executedByThread = Thread.currentThread().getName();

        try {
            Thread.sleep(300);

            int studentCount = new StudentRepository().all().size();
            int companyCount = new CompanyRepository().all().size();
            int jobCount = new JobRepository().all().size();
            ArrayList<Application> applications = new ApplicationRepository().all();
            int interviewCount = new InterviewRepository().all().size();

            HashMap<String, Integer> statusCounts = new HashMap<>();
            for (Application app : applications) {
                String status = app.getStatus();
                statusCounts.put(status, statusCounts.getOrDefault(status, 0) + 1);
            }

            StringBuilder sb = new StringBuilder();
            sb.append("--- Placement Statistics (Thread: ").append(executedByThread).append(") ---\n");
            sb.append("Total Students     : ").append(studentCount).append("\n");
            sb.append("Total Companies    : ").append(companyCount).append("\n");
            sb.append("Total Jobs         : ").append(jobCount).append("\n");
            sb.append("Total Applications : ").append(applications.size()).append("\n");
            sb.append("  Applied          : ").append(statusCounts.getOrDefault(ApplicationStatus.APPLIED, 0)).append("\n");
            sb.append("  Shortlisted      : ").append(statusCounts.getOrDefault(ApplicationStatus.SHORTLISTED, 0)).append("\n");
            sb.append("  Selected         : ").append(statusCounts.getOrDefault(ApplicationStatus.SELECTED, 0)).append("\n");
            sb.append("  Rejected         : ").append(statusCounts.getOrDefault(ApplicationStatus.REJECTED, 0)).append("\n");
            sb.append("Total Interviews   : ").append(interviewCount);

            report = sb.toString();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            errorMessage = "PlacementStatsTask was interrupted.";
        } catch (Exception e) {
            errorMessage = "Error generating placement stats: " + e.getMessage();
        }
    }

    public String getReport() {
        return errorMessage != null ? errorMessage : report;
    }

    public String getExecutedByThread() {
        return executedByThread;
    }
}
