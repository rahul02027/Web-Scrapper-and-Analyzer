package com.example.SEO.SCRAPER.ANALYZER.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class PageFetcher {

    private final BlockingQueue<String> htmlQueue;

    @Async("fetcherExecutor")
    public CompletableFuture<Void> fetch(String url) {

        try {
            log.info("Fetching HTML at {}", url);
            String html = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (SpringBot SEO Analyzer)")
                    .timeout(5000)
                    .get()
                    .html();

            // put() blocks the thread if the queue is full (Backpressure)
            htmlQueue.put(html);

            log.debug("HTML at {}", url);

        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Thread interrupted while waiting to put HTML into queue at {}", url);
        }
        catch (Exception e) {
            log.error("Failed to fetch {}: {}", url, e.getMessage());
        }

        return CompletableFuture.completedFuture(null);
    }
}
