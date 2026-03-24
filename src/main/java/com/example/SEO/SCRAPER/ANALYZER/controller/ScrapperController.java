package com.example.SEO.SCRAPER.ANALYZER.controller;

import com.example.SEO.SCRAPER.ANALYZER.dto.AnalysisResult;
import com.example.SEO.SCRAPER.ANALYZER.dto.ScrapeRequest;
import com.example.SEO.SCRAPER.ANALYZER.service.ScraperOrchestrator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/scraper")
@RequiredArgsConstructor
public class ScrapperController {

    private final ScraperOrchestrator orchestrator;

    @PostMapping("/analyze")
    public CompletableFuture<ResponseEntity<List<AnalysisResult>>> analyzeUrls(@RequestBody ScrapeRequest request){
        return orchestrator.initiateScrape(request.getUrls())
                .thenApply(ResponseEntity::ok);
    }
}
