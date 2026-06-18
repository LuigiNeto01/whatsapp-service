package br.com.whatservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;

@ConfigurationProperties(prefix = "app.bucket")
public record BucketProperties(Path dir) {
}
