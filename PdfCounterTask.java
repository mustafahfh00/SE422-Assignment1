import java.io.File;
import java.util.List;

public class PdfCounterTask implements Runnable {

    private File file;
    private List<File> files;
    private long count;

    public PdfCounterTask(File file) {
        this.file = file;
    }

    public PdfCounterTask(List<File> files) {
        this.files = files;
    }

    public void run() {
        count = 0;

        if (file != null) {
            count = countPdfFiles(file);
        } else if (files != null) {
            for (int i = 0; i < files.size(); i++) {
                count += countPdfFiles(files.get(i));
            }
        }
    }

    public long getCount() {
        return count;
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