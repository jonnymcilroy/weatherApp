package com.example.weatherapp.service;

import com.example.weatherapp.exception.WeatherDataException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.retry.annotation.Retryable;

@Service
@EnableRetry
public class WeatherService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${openweatherapp.api.key}")
    private String apiKey;

    public WeatherService(RestTemplateBuilder builder, ObjectMapper objectMapper) {
        this.restTemplate = builder
                .connectTimeout(java.time.Duration.ofSeconds(5))
                .readTimeout(java.time.Duration.ofSeconds(10))
                .build();
        this.objectMapper = objectMapper;
    }

    @Retryable(
            retryFor = {WeatherDataException.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000)
    )


    public JsonNode getWeather(double latitude, double longitude) {
        String weatherUrl = String.format(
                "http://api.oprnweathermap.org/data/2.5/weather?lat=%f&log=%f&appid=%s",
                latitude, longitude, apiKey
        );
        try {
            String weatherResponse = restTemplate.getForObject(weatherUrl, String.class);
            return objectMapper.readTree(weatherResponse);
        } catch (Exception e) {
            throw new WeatherDataException("Error fetching weather data", e);
        }
    }
}
