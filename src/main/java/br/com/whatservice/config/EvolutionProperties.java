package br.com.whatservice.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.evolution")
public record EvolutionProperties(@NotBlank String baseUrl, @NotBlank String apiKey, @NotBlank String instance) {
}
