package com.miranda.probe.sqspoller.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
public class PollWorker {

    // Only 4 concurrent polls allowed
    //private final Semaphore semaphore = new Semaphore(10);

    private final ThreadPoolTaskExecutor threadPoolA;
    private final ThreadPoolTaskExecutor workerPool;

    // Inject via constructor
    public PollWorker(ThreadPoolTaskExecutor threadPoolA, ThreadPoolTaskExecutor workerPool) {
        this.threadPoolA = threadPoolA;
        this.workerPool = workerPool;
    }

    public void pollAsync(int workerId) {
        threadPoolA.execute(() -> {
            try {
                poll(workerId);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    private void poll(int workerId) throws InterruptedException {
        // semaphore.acquire(); // BLOCK if 4 tasks already running
        try {
            String pollerThread = Thread.currentThread().getName();
            System.out.printf("[%s] Worker-%d on %s%n",
                    LocalTime.now(), workerId, pollerThread);
            
            // Spawn 10 sub-workers for each poll
            java.util.concurrent.CompletableFuture[] futures = java.util.stream.IntStream.rangeClosed(1, 10)
                .mapToObj(subWorkerId -> java.util.concurrent.CompletableFuture.runAsync(() -> {
                    try {
                        System.out.printf("[%s] Worker-%d-SubWorker-%d on %s (workerPool) at poller thread %s%n",
                                LocalTime.now(), workerId, subWorkerId, Thread.currentThread().getName(), pollerThread);
                        Thread.sleep(100); // Sub-worker task
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }, workerPool.getThreadPoolExecutor()))
                .toArray(java.util.concurrent.CompletableFuture[]::new);
            
            // Optional: Wait for all sub-workers to complete
            // java.util.concurrent.CompletableFuture.allOf(futures).join();
            
          Thread.sleep(1000);
        } finally {
            // semaphore.release();
        }
    }
}
