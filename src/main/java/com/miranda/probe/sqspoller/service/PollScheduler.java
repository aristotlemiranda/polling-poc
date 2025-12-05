package com.miranda.probe.sqspoller.service;

import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ThreadFactory;

@Service
public class PollScheduler {

    private final PollWorker pollWorker;
    private final ThreadPoolTaskExecutor threadPoolA;
    private final ScheduledExecutorService scheduler;

    public PollScheduler(PollWorker pollWorker, ThreadPoolTaskExecutor threadPoolA) {
        this.pollWorker = pollWorker;
        this.threadPoolA = threadPoolA;
        ThreadFactory factory = r -> new Thread(r, "poll-scheduler");
        this.scheduler = Executors.newSingleThreadScheduledExecutor(factory);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void startScheduling() {
        scheduler.scheduleAtFixedRate(() -> 
            java.util.stream.IntStream.rangeClosed(1, 10)
                .forEach(pollWorker::pollAsync)
        , 0, 1, TimeUnit.MILLISECONDS);
    }
}
