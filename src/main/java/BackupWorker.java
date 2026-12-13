import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class BackupWorker extends Thread {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private final long intervalMillis;

    private volatile int backupCount = 0;
    private volatile String lastBackupTime = "Not yet run";
    private volatile String status = "Created (not started)";

    public BackupWorker(long intervalMillis) {
        super("AutoBackup-Thread");
        this.intervalMillis = intervalMillis;
        setDaemon(true);
    }

    @Override
    public void run() {
        status = "Running in background";

        while (!Thread.currentThread().isInterrupted()) {
            try {
                performBackup();
                Thread.sleep(intervalMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                status = "Stopped (interrupted cleanly)";
                break;
            } catch (Exception e) {
                status = "Error during backup: " + e.getMessage();
                break;
            }
        }

        if (!status.startsWith("Error")) {
            status = "Stopped (interrupted cleanly)";
        }
    }

    public void performBackup() throws Exception {
        int students = new StudentRepository().all().size();
        int companies = new CompanyRepository().all().size();
        int jobs = new JobRepository().all().size();
        int applications = new ApplicationRepository().all().size();
        int interviews = new InterviewRepository().all().size();

        String now = LocalTime.now().format(TIME_FORMAT);

        ArrayList<String> lines = new ArrayList<>();
        lines.add("CareerNest Auto-Backup Snapshot");
        lines.add("Backup Time: " + now);
        lines.add("Thread: " + Thread.currentThread().getName());
        lines.add("Students: " + students);
        lines.add("Companies: " + companies);
        lines.add("Jobs: " + jobs);
        lines.add("Applications: " + applications);
        lines.add("Interviews: " + interviews);

        FileStorage.write("backup_summary", lines);

        backupCount++;
        lastBackupTime = now;
    }

    public String getStatusSummary() {
        return "Thread Name   : " + getName() + "\n"
                + "Thread State  : " + getState() + "\n"
                + "Is Alive      : " + isAlive() + "\n"
                + "Worker Status : " + status + "\n"
                + "Backups Saved : " + backupCount + "\n"
                + "Last Backup   : " + lastBackupTime + " (saved to data/backup_summary.txt)";
    }
}
