package com.example.weatherapp.service;

import com.example.weatherapp.exception.LocationFromIpException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class IpService {

    private static final Logger logger = LoggerFactory.getLogger(IpService.class);

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public IpService(RestTemplateBuilder builder, ObjectMapper objectMapper) {
        this.restTemplate = builder
                .connectTimeout(java.time.Duration.ofSeconds(5))
                .readTimeout(java.time.Duration.ofSeconds(10))
                .build();
        this.objectMapper = objectMapper;
    }

    public JsonNode getLocation(String ipAddress) {
        String locationUrl = "https://ipapi.co/"  + ipAddress + "/json";
        try {
            logger.info("Getting location from IP address {}", ipAddress);
            String response = restTemplate.getForObject(locationUrl, String.class);
            return objectMapper.readTree(response);

        } catch (Exception e) {
            logger.error("Error fetching data for IP address {}", ipAddress, e);
            throw new LocationFromIpException("Error fetching data for IP address " + ipAddress);
        }
    }
}
