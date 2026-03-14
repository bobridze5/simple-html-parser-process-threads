package com.alsaev.process;

import com.alsaev.utils.Timer;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

public class PetScraperTask implements Runnable {
    private final String link;
    private final Map<String, AtomicInteger> map;
    private final boolean showLogs;

    public PetScraperTask(String link, Map<String, AtomicInteger> map, boolean showLogs) {
        this.link = link;
        this.map = map;
        this.showLogs = showLogs;
    }

    @Override
    public void run() {
        Timer timer = new Timer();
        long pid = ProcessHandle.current().pid();
        String threadName = Thread.currentThread().getName();

        timer.start();

        try {
            Document product = Jsoup.connect(link).get();
            Elements elements = product.selectXpath("//td[contains(., 'Страна')]/following-sibling::td[@class='char_value']/span");

            if (!elements.isEmpty()) {
                String country = Objects.requireNonNull(elements.first()).ownText().strip();
                map.computeIfAbsent(country, k -> new AtomicInteger(0))
                        .incrementAndGet();
            }
        } catch (IOException e) {
            System.err.println("Ошибка при парсинге ссылки: " + link + " : " + e.getMessage());
        }

        timer.stop();
        if (showLogs) {
            String log = String.format("PID: %-6d | Поток: %-25s | Время: %8.3f сек | LINK: %s",
                    pid, threadName, timer.getDurationSec(), link);

            synchronized (System.out) {
                System.out.println(log);
            }
        }

    }
}
