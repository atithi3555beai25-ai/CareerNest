public class ConcurrencyReportService {

    public void compareSequentialAndConcurrent() throws InterruptedException {
        System.out.println("\n===== 1. SEQUENTIAL EXECUTION (calling run() directly) =====");
        System.out.println("Both tasks run one after another on the same 'main' thread.");

        PlacementStatsTask seqStats = new PlacementStatsTask();
        EligibilityReportTask seqEligibility = new EligibilityReportTask();

        long seqStart = System.currentTimeMillis();
        seqStats.run();
        seqEligibility.run();
        long seqTime = System.currentTimeMillis() - seqStart;

        System.out.println("Stats ran on thread       : " + seqStats.getExecutedByThread());
        System.out.println("Eligibility ran on thread : " + seqEligibility.getExecutedByThread());
        System.out.println("Sequential time taken     : " + seqTime + " ms");

        System.out.println("\n===== 2. CONCURRENT EXECUTION (calling start() + join()) =====");
        System.out.println("Both tasks start on separate worker threads and run together.");

        PlacementStatsTask conStats = new PlacementStatsTask();
        EligibilityReportTask conEligibilityTask = new EligibilityReportTask();
        Thread conEligibilityThread = new Thread(conEligibilityTask, "Eligibility-Worker");

        long conStart = System.currentTimeMillis();
        conStats.start();
        conEligibilityThread.start();

        conStats.join();
        conEligibilityThread.join();
        long conTime = System.currentTimeMillis() - conStart;

        System.out.println("Stats ran on thread       : " + conStats.getExecutedByThread());
        System.out.println("Eligibility ran on thread : " + conEligibilityTask.getExecutedByThread());
        System.out.println("Concurrent time taken     : " + conTime + " ms");

        System.out.println("\n===== COMBINED REPORT OUTPUT =====");
        System.out.println(conStats.getReport());
        System.out.println();
        System.out.println(conEligibilityTask.getReport());

        System.out.println("\nSummary: Sequential took " + seqTime + " ms vs Concurrent took " + conTime + " ms.");
    }
}
