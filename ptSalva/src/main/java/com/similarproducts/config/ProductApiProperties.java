package com.similarproducts.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "product-api")
public record ProductApiProperties(String baseUrl, Duration connectTimeout, Duration readTimeout) {
}
