// controller/WeatherController.java
package com.example.weatherapi.controller;

import com.example.weatherapi.dto.WeatherResponseDto;
import com.example.weatherapi.service.WeatherService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/weather")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping("/{city}")
    public ResponseEntity<WeatherResponseDto> getWeather(@PathVariable String city) {
        WeatherResponseDto response = weatherService.getWeatherByCity(city);
        return ResponseEntity.ok(response);
    }
}