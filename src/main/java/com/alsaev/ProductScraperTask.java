package com.alsaev;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class ProductScraperTask implements Runnable {
    private final String link;
    private final Map<String, AtomicInteger> map;
    private final int total;
    private final AtomicInteger processedCount;

    public ProductScraperTask(String link, Map<String, AtomicInteger> map, int total, AtomicInteger processedCount) {
        this.link = link;
        this.map = map;
        this.total = total;
        this.processedCount = processedCount;
    }

    @Override
    public void run() {

        long pid = ProcessHandle.current().pid();
//        long threadId = Thread.currentThread().getId();
        String threadName = Thread.currentThread().getName();

        try {
            Document product = Jsoup.connect(link).get(); // получаем страницу продукта
            Elements elements = product.selectXpath("//td[contains(., 'Страна')]/following-sibling::td[@class='char_value']/span");

            if (!elements.isEmpty()) {
                String country = elements.first().ownText().strip();
                map.computeIfAbsent(country, k -> new AtomicInteger(0))
                        .incrementAndGet();
            }

            System.out.println("PID: " + pid + " | Поток: " + threadName + " | LINK: " + link);

        } catch (IOException e) {
            System.err.println("Ошибка при парсинге ссылки: " + link + " : " + e.getMessage());
        }
    }
}
