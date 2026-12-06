package com.gymchat.bootstrap.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** Límites por usuario de {@code gymchat.rate-limits.*} (R-13). */
@ConfigurationProperties("gymchat.rate-limits")
public record RateLimitProperties(
    @DefaultValue("30") int sendMessagePerMinute,
    @DefaultValue("20") int uploadAttachmentPerHour,
    @DefaultValue("10") int reportPerHour) {}
