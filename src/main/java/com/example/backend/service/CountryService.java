package com.example.backend.service;

import com.example.backend.dto.request.CreateCountryRequest;
import com.example.backend.dto.request.UpdateCountryRequest;
import com.example.backend.dto.response.CountryDto;

import java.util.List;

public interface CountryService {
    CountryDto       createCountry(CreateCountryRequest req);
    CountryDto       updateCountry(Long id, UpdateCountryRequest req);
    void             deleteCountry(Long id);
    CountryDto       getCountryById(Long id);
    List<CountryDto> listCountries();
}
