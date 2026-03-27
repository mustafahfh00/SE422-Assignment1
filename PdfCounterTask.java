import java.io.File;

public class PdfCounterTask implements Runnable {

    private File file;
    private long count;

    private boolean done;
    private Object doneLock = new Object();

    public PdfCounterTask(File file) {
        this.file = file;
        this.done = false;
    }
    
    private File[] files;

    public PdfCounterTask(File[] files) {
        this.files = files;
    }

    public void run() {
        count = 0;

        if (file != null) {
            count = countPdfFiles(file);
        } else if (files != null) {
        	for (int i = 0; i < files.length; i++) {
        	    count += countPdfFiles(files[i]);
        	}
        }

        synchronized (doneLock) {
            done = true;
        }
    }

    public long getCount() {
        return count;
    }

    public boolean isDone() {
        synchronized (doneLock) {
            return done;
        }
    }

    private long countPdfFiles(File current) {
        if (current == null || !current.exists()) {
            return 0;
        }

        if (current.isFile()) {
            String name = current.getName().toLowerCase();
            if (name.endsWith(".pdf")) {
                return 1;
            }
            return 0;
        }

        long total = 0;
        File[] children = current.listFiles();

        if (children == null) {
            return 0;
        }

        for (int i = 0; i < children.length; i++) {
            total += countPdfFiles(children[i]);
        }

        return total;
    }
}
