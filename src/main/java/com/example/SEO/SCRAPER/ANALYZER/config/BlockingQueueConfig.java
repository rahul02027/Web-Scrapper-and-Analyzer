package com.example.SEO.SCRAPER.ANALYZER.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Configuration
public class BlockingQueueConfig {

    @Bean
    public BlockingQueue<String> htmlQueue() {
        return new LinkedBlockingQueue<>(100);
    }

}
