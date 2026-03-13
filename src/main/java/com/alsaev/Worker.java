package com.alsaev;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Worker {
    public static void main(String[] args) {
        PetType petType = PetType.valueOf(args[0]);
        int threads = Integer.parseInt(args[1]);

        String targetUrl = petType.getUrl();
        String label = petType.getLabel();

        Map<String, AtomicInteger> map = new ConcurrentHashMap<>();

        System.out.println("Получил вот это: \nURL:" + targetUrl + "  LABEL:" + label + "  threads: " + threads);
        try {
            Document document = Jsoup.connect(targetUrl)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(10000)
                    .get();
            List<String> links = document.select("div.item-title > a").eachAttr("abs:href");


            ExecutorService executorService = Executors.newFixedThreadPool(threads);


            for (String link : links) {
                executorService.submit(new ProductScraperTask(link, map));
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

//        map.entrySet().forEach(System.out::println);
        System.out.println(joiner);

    }
}
