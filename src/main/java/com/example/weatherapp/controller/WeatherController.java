package com.example.weatherapp.controller;


import com.example.weatherapp.dto.WeatherDto;
import com.example.weatherapp.exception.ClientIpException;
import com.example.weatherapp.service.IpService;
import com.example.weatherapp.service.WeatherService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WeatherController {

    private final IpService ipService;
    private final WeatherService weatherService;

    private static final Logger logger = LoggerFactory.getLogger(WeatherController.class);

    public WeatherController(IpService ipService, WeatherService weatherService) {
        this.ipService = ipService;
        this.weatherService = weatherService;
    }

    @GetMapping("api/weather")
    public ResponseEntity<WeatherDto> getWeather(HttpServletRequest request) {
        try {
            String ipAddress = getClientIp(request);
            if (ipAddress == null || ipAddress.isEmpty()) {
                throw new ClientIpException("IP address is null or empty");
            }

            logger.info("Fetching location for IP address {}", ipAddress);
            JsonNode locationJson = ipService.getLocation(ipAddress);
            String city = locationJson.path("city").asText();
            double latitude = locationJson.path("latitude").asDouble();
            double longitude = locationJson.path("longitude").asDouble();

            logger.info("Fetching weather data for location: {}, {}", latitude, longitude);
            JsonNode weatherJsonNode = weatherService.getWeather(latitude, longitude);
            double temperature = weatherJsonNode.path("main").path("temp").asDouble();

            WeatherDto weatherDto = WeatherDto.builder()
                    .clientIp(ipAddress)
                    .location(city)
                    .greeting("Hello, the temperature is " + temperature + "degrees Celsius in " + city + "!")
                    .build();

            logger.info("Successfully retrieved weather data for IP {}", ipAddress);
            return ResponseEntity.ok(weatherDto);

        } catch (Exception e) {
            logger.error("Error occurred while fetching weather data", e);
            throw e;
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String remoteAddr = request.getHeader("X-Forwarded-For");
        if (remoteAddr == null || remoteAddr.isEmpty()) {
            remoteAddr = request.getRemoteAddr();
        } else {
            remoteAddr = remoteAddr.split(",")[0];
        }
        return remoteAddr;
    }
}
