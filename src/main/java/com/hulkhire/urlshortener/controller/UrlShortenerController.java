package com.hulkhire.urlshortener.controller;

import com.hulkhire.urlshortener.dto.ShortenRequest;
import com.hulkhire.urlshortener.dto.ShortenResponse;
import com.hulkhire.urlshortener.entity.UrlMapping;
import com.hulkhire.urlshortener.service.UrlShortenerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.NoSuchElementException;

@RestController
public class UrlShortenerController {

    private final UrlShortenerService service;

    public UrlShortenerController(UrlShortenerService service) {
        this.service = service;
    }

    @PostMapping("/api/shorten")
    public ResponseEntity<ShortenResponse> shorten(@Valid @RequestBody ShortenRequest request) {
        UrlMapping mapping = service.shorten(request.getLongUrl());
        ShortenResponse response = new ShortenResponse(
                mapping.getShortCode(),
                service.buildShortUrl(mapping.getShortCode()),
                mapping.getOriginalUrl()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{shortCode:[A-Za-z0-9]{6}}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
        UrlMapping mapping = service.resolve(shortCode);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(mapping.getOriginalUrl()))
                .build();
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<String> handleNotFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }
}
