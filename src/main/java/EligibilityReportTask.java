import java.util.ArrayList;

public class EligibilityReportTask implements Runnable {

    private String report = "";
    private String executedByThread = "";
    private String errorMessage = null;

    @Override
    public void run() {
        executedByThread = Thread.currentThread().getName();

        try {
            Thread.sleep(300);

            ArrayList<Student> students = new StudentRepository().all();
            ArrayList<Job> jobs = new JobRepository().all();
            EligibilityService eligibilityService = new EligibilityService();

            int totalChecks = 0;
            int eligibleMatches = 0;
            ArrayList<String> fileLines = new ArrayList<>();
            fileLines.add("CareerNest Eligibility Report (Thread: " + executedByThread + ")");

            for (Student student : students) {
                int studentMatches = 0;
                for (Job job : jobs) {
                    totalChecks++;
                    EligibilityResult result = eligibilityService.check(student, job);
                    if (result.isEligible()) {
                        eligibleMatches++;
                        studentMatches++;
                        fileLines.add(student.getName() + " (ID " + student.getId()
                                + ") -> Eligible for " + job.getTitle() + " (Job ID " + job.getId() + ")");
                    }
                }
                if (studentMatches == 0 && !jobs.isEmpty()) {
                    fileLines.add(student.getName() + " (ID " + student.getId() + ") -> No eligible jobs currently");
                }
            }

            FileStorage.write("eligibility_report", fileLines);

            StringBuilder sb = new StringBuilder();
            sb.append("--- Eligibility Match Report (Thread: ").append(executedByThread).append(") ---\n");
            sb.append("Students Checked : ").append(students.size()).append("\n");
            sb.append("Jobs Checked     : ").append(jobs.size()).append("\n");
            sb.append("Total Checks Run : ").append(totalChecks).append("\n");
            sb.append("Eligible Matches : ").append(eligibleMatches).append("\n");
            sb.append("Saved Details To : data/eligibility_report.txt");

            report = sb.toString();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            errorMessage = "EligibilityReportTask was interrupted.";
        } catch (Exception e) {
            errorMessage = "Error generating eligibility report: " + e.getMessage();
        }
    }

    public String getReport() {
        return errorMessage != null ? errorMessage : report;
    }

    public String getExecutedByThread() {
        return executedByThread;
    }
}
