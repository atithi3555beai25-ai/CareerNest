import java.util.ArrayList;
import java.util.List;

public class EligibilityReportTask implements Runnable {

    private String report = "";
    private String errorMessage = null;

    @Override
    public void run() {
        try {
            ArrayList<Student> students = new StudentRepository().all();
            ArrayList<Job> jobs = new JobRepository().all();
            EligibilityService eligibilityService = new EligibilityService();

            int totalChecks = 0;
            int eligibleMatches = 0;
            ArrayList<String> fileLines = new ArrayList<>();
            fileLines.add("CareerNest Eligibility Report");

            for (Student student : students) {
                totalChecks += jobs.size();
                List<Job> matchedJobs = jobs.stream()
                        .filter(job -> eligibilityService.check(student, job).isEligible())
                        .toList();
                eligibleMatches += matchedJobs.size();

                if (matchedJobs.isEmpty() && !jobs.isEmpty()) {
                    fileLines.add(student.getName() + " (ID " + student.getId() + ") -> No eligible jobs currently");
                } else {
                    matchedJobs.forEach(job -> fileLines.add(
                            student.getName() + " (ID " + student.getId()
                                    + ") -> Eligible for " + job.getTitle() + " (Job ID " + job.getId() + ")"));
                }
            }

            FileStorage.write("eligibility_report", fileLines);

            StringBuilder sb = new StringBuilder();
            sb.append("--- Eligibility Match Summary ---\n");
            sb.append("Students Checked : ").append(students.size()).append("\n");
            sb.append("Jobs Checked     : ").append(jobs.size()).append("\n");
            sb.append("Total Checks Run : ").append(totalChecks).append("\n");
            sb.append("Eligible Matches : ").append(eligibleMatches).append("\n");
            sb.append("Saved Details To : data/eligibility_report.txt");

            report = sb.toString();
        } catch (Exception e) {
            errorMessage = "Error generating eligibility report: " + e.getMessage();
        }
    }

    public String getReport() {
        return errorMessage != null ? errorMessage : report;
    }
}
