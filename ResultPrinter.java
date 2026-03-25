public class ResultPrinter implements Runnable {

    private long oneThreadResult;
    private long fourThreadResult;
    private long threadPoolResult;

    public ResultPrinter(long oneThreadResult, long fourThreadResult, long threadPoolResult) {
        this.oneThreadResult = oneThreadResult;
        this.fourThreadResult = fourThreadResult;
        this.threadPoolResult = threadPoolResult;
    }

    public void run() {
        System.out.println();
        System.out.println("===== PDF COUNT RESULTS =====");
        System.out.println("Using 1 thread: " + oneThreadResult);
        System.out.println("Using 4 threads: " + fourThreadResult);
        System.out.println("Using thread pool: " + threadPoolResult);
    }
}