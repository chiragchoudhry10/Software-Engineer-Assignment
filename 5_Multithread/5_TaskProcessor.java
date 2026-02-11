import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class TaskProcessor {

    public static void main(String[] args) {
        System.out.println("Starting Multithreaded Pipeline...");

        // Phase 1: Run A and B in parallel
        CompletableFuture<String> taskA = CompletableFuture.supplyAsync(() -> performTask("Task A", "Input_A"));
        CompletableFuture<String> taskB = CompletableFuture.supplyAsync(() -> performTask("Task B", "Input_B"));

        // Phase 2: After A & B finish, run C & D in parallel using results from A & B
        CompletableFuture<String> taskC = CompletableFuture.allOf(taskA, taskB)
                .thenApplyAsync(v -> {
                    String input = taskA.join() + " & " + taskB.join();
                    return performTask("Task C", input);
                });

        CompletableFuture<String> taskD = CompletableFuture.allOf(taskA, taskB)
                .thenApplyAsync(v -> {
                    String input = taskA.join() + " & " + taskB.join();
                    return performTask("Task D", input);
                });

        // Phase 3: Final processing Task F (combining results of C & D)
        CompletableFuture<String> taskF = CompletableFuture.allOf(taskC, taskD)
                .thenApplyAsync(v -> {
                    String input = taskC.join() + " | " + taskD.join();
                    return performTask("Task F", input);
                })
                // Robustness: Handle failures at any point in the chain
                .exceptionally(ex -> "Pipeline Failed: " + ex.getMessage());

        // Block and print result
        try {
            System.out.println("Final Result: " + taskF.get());
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
    }

    /**
     * Simulates a task with success/failure logic
     */
    private static String performTask(String name, String input) {
        System.out.println(name + " processing: [" + input + "] on thread " + Thread.currentThread().getName());
        
        // Simulate potential failure
        if (Math.random() < 0.1) { 
            throw new RuntimeException(name + " encountered a hardware error.");
        }

        try { 
            Thread.sleep(1000); // Simulate work
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return name + "_Result(" + input + ")";
    }
}