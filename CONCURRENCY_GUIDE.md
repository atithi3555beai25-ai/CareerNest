# Concurrency & Multithreading in CareerNest (Simple Guide)

This guide explains every concurrency topic from the syllabus in simple language and shows where it is used in **CareerNest**.

---

## 1. Program, Process, and Thread
- **Program:** Code stored on disk (for example, our `.java` / `.class` files in CareerNest). It does nothing until you run it.
- **Process:** A running program in memory with its own separate memory space (for example, running `java -cp out Main` starts one JVM process).
- **Thread:** A smaller unit of execution *inside* a process. All threads in the same process share the same memory.
  - In CareerNest, when the app starts, the `main` thread shows the menu while `AutoBackup-Thread` saves backups in the background.

---

## 2. Multiprogramming vs Multithreading vs Concurrency
- **Multiprogramming:** The CPU switches between *different programs/processes* (for example, running Chrome, VS Code, and CareerNest at the same time on Windows) so the CPU does not sit idle.
- **Multithreading:** A *single program* splits its work into multiple threads running inside the same process (for example, CareerNest running the menu thread + `AutoBackup-Thread` + report worker threads).
- **Concurrency:** Managing multiple tasks whose execution overlaps in time. Even on a 1-core CPU, the scheduler switches quickly between tasks so both make progress.

---

## 3. Sequential vs Concurrent Execution
- **Sequential execution:** Tasks run one after another in a single line. Task B starts only after Task A finishes.
  - *In CareerNest:* Choice **15** first calls `seqStats.run()` and then `seqEligibility.run()` directly. Both run on the `main` thread, so total time = Task 1 time + Task 2 time.
- **Concurrent execution:** Multiple tasks are started together and overlap in time.
  - *In CareerNest:* Choice **15** next calls `conStats.start()` and `conEligibilityThread.start()`. Both run at the same time on separate worker threads, reducing total wait time.

---

## 4. Concurrency vs Parallelism
- **Concurrency (structure / dealing with multiple tasks):** Multiple tasks are in progress during the same time period (switching back and forth on one CPU core, or across cores).
- **Parallelism (execution / doing multiple tasks at the exact same instant):** Two or more CPU cores literally execute two threads at the same clock cycle.
- *Simple example:* One cook chopping onions while soup boils is **concurrency**; two cooks chopping two vegetables at the exact same instant is **parallelism**. When CareerNest runs `PlacementStats-Worker` and `Eligibility-Worker` on a multi-core CPU, they can execute in parallel.

---

## 5. `Thread` vs `Runnable`
Java gives two ways to define a thread's work:
1. **Extending `Thread`:**
   - Used in [BackupWorker.java](src/main/java/BackupWorker.java) and [PlacementStatsTask.java](src/main/java/PlacementStatsTask.java) (`class PlacementStatsTask extends Thread`).
   - Simple, but since Java does not allow multiple class inheritance, the class cannot extend any other class.
2. **Implementing `Runnable`:**
   - Used in [EligibilityReportTask.java](src/main/java/EligibilityReportTask.java) (`class EligibilityReportTask implements Runnable`).
   - Passed to `new Thread(task, "Eligibility-Worker")` in [ConcurrencyReportService.java](src/main/java/ConcurrencyReportService.java).
   - Preferred in OOP because the task is separate from the thread runner and the class can still extend another class.

---

## 6. `start()` vs `run()`
- **`start()`:** Tells the JVM to create a **new thread** and automatically invoke `run()` inside that new thread.
- **`run()`:** Just a normal method call! Calling `task.run()` directly runs the code on the **current (`main`) thread** sequentially—no new thread is created.
- *Where to see it:* Look at Choice **15** in [ConcurrencyReportService.java](src/main/java/ConcurrencyReportService.java), which prints `Thread.currentThread().getName()` for both `run()` (shows `main`) and `start()` (shows `PlacementStats-Worker` and `Eligibility-Worker`).

---

## 7. `sleep()`, `join()`, and `interrupt()`
- **`Thread.sleep(ms)`:** Pauses the *current* thread for a given time without wasting CPU.
  - *In CareerNest:* [BackupWorker.java](src/main/java/BackupWorker.java) sleeps 15 seconds between snapshots so the main menu stays responsive.
- **`thread.join()`:** Makes the calling thread (`main`) **wait** until the worker thread finishes before moving on.
  - *In CareerNest:* [ConcurrencyReportService.java](src/main/java/ConcurrencyReportService.java) calls `conStats.join()` and `conEligibilityThread.join()` so the combined report prints only after both workers complete.
- **`thread.interrupt()`:** Politely asks a thread to stop. If the thread is inside `sleep()`, Java throws `InterruptedException` so the thread can wake up and exit its loop safely.
  - *In CareerNest:* Choosing **0 (Exit)** or **16 -> 1 (Stop)** in [Main.java](src/main/java/Main.java) calls `backupWorker.interrupt()` and `backupWorker.join(2000)` to shut down the background thread cleanly.

---

## 8. Thread Safety (`synchronized`)
Because both `AutoBackup-Thread` and the `main` thread read/write files in `data/`, [FileStorage.java](src/main/java/FileStorage.java) marks `read()` and `write()` as `synchronized` so only one thread accesses a file at a time.
