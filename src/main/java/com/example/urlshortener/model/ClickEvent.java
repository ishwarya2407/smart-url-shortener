package com.example.urlshortener.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "click_events", indexes = {
        @Index(name = "idx_click_url_id", columnList = "shortUrl_id"),
        @Index(name = "idx_click_time", columnList = "clickedAt")
})
public class ClickEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shortUrl_id", nullable = false)
    private ShortUrl shortUrl;

    @Column(nullable = false)
    private LocalDateTime clickedAt;

    @Column(length = 1000)
    private String referrer;

    @Column(length = 500)
    private String userAgent;

    @Column(length = 64)
    private String ipAddress;

    public ClickEvent() {}

    public ClickEvent(ShortUrl shortUrl, String referrer, String userAgent, String ipAddress) {
        this.shortUrl = shortUrl;
        this.referrer = referrer;
        this.userAgent = userAgent;
        this.ipAddress = ipAddress;
        this.clickedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public ShortUrl getShortUrl() { return shortUrl; }
    public LocalDateTime getClickedAt() { return clickedAt; }
    public String getReferrer() { return referrer; }
    public String getUserAgent() { return userAgent; }
    public String getIpAddress() { return ipAddress; }
}
