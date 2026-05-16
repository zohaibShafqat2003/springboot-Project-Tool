package com.example.backend.service.impl;

import com.example.backend.dto.request.CreateCityRequest;
import com.example.backend.dto.request.UpdateCityRequest;
import com.example.backend.dto.response.CityDto;
import com.example.backend.exception.NotFoundException;
import com.example.backend.model.City;
import com.example.backend.model.Country;
import com.example.backend.repository.CityRepository;
import com.example.backend.repository.CountryRepository;
import com.example.backend.repository.ProjectRepository;
import com.example.backend.service.CityService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CityServiceImpl implements CityService {
    private final CityRepository cityRepo;
    private final CountryRepository countryRepo;
    private final ProjectRepository projectRepo;

    public CityServiceImpl(CityRepository cityRepo, CountryRepository countryRepo, ProjectRepository projectRepo) {
        this.cityRepo = cityRepo;
        this.countryRepo = countryRepo;
        this.projectRepo = projectRepo;
    }

    @Override
    @Transactional
    @CacheEvict(value = "cities", allEntries = true)
    public CityDto createCity(CreateCityRequest req) {
        if (cityRepo.existsByName(req.name())) {
            throw new IllegalArgumentException("City name already exists");
        }
        Country country = countryRepo.findById(req.countryId())
                .orElseThrow(() -> new NotFoundException("Country not found: " + req.countryId()));
        City c = new City(req.name(), country);
        cityRepo.save(c);
        return new CityDto(c.getId(), c.getName(), c.getCountry().getId(), c.getCountry().getName());
    }

    @Override
    @Transactional
    @CacheEvict(value = "cities", allEntries = true)
    public CityDto updateCity(Long id, UpdateCityRequest req) {
        City c = cityRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("City not found: " + id));
        if (!c.getName().equals(req.name()) && cityRepo.existsByName(req.name())) {
            throw new IllegalArgumentException("City name already exists");
        }
        c.setName(req.name());
        Country country = countryRepo.findById(req.countryId())
                .orElseThrow(() -> new NotFoundException("Country not found: " + req.countryId()));
        c.setCountry(country);
        cityRepo.save(c);
        return new CityDto(c.getId(), c.getName(), c.getCountry().getId(), c.getCountry().getName());
    }

    @Override
    @Transactional
    @CacheEvict(value = "cities", allEntries = true)
    public void deleteCity(Long id) {
        if (!cityRepo.existsById(id)) {
            throw new NotFoundException("City not found: " + id);
        }
        if (projectRepo.existsByCityId(id)) {
            throw new IllegalStateException("Cannot delete city with associated projects");
        }
        cityRepo.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public CityDto getCityById(Long id) {
        City c = cityRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("City not found: " + id));
        return new CityDto(c.getId(), c.getName(), c.getCountry().getId(), c.getCountry().getName());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable("cities")
    public List<CityDto> listCities() {
        return cityRepo.findAll().stream()
                .map(c -> new CityDto(c.getId(), c.getName(), c.getCountry().getId(), c.getCountry().getName()))
                .toList();
    }
}