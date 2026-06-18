package br.com.whatservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.s3")
public record S3Properties(
        String bucket,
        String prefix,
        String region,
        String endpoint,
        String accessKey,
        String secretKey
) {
    public boolean enabled() {
        return bucket != null && !bucket.isBlank();
    }

    public String normalizedPrefix() {
        return prefix == null || prefix.isBlank() ? "" : prefix.replaceAll("/+$", "") + "/";
    }
}
