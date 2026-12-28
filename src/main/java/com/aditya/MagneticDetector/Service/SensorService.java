package com.aditya.MagneticDetector.Service;

import com.aditya.MagneticDetector.Entity.SensorReading;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.util.Map;

@Service
public class SensorService {
    private final RestClient restClient;
    public SensorService(){
        this.restClient = RestClient.create();
    }
    @Value("${phyphox.url}")
    String phyPhoxUrl;
    public SensorReading getLatestReading() {


        Map<String, String> requestBody = Map.of(
                "mag", "",
                "mag_time", ""
        );

        JsonNode response = restClient.post()
                .uri(phyPhoxUrl)
                .body(requestBody)
                .retrieve()
                .body(JsonNode.class);

        double magnitude = response
                .path("buffer")
                .path("mag")
                .path("buffer")
                .get(0)
                .asDouble();

        double timestamp = response
                .path("buffer")
                .path("mag_time")
                .path("buffer")
                .get(0)
                .asDouble();

        return new SensorReading(magnitude, timestamp);
    }


}
