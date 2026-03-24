package com.example.SEO.SCRAPER.ANALYZER.service;

import com.example.SEO.SCRAPER.ANALYZER.dto.AnalysisResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScraperOrchestrator {

    private final PageFetcher fetcher;
    private final SEOAnalyzer analyzer;
    private final BlockingQueue<String> queue;


    public CompletableFuture<List<AnalysisResult>> initiateScrape(List<String> urls) {

        long startTime = System.currentTimeMillis();
        log.info("Initiating scrape for {} targets", urls.size());

        // 1. Fire off all Fetcher tasks
        List<CompletableFuture<Void>> fetchFutures = urls.stream().map(fetcher::fetch).toList();

        // 2. Create a "Combined Future" that waits for all downloads to finish
        CompletableFuture<Void> allFetchesDone = CompletableFuture.allOf(fetchFutures.toArray(new CompletableFuture[0]));

        return allFetchesDone.thenApply(
                v ->  {
                    log.info("Network phase complete. Starting analysis phase...");

                    List<CompletableFuture<AnalysisResult>> analysisFutures = new ArrayList<>();

                    // 3. Drain the queue and trigger Analyzers
                    while(allFetchesDone.isDone() && !queue.isEmpty()) {

                        String html = queue.poll();

                        if(html != null) {
                            // We pass the start time to calculate total latency per page
                            analysisFutures.add(analyzer.analyze(html,"sourceUrl" , startTime));
                        } else if (allFetchesDone.isDone() && queue.isEmpty()) {
                            break;
                        }
                    }
                    return analysisFutures.stream().map(CompletableFuture::join).collect(Collectors.toList());
                }
        );
    }
}
