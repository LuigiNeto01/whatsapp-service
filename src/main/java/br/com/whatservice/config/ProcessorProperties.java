package br.com.whatservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.processor")
public record ProcessorProperties(Duration delay, Duration processingTimeout, Duration errorRetryDelay) {
}
