package com.ph.phapp.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * Llamadas a generateContent con reintentos ante 429/503 (cuota o saturación).
 */
@Service
public class GeminiApiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiApiService.class);

    private final RestTemplate restTemplate;
    private final int maxAttempts;
    private final long initialBackoffMs;
    private final long maxBackoffMs;

    public GeminiApiService(
            RestTemplate restTemplate,
            @Value("${gemini.retry.max-attempts:5}") int maxAttempts,
            @Value("${gemini.retry.initial-backoff-ms:2000}") long initialBackoffMs,
            @Value("${gemini.retry.max-backoff-ms:60000}") long maxBackoffMs) {
        this.restTemplate = restTemplate;
        this.maxAttempts = Math.max(1, maxAttempts);
        this.initialBackoffMs = Math.max(100L, initialBackoffMs);
        this.maxBackoffMs = Math.max(this.initialBackoffMs, maxBackoffMs);
    }

    public String postGenerateContent(String url, HttpEntity<?> entity) {
        long backoff = initialBackoffMs;
        HttpStatusCodeException lastStatus = null;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return restTemplate.postForObject(url, entity, String.class);
            } catch (HttpStatusCodeException e) {
                lastStatus = e;
                int code = e.getStatusCode().value();
                if (isRetryableStatus(code) && attempt < maxAttempts) {
                    log.warn("Gemini HTTP {} intento {}/{} — esperando {} ms antes de reintentar",
                            code, attempt, maxAttempts, backoff);
                    sleepQuietly(backoff);
                    backoff = Math.min(backoff * 2, maxBackoffMs);
                } else {
                    throw e;
                }
            }
        }
        if (lastStatus != null) {
            throw lastStatus;
        }
        throw new IllegalStateException("Gemini: sin respuesta tras reintentos");
    }

    private static boolean isRetryableStatus(int code) {
        return code == 429 || code == 503;
    }

    private static void sleepQuietly(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RestClientException("Interrumpido durante backoff Gemini", e);
        }
    }
}
