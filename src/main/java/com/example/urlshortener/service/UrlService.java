package com.example.urlshortener.service;

import com.example.urlshortener.dto.CreateUrlRequest;
import com.example.urlshortener.dto.UrlResponse;
import com.example.urlshortener.model.ClickEvent;
import com.example.urlshortener.model.ShortUrl;
import com.example.urlshortener.repository.ClickEventRepository;
import com.example.urlshortener.repository.ShortUrlRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class UrlService {
    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ShortUrlRepository urlRepository;
    private final ClickEventRepository clickRepository;

    @Value("${app.base-url}")
    private String baseUrl;

    public UrlService(ShortUrlRepository urlRepository, ClickEventRepository clickRepository) {
        this.urlRepository = urlRepository;
        this.clickRepository = clickRepository;
    }

    @Transactional
    public UrlResponse create(CreateUrlRequest request) {
        String normalized = normalizeAndValidate(request.getOriginalUrl());
        if (request.getExpiresAt() != null && !request.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Expiry date must be in the future.");
        }

        ShortUrl entity = new ShortUrl();
        entity.setOriginalUrl(normalized);
        entity.setExpiresAt(request.getExpiresAt());

        String code;
        do {
            code = generateCode(8);
        } while (urlRepository.existsByShortCode(code));

        entity.setShortCode(code);
        ShortUrl saved = urlRepository.save(entity);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<UrlResponse> list() {
        return urlRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public String recordClickAndGetDestination(String code, String referrer, String userAgent, String ip) {
        ShortUrl url = urlRepository.findByShortCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Short link not found."));

        if (!url.isActive()) throw new IllegalArgumentException("This short link is disabled.");
        if (url.getExpiresAt() != null && url.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("This short link has expired.");
        }

        clickRepository.save(new ClickEvent(url, safe(referrer, 1000), safe(userAgent, 500), safe(ip, 64)));
        return url.getOriginalUrl();
    }

    @Transactional(readOnly = true)
    public Object analytics(String code) {
        ShortUrl url = urlRepository.findByShortCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Short link not found."));
        long count = clickRepository.countByShortUrl_Id(url.getId());
        List<ClickEvent> events = clickRepository.findRecentByUrlId(url.getId()).stream().limit(50).toList();
        return new AnalyticsResponse(toResponse(url), count, events.stream().map(e ->
                new ClickResponse(e.getClickedAt(), e.getReferrer(), e.getUserAgent(), e.getIpAddress())
        ).toList());
    }

    private UrlResponse toResponse(ShortUrl url) {
        return new UrlResponse(url.getId(), url.getOriginalUrl(), url.getShortCode(),
                baseUrl.replaceAll("/+$", "") + "/" + url.getShortCode(),
                url.getCreatedAt(), url.getExpiresAt(), url.isActive(),
                clickRepository.countByShortUrl_Id(url.getId()));
    }

    private String normalizeAndValidate(String raw) {
        try {
            URI uri = URI.create(raw.trim());
            String scheme = uri.getScheme();
            if (uri.getHost() == null || scheme == null ||
                    !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {
                throw new IllegalArgumentException("Enter a valid http or https URL.");
            }
            return uri.toString();
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Enter a valid http or https URL.");
        }
    }

    private String generateCode(int length) {
        StringBuilder result = new StringBuilder(length);
        for (int i = 0; i < length; i++) result.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        return result.toString();
    }

    private String safe(String value, int max) {
        if (value == null) return null;
        return value.length() <= max ? value : value.substring(0, max);
    }

    public record AnalyticsResponse(UrlResponse url, long totalClicks, List<ClickResponse> recentClicks) {}
    public record ClickResponse(LocalDateTime clickedAt, String referrer, String userAgent, String ipAddress) {}
}
