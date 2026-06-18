package br.com.whatservice.domain.mensagem;

import br.com.whatservice.common.ApiException;
import br.com.whatservice.common.ErrorCode;
import br.com.whatservice.config.RateLimitProperties;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class EnvioRateLimiter {
    private final RateLimitProperties properties;
    private final Map<Long, Window> windows = new ConcurrentHashMap<>();

    public EnvioRateLimiter(RateLimitProperties properties) {
        this.properties = properties;
    }

    public void check(Long usuarioId) {
        if (!properties.enabled()) {
            return;
        }
        var now = Instant.now();
        var window = windows.compute(usuarioId, (id, current) -> {
            if (current == null || now.isAfter(current.startedAt.plusSeconds(60))) {
                return new Window(now, 1);
            }
            return new Window(current.startedAt, current.count + 1);
        });
        if (window.count > properties.sendPerMinute()) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, ErrorCode.ERROR_RATE_LIMIT_001);
        }
    }

    private record Window(Instant startedAt, int count) {
    }
}
