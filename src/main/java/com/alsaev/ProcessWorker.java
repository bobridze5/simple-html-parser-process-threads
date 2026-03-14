package com.alsaev;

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

public class ProcessWorker {
    public static void main(String[] args) {
        String label = args[0];
        String targetUrl = args[1];
        int threads = Integer.parseInt(args[2]);
        boolean showLogs = Boolean.parseBoolean(args[3]);

        Map<String, AtomicInteger> map = new ConcurrentHashMap<>();

        if (showLogs) {
            System.out.println("Данные: \nURL:" + targetUrl + "  LABEL:" + label + "  threads: " + threads);
        }

        try {
            Document document = Jsoup.connect(targetUrl)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(10000)
                    .get();
            List<String> links = document.select("div.item-title > a").eachAttr("abs:href");
            int total = links.size();
            AtomicInteger processedCount = new AtomicInteger(0);

            AtomicInteger count = new AtomicInteger(1);
            ExecutorService executorService = Executors.newFixedThreadPool(
                    threads,
                    (r) -> new Thread(r, label + "-" + count.getAndIncrement())
            );


            for (String link : links) {
                executorService.submit(new ProductScraperTask(link, map, total, processedCount));
            }

            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(5, TimeUnit.MINUTES)) {
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        StringJoiner joiner = new StringJoiner("\n");
        joiner.add("LABEL: " + label);
        map.forEach((k, v) -> joiner.add(k + "=" + v));

        System.out.println(joiner);

    }
}
