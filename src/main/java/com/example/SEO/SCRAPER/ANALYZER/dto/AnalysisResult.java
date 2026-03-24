package com.example.SEO.SCRAPER.ANALYZER.dto;

import java.util.List;

public record AnalysisResult(String url,
                             int statusCode,
                             long loadTimeMs,
                             String pageTitle,
                             int wordCount,
                             int internalLinks,
                             int externalLinks,
                             List<String> missingAltTags,
                             List<String> topKeywords) {
}
