import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {

    /*
     * Student 1: Your Name - your_email@example.com
     * Student 2: Partner Name - partner_email@example.com
     *
     * References:
     * 1) SE422 lecture notes and examples
     * 2) Bryant - Chapter 1
     * 3) Scott - Chapter 1, Chapter 10
     * 4) Maurice - Chapter 1, Chapter 2
     * 5) Tim - Chapter 2, Chapter 13
     * 6) Java IO API documentation
     */

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        File rootDirectory;

        while (true) {
            System.out.print("Enter path to an existing directory: ");
            String path = scanner.nextLine();

            rootDirectory = new File(path);

            if (rootDirectory.exists() && rootDirectory.isDirectory()) {
                break;
            }

            System.out.println("Invalid path. Please enter an existing directory.");
        }

        long result1 = countWithOneThread(rootDirectory);
        long result2 = countWithFourThreads(rootDirectory);
        long result3 = countWithThreadPool(rootDirectory);

        Thread printerThread = new Thread(new ResultPrinter(result1, result2, result3));
        printerThread.start();

        try {
            printerThread.join();
        } catch (Exception e) {
            System.out.println("Printer thread interrupted.");
        }

        scanner.close();
    }

    public static long countWithOneThread(File rootDirectory) {
        PdfCounterTask task = new PdfCounterTask(rootDirectory);

        Thread t = new Thread(task);
        t.start();

        try {
            t.join();
        } catch (Exception e) {
            System.out.println("Single thread interrupted.");
        }

        return task.getCount();
    }

    public static long countWithFourThreads(File rootDirectory) {
        File[] children = rootDirectory.listFiles();

        if (children == null || children.length == 0) {
            return 0;
        }

        List<File> group1 = new ArrayList<File>();
        List<File> group2 = new ArrayList<File>();
        List<File> group3 = new ArrayList<File>();
        List<File> group4 = new ArrayList<File>();

        for (int i = 0; i < children.length; i++) {
            if (i % 4 == 0) {
                group1.add(children[i]);
            } else if (i % 4 == 1) {
                group2.add(children[i]);
            } else if (i % 4 == 2) {
                group3.add(children[i]);
            } else {
                group4.add(children[i]);
            }
        }

        PdfCounterTask task1 = new PdfCounterTask(group1);
        PdfCounterTask task2 = new PdfCounterTask(group2);
        PdfCounterTask task3 = new PdfCounterTask(group3);
        PdfCounterTask task4 = new PdfCounterTask(group4);

        Thread t1 = new Thread(task1);
        Thread t2 = new Thread(task2);
        Thread t3 = new Thread(task3);
        Thread t4 = new Thread(task4);

        t1.start();
        t2.start();
        t3.start();
        t4.start();

        try {
            t1.join();
            t2.join();
            t3.join();
            t4.join();
        } catch (Exception e) {
            System.out.println("Four-thread counting interrupted.");
        }

        return task1.getCount() + task2.getCount() + task3.getCount() + task4.getCount();
    }

    public static long countWithThreadPool(File rootDirectory) {
        File[] children = rootDirectory.listFiles();

        if (children == null || children.length == 0) {
            return 0;
        }

        int availableCores = Runtime.getRuntime().availableProcessors();
        int poolSize = availableCores / 2;

        if (poolSize < 1) {
            poolSize = 1;
        }

        ExecutorService executor = Executors.newFixedThreadPool(poolSize);

        List<PdfCounterTask> tasks = new ArrayList<PdfCounterTask>();

        for (int i = 0; i < children.length; i++) {
            PdfCounterTask task = new PdfCounterTask(children[i]);
            tasks.add(task);
            executor.submit(task);
        }

        executor.shutdown();

        while (!executor.isTerminated()) {
        }

        long total = 0;

        for (int i = 0; i < tasks.size(); i++) {
            total += tasks.get(i).getCount();
        }

        return total;
    }
}