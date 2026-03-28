package com.example.SEO.SCRAPER.ANALYZER.service;

import com.example.SEO.SCRAPER.ANALYZER.dto.AnalysisResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScraperOrchestrator {

    private final PageFetcher fetcher;
    private final SEOAnalyzer analyzer;
    private final BlockingQueue<String> queue;
    private final Executor analyzerExecutor;


    public CompletableFuture<List<AnalysisResult>> initiateScrape(List<String> urls) {

        long startTime = System.currentTimeMillis();
        log.info("Initiating scrape for {} targets", urls.size());

        List<CompletableFuture<Void>> fetchFutures = urls.stream()
                .map(fetcher::fetch).toList();


        List<CompletableFuture<AnalysisResult>> analysisFutures = new ArrayList<>();

        for(int i = 0; i < urls.size(); i++)
        {
            analysisFutures.add(CompletableFuture.supplyAsync(() -> {
                try{
                    return queue.take();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(e);
                }
            }, analyzerExecutor).thenCompose(html -> analyzer.analyze(html,"sourceurl",startTime))
            );
        }

        return CompletableFuture.allOf(analysisFutures.toArray(new CompletableFuture[0]))
                .thenApply(v -> analysisFutures.stream().map(CompletableFuture::join).collect(Collectors.toList()));

    }
}
