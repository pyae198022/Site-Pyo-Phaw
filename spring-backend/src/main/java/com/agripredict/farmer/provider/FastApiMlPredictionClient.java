package com.agripredict.farmer.provider;

import com.agripredict.farmer.config.MlServiceProperties;
import com.agripredict.farmer.dto.*;
import jakarta.annotation.PostConstruct;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.time.Duration;
import java.util.*;

@Component
public class FastApiMlPredictionClient implements MlPredictionClient {

    private final RestTemplate restTemplate;
    private final MlServiceProperties properties;

    public FastApiMlPredictionClient(MlServiceProperties properties) {
        this.properties = properties;
        // Wire the configured timeouts: without them RestTemplate waits forever,
        // which would pin a servlet thread when the ML service is cold-starting.
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(properties.getConnectTimeoutSeconds()));
        factory.setReadTimeout(Duration.ofSeconds(properties.getTimeoutSeconds()));
        this.restTemplate = new RestTemplate(factory);
    }

    @PostConstruct
    public void init() {
        restTemplate.getInterceptors().add((request, body, execution) -> {
            request.getHeaders().setAccept(List.of(MediaType.APPLICATION_JSON));
            request.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            return execution.execute(request, body);
        });
    }

    @Override
    public CropTypePredictionResponse predictCropType(CropTypePredictionRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(toSnakeCasePayload(request), headers);

        String url = properties.getServiceUrl() + "/predict/crop-type";

        try {
            ResponseEntity<CropTypePredictionResponse> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    CropTypePredictionResponse.class
            );

            if (response.getStatusCode() != HttpStatus.OK) {
                throw new ResponseStatusException(
                        response.getStatusCode(),
                        "ML service returned: " + response.getBody()
                );
            }

            return response.getBody();

        } catch (RestClientException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "ML service unavailable: " + e.getMessage()
            );
        }
    }

    @Override
    public YieldLevelPredictionResponse predictYieldLevel(YieldLevelPredictionRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(toSnakeCasePayload(request), headers);

        String url = properties.getServiceUrl() + "/predict/yield-level";

        try {
            ResponseEntity<YieldLevelPredictionResponse> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    YieldLevelPredictionResponse.class
            );

            if (response.getStatusCode() != HttpStatus.OK) {
                throw new ResponseStatusException(
                        response.getStatusCode(),
                        "ML service returned: " + response.getBody()
                );
            }

            return response.getBody();

        } catch (RestClientException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "ML service unavailable: " + e.getMessage()
            );
        }
    }

    @Override
    public CropYieldPredictionResponse predictCropYield(CropYieldPredictionRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(toSnakeCasePayload(request), headers);

        String url = properties.getServiceUrl() + "/predict/crop-yield";

        try {
            ResponseEntity<CropYieldPredictionResponse> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    CropYieldPredictionResponse.class
            );

            if (response.getStatusCode() != HttpStatus.OK) {
                throw new ResponseStatusException(
                        response.getStatusCode(),
                        "ML service returned: " + response.getBody()
                );
            }

            return response.getBody();

        } catch (RestClientException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "ML service unavailable: " + e.getMessage()
            );
        }
    }

    /**
     * The FastAPI ML service expects snake_case keys (see backend/app/schemas/agricultural.py),
     * while the Spring-facing DTO contract is camelCase. Serialize accordingly.
     */
    private Map<String, Object> toSnakeCasePayload(AgriInputBase request) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("region", request.getRegion());
        payload.put("year", request.getYear());
        payload.put("crop_type", request.getCropType());
        payload.put("sown_acre", request.getSownAcre());
        payload.put("soil_type", request.getSoilType());
        payload.put("avg_temperature", request.getAvgTemperature());
        payload.put("total_rainfall", request.getTotalRainfall());
        payload.put("avg_humidity", request.getAvgHumidity());
        payload.put("water_source", request.getWaterSource());
        payload.put("seeding_season", request.getSeedingSeason());
        payload.put("model_variant", request.getModelVariant());
        return payload;
    }

    @Override
    public boolean isAvailable() {
        try {
            String url = properties.getServiceUrl() + "/health";
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            return response.getStatusCode() == HttpStatus.OK;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String getSource() {
        return "internal-ml-fastapi";
    }
}
