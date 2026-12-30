
package lms.ui;

import lms.service.LibraryController;

import javax.swing.SwingWorker;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class ImportWorker extends SwingWorker<Integer, Integer> {

    private static final String[][] BOOKS = {
            {"Design Patterns", "Erich Gamma"},
            {"The Pragmatic Programmer", "Andrew Hunt"},
            {"Code Complete", "Steve McConnell"},
            {"Java Concurrency in Practice", "Brian Goetz"},
            {"Domain-Driven Design", "Eric Evans"},
            {"Clean Architecture", "Robert C. Martin"},
            {"Head First Design Patterns", "Eric Freeman"},
            {"Algorithms", "Robert Sedgewick"},
            {"Operating System Concepts", "Abraham Silberschatz"},
            {"Database System Concepts", "Abraham Silberschatz"}
    };

    private final LibraryController controller;
    private final Consumer<Integer> onProgress;
    private final Consumer<Integer> onComplete;
    private final Consumer<Throwable> onError;

    public ImportWorker(
            LibraryController controller,
            Consumer<Integer> onProgress,
            Consumer<Integer> onComplete,
            Consumer<Throwable> onError) {

        this.controller = controller;
        this.onProgress = onProgress;
        this.onComplete = onComplete;
        this.onError = onError;
    }

    @Override
    protected Integer doInBackground() throws Exception {

        int added = 0;

        for (int i = 0; i < BOOKS.length; i++) {

            String id = String.format("I%03d", i + 1);

            boolean exists = controller.getItems()
                    .stream()
                    .anyMatch(item ->
                            item.getId().equals(id));

            if (!exists) {

                controller.addItem(
                        "Book",
                        id,
                        BOOKS[i][0],
                        BOOKS[i][1]);

                added++;
            }

            Thread.sleep(400);

            publish((i + 1) * 100 / BOOKS.length);
        }

        return added;
    }

    @Override
    protected void process(List<Integer> chunks) {

        if (!chunks.isEmpty()) {
            onProgress.accept(
                    chunks.get(chunks.size() - 1));
        }
    }

    @Override
    protected void done() {

        try {
            onComplete.accept(get());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            onError.accept(e);

        } catch (ExecutionException e) {
            onError.accept(e.getCause());
        }
    }
}
