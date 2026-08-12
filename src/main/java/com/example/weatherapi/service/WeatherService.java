package com.example.weatherapi.service;

import com.example.weatherapi.dto.WeatherResponseDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.TimeUnit;

@Service
public class WeatherService {

    private final RestTemplate restTemplate;
    // Đảm bảo khai báo RedisTemplate<String, Object>
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    @Value("${weather.api.key}")
    private String apiKey;

    @Value("${weather.api.url}")
    private String apiUrl;

    @Value("${weather.cache.ttl}")
    private long cacheTtl;

    public WeatherService(RestTemplate restTemplate, RedisTemplate<String, Object> redisTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public WeatherResponseDto getWeatherByCity(String city) {
        String cacheKey = "weather:" + city.toLowerCase();

        // 1. Lấy dữ liệu từ Redis dưới dạng Object
        Object cachedObject = redisTemplate.opsForValue().get(cacheKey);
        if (cachedObject != null) {
            System.out.println("Fetch from Cache!");
            // Dùng ObjectMapper convert an toàn từ Object/LinkedHashMap về DTO
            return objectMapper.convertValue(cachedObject, WeatherResponseDto.class);
        }

        // 2. Nếu Cache Miss -> Gọi 3rd party API
        System.out.println("Fetch from Visual Crossing API!");
        String url = String.format("%s/%s?unitGroup=metric&key=%s&contentType=json", apiUrl, city, apiKey);

        try {
            String rawJson = restTemplate.getForObject(url, String.class);

            JsonNode root = objectMapper.readTree(rawJson);
            JsonNode current = root.path("currentConditions");

            WeatherResponseDto dto = new WeatherResponseDto(
                    root.path("address").asText(),
                    current.path("temp").asDouble(),
                    current.path("feelslike").asDouble(),
                    current.path("humidity").asDouble(),
                    current.path("conditions").asText(),
                    root.path("description").asText()
            );

            // 3. Lưu DTO Object vào Redis
            redisTemplate.opsForValue().set(cacheKey, dto, cacheTtl, TimeUnit.SECONDS);

            return dto;
        } catch (Exception e) {
            throw new RuntimeException("City not found or API error: " + e.getMessage());
        }
    }
}