package com.example.SEO.SCRAPER.ANALYZER.dto;

import lombok.Data;

import java.util.List;

@Data
public class ScrapeRequest {
    private List<String> urls;
}
