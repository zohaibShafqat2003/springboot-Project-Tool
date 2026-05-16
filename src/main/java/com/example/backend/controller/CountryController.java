package com.example.backend.controller;

import com.example.backend.dto.request.CreateCountryRequest;
import com.example.backend.dto.request.UpdateCountryRequest;
import com.example.backend.dto.response.CountryDto;
import com.example.backend.service.CountryService;
import io.github.bucket4j.Bucket;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:5174", maxAge = 3600)
@RestController
@RequestMapping("/api/countries")
public class CountryController {
    private final CountryService countryService;
    private final Bucket bucket;

    public CountryController(CountryService countryService, Bucket rateLimitBucket) {
        this.countryService = countryService;
        this.bucket = rateLimitBucket;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CountryDto> create(@Valid @RequestBody CreateCountryRequest req) {
        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        CountryDto dto = countryService.createCountry(req);
        return ResponseEntity.status(201).body(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CountryDto> update(@PathVariable Long id, @Valid @RequestBody UpdateCountryRequest req) {
        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        CountryDto dto = countryService.updateCountry(id, req);
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        countryService.deleteCountry(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<CountryDto> getById(@PathVariable Long id) {
        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        CountryDto dto = countryService.getCountryById(id);
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<List<CountryDto>> list() {
        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        List<CountryDto> countries = countryService.listCountries();
        return ResponseEntity.ok(countries);
    }
}