package com.example.backend.service.impl;

import com.example.backend.dto.request.CreateCountryRequest;
import com.example.backend.dto.request.UpdateCountryRequest;
import com.example.backend.dto.response.CountryDto;
import com.example.backend.exception.NotFoundException;
import com.example.backend.model.Country;
import com.example.backend.repository.CountryRepository;
import com.example.backend.repository.ProjectRepository;
import com.example.backend.service.CountryService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CountryServiceImpl implements CountryService {
    private final CountryRepository countryRepo;
    private final ProjectRepository projectRepo;

    public CountryServiceImpl(CountryRepository countryRepo, ProjectRepository projectRepo) {
        this.countryRepo = countryRepo;
        this.projectRepo = projectRepo;
    }

    @Override
    @Transactional
    @CacheEvict(value = "countries", allEntries = true)
    public CountryDto createCountry(CreateCountryRequest req) {
        if (countryRepo.existsByName(req.name())) {
            throw new IllegalArgumentException("Country name already exists");
        }
        Country c = new Country(req.name());
        countryRepo.save(c);
        return new CountryDto(c.getId(), c.getName());
    }

    @Override
    @Transactional
    @CacheEvict(value = "countries", allEntries = true)
    public CountryDto updateCountry(Long id, UpdateCountryRequest req) {
        Country c = countryRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Country not found: " + id));
        if (!c.getName().equals(req.name()) && countryRepo.existsByName(req.name())) {
            throw new IllegalArgumentException("Country name already exists");
        }
        c.setName(req.name());
        countryRepo.save(c);
        return new CountryDto(c.getId(), c.getName());
    }

    @Override
    @Transactional
    @CacheEvict(value = "countries", allEntries = true)
    public void deleteCountry(Long id) {
        if (!countryRepo.existsById(id)) {
            throw new NotFoundException("Country not found: " + id);
        }
        if (projectRepo.existsByCountryId(id)) {
            throw new IllegalStateException("Cannot delete country with associated projects");
        }
        countryRepo.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public CountryDto getCountryById(Long id) {
        Country c = countryRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Country not found: " + id));
        return new CountryDto(c.getId(), c.getName());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable("countries")
    public List<CountryDto> listCountries() {
        return countryRepo.findAll().stream()
                .map(c -> new CountryDto(c.getId(), c.getName()))
                .toList();
    }
}