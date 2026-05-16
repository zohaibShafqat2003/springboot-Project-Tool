package com.example.backend.service;

import com.example.backend.dto.request.CreateCityRequest;

import com.example.backend.dto.request.UpdateCityRequest;
import com.example.backend.dto.response.CityDto;

import java.util.List;

public interface CityService {
    CityDto       createCity(CreateCityRequest req);
    CityDto       updateCity(Long id, UpdateCityRequest req);
    void          deleteCity(Long id);
    CityDto       getCityById(Long id);
    List<CityDto> listCities();
}
