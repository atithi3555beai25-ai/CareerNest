public class ConcurrencyReportService {

    public void generateReport() throws InterruptedException {
        PlacementStatsTask statsTask = new PlacementStatsTask();
        EligibilityReportTask eligibilityTask = new EligibilityReportTask();
        Thread eligibilityThread = new Thread(eligibilityTask, "Eligibility-Worker");

        statsTask.start();
        eligibilityThread.start();

        statsTask.join();
        eligibilityThread.join();

        System.out.println("\n===== CareerNest Placement Report =====");
        System.out.println(statsTask.getReport());
        System.out.println();
        System.out.println(eligibilityTask.getReport());
    }
}
