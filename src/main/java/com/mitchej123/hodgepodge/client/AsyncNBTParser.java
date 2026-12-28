package com.mitchej123.hodgepodge.client;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AsyncNBTParser {

    private static final Logger LOGGER = LogManager.getLogger("HodgepodgeAsyncNBT");

    private static volatile ExecutorService executor;

    private static final ThreadFactory THREAD_FACTORY = new ThreadFactory() {

        private final AtomicInteger count = new AtomicInteger(0);

        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "Hodgepodge-AsyncNBT-" + count.getAndIncrement());
            t.setDaemon(true);
            return t;
        }
    };

    public static void submit(Runnable task) {
        ExecutorService exec = executor;
        if (exec == null) {
            synchronized (AsyncNBTParser.class) {
                exec = executor;
                if (exec == null) {
                    exec = Executors.newSingleThreadExecutor(THREAD_FACTORY);
                    executor = exec;
                }
            }
        }
        try {
            // submit() captures task failures in the returned Future, which nobody reads;
            // log them here so a failed batch is visible instead of silently dropped.
            exec.submit(() -> {
                try {
                    task.run();
                } catch (Throwable t) {
                    LOGGER.error("Async NBT parsing task failed; its batch was dropped", t);
                }
            });
        } catch (RejectedExecutionException e) {
            LOGGER.warn("Async NBT parsing task rejected (parser shut down); its batch was dropped", e);
        }
    }

    public static void shutdown() {
        if (executor != null) {
            synchronized (AsyncNBTParser.class) {
                if (executor != null) {
                    executor.shutdownNow();
                    executor = null;
                }
            }
        }
    }
}
