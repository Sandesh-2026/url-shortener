package com.hulkhire.urlshortener.service;

import com.hulkhire.urlshortener.entity.UrlMapping;
import com.hulkhire.urlshortener.repository.UrlMappingRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class UrlShortenerService {

    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int CODE_LENGTH = 6;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UrlMappingRepository repository;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public UrlShortenerService(UrlMappingRepository repository) {
        this.repository = repository;
    }

    /**
     * Returns an existing mapping if this URL was already shortened,
     * otherwise creates a new one with a unique short code.
     */
    public UrlMapping shorten(String longUrl) {
        Optional<UrlMapping> existing = repository.findByOriginalUrl(longUrl);
        if (existing.isPresent()) {
            return existing.get();
        }

        String code = generateUniqueCode();
        UrlMapping mapping = new UrlMapping(code, longUrl);
        return repository.save(mapping);
    }

    public UrlMapping resolve(String shortCode) {
        UrlMapping mapping = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new NoSuchElementException("No URL found for code: " + shortCode));
        mapping.setClickCount(mapping.getClickCount() + 1);
        return repository.save(mapping);
    }

    public String buildShortUrl(String shortCode) {
        return baseUrl + "/" + shortCode;
    }

    private String generateUniqueCode() {
        String code;
        do {
            code = randomCode();
        } while (repository.existsByShortCode(code));
        return code;
    }

    private String randomCode() {
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }
}
