// Mustafa Haitham - mh22197@auid.edu.krd
// Muhannad Hayder - mh22242@auis.edu.krd
import java.io.File;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {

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

        scanner.close();
    }

    public static long countWithOneThread(File rootDirectory) {
        PdfCounterTask task = new PdfCounterTask(rootDirectory);

        Thread t = new Thread(task);
        t.start();

        while (!task.isDone()) {
            try {
                Thread.sleep(10);
            } catch (Exception e) {
                System.out.println("Single thread interrupted.");
            }
        }

        return task.getCount();
    }

    public static long countWithFourThreads(File rootDirectory) {
        File[] children = rootDirectory.listFiles();

        if (children == null || children.length == 0) {
            return 0;
        }

        File[] group1 = new File[children.length];
        File[] group2 = new File[children.length];
        File[] group3 = new File[children.length];
        File[] group4 = new File[children.length];

        int c1 = 0;
        int c2 = 0;
        int c3 = 0;
        int c4 = 0;

        for (int i = 0; i < children.length; i++) {
            if (i % 4 == 0) {
                group1[c1] = children[i];
                c1++;
            } else if (i % 4 == 1) {
                group2[c2] = children[i];
                c2++;
            } else if (i % 4 == 2) {
                group3[c3] = children[i];
                c3++;
            } else {
                group4[c4] = children[i];
                c4++;
            }
        }

        File[] g1 = new File[c1];
        File[] g2 = new File[c2];
        File[] g3 = new File[c3];
        File[] g4 = new File[c4];

        for (int i = 0; i < c1; i++) {
            g1[i] = group1[i];
        }
        for (int i = 0; i < c2; i++) {
            g2[i] = group2[i];
        }
        for (int i = 0; i < c3; i++) {
            g3[i] = group3[i];
        }
        for (int i = 0; i < c4; i++) {
            g4[i] = group4[i];
        }

        PdfCounterTask task1 = new PdfCounterTask(g1);
        PdfCounterTask task2 = new PdfCounterTask(g2);
        PdfCounterTask task3 = new PdfCounterTask(g3);
        PdfCounterTask task4 = new PdfCounterTask(g4);

        Thread t1 = new Thread(task1);
        Thread t2 = new Thread(task2);
        Thread t3 = new Thread(task3);
        Thread t4 = new Thread(task4);

        t1.start();
        t2.start();
        t3.start();
        t4.start();

        while (!task1.isDone() || !task2.isDone() || !task3.isDone() || !task4.isDone()) {
            try {
                Thread.sleep(10);
            } catch (Exception e) {
                System.out.println("Four-thread counting interrupted.");
            }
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

        PdfCounterTask[] tasks = new PdfCounterTask[children.length];

        for (int i = 0; i < children.length; i++) {
            tasks[i] = new PdfCounterTask(children[i]);
            executor.submit(tasks[i]);
        }

        executor.shutdown();

        while (!executor.isTerminated()) {
            try {
                Thread.sleep(10);
            } catch (Exception e) {
                System.out.println("Thread pool interrupted.");
            }
        }

        long total = 0;

        for (int i = 0; i < tasks.length; i++) {
            total += tasks[i].getCount();
        }

        return total;
    }
}
