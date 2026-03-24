package com.example.SEO.SCRAPER.ANALYZER.service;

import com.example.SEO.SCRAPER.ANALYZER.dto.AnalysisResult;
import com.google.common.collect.ImmutableSet;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SEOAnalyzer {

    private static final Set<String> stopWords = ImmutableSet.of("the", "is", "at", "which", "on", "and", "a", "an", "to", "in", "of", "for", "with");

    @Async("analyzerExecutor")
    public CompletableFuture<AnalysisResult> analyze(String html , String url, long startTime) {
        log.info("Analyzing content from: {}", url);

        Document doc =  Jsoup.parse(html);

        String title = doc.title();

        //link analysis
        Elements links = doc.select("a[href]");
        int linksCount = links.size();
        int internalLinks = (int) links.stream()
                            .filter(link -> link.attr("href").startsWith("/") || link.attr("href")
                            .contains(url)).count();

        //Images missing alt tags
        List<String>missingAltTags = doc.select("img")
                                        .stream()
                                        .filter(img -> !img.hasAttr("alt") || img.attr("alt").isEmpty())
                                        .map(img -> img.attr("src"))
                                        .collect(Collectors.toList());

        //Keyword Density
        String text = doc.body().text();
        List<String>topKeyWords = extractTopKeywords(text);

        long duration = System.currentTimeMillis() - startTime;

        return CompletableFuture.completedFuture(new AnalysisResult(url,200,duration,title,text.split("\\s+").length,internalLinks,linksCount - internalLinks,missingAltTags,topKeyWords));
    }

    private List<String> extractTopKeywords(String text) {
        return Arrays.stream(text.split("\\W+"))
                .filter(word -> word.length() > 3)
                .filter(word -> !stopWords.contains(word))
                .collect(Collectors.groupingBy(w -> w, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

}
