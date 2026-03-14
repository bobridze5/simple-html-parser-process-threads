package com.alsaev.process;

import com.alsaev.utils.Timer;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class PetProcessWorker {
    private final String label;
    private final String targetUrl;
    private final int threads;
    private final boolean showLogs;
    private final Map<String, AtomicInteger> results = new ConcurrentHashMap<>();

    public PetProcessWorker(String[] args) {
        this.label = args[0];
        this.targetUrl = args[1];
        this.threads = Integer.parseInt(args[2]);
        this.showLogs = Boolean.parseBoolean(args[3]);
    }

    public static void main(String[] args) {
        new PetProcessWorker(args).run();
    }

    public void run() {
        if (showLogs) {
            String log = String.format("PID: %d\nURL: %s\nLabel: %s\nThreads: %s\n", ProcessHandle.current().pid(), targetUrl, label, threads);
            synchronized (System.out) {
                System.out.println(log);
            }
        }

        try {
            List<String> links = fetchLinks();
            Timer timer = new Timer();
            timer.start();
            processLinks(links);
            timer.stop();
            printResults(links.size(), timer.getDurationSec());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void processLinks(List<String> links) {
        AtomicInteger threadCounter = new AtomicInteger(1);

        ExecutorService executor = Executors.newFixedThreadPool(
                threads,
                (r) -> new Thread(r, PetProcessWorker.class.getSimpleName() + "-" + label + "-" + threadCounter.getAndIncrement())
        );

        links.forEach(link -> {
            executor.submit(new PetScraperTask(link, results, showLogs));
        });

        waitFoComplete(executor);
    }

    private void waitFoComplete(ExecutorService executor) {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.MINUTES)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private List<String> fetchLinks() throws IOException {
        Document document = Jsoup.connect(targetUrl)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .timeout(5000)
                .get();

        return document.select("div.item-title > a").eachAttr("abs:href");
    }

    private void printResults(int linksCount, double duration) {
        StringBuilder sb = new StringBuilder();
        long pid = ProcessHandle.current().pid();

        sb.append("\n").append("=".repeat(40)).append("\n");
        sb.append(String.format("ИТОГИ ОБРАБОТКИ [%s]%n", label));
        sb.append("-".repeat(40)).append("\n");
        sb.append(String.format("%-20s : %d%n", "Process ID", pid));
        sb.append("-".repeat(40)).append("\n");

        results.forEach((country, count) ->
                sb.append(String.format("%-20s : %d%n", country, count.get()))
        );

        sb.append("-".repeat(40)).append("\n");
        sb.append(String.format("%-20s : %d%n", "Всего ссылок", linksCount));

        sb.append(String.format("%-20s : %.3f сек%n", "Время", duration));


        sb.append("=".repeat(40)).append("\n");

        System.out.println(sb);
    }
}
