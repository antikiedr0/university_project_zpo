package pl.zpo.library.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

// ustawienia jwt z application.properties
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, long expirationMinutes) {
}
