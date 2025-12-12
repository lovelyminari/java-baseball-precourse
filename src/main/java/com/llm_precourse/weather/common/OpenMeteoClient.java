package com.llm_precourse.weather.common;

import com.llm_precourse.weather.dto.OpenMeteoResponse;
import com.llm_precourse.weather.exception.ExternalApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@RequiredArgsConstructor
public class OpenMeteoClient {

    private final WebClient webClient;

    public OpenMeteoResponse getCurrentWeather(double latitude, double longitude) {
        try {
            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/forecast")
                            .queryParam("latitude", latitude)
                            .queryParam("longitude", longitude)
                            .queryParam("current",
                                    "temperature_2m,apparent_temperature,relative_humidity_2m,weather_code")
                            .build())
                    .retrieve()
                    .bodyToMono(OpenMeteoResponse.class)
                    .block();
        } catch (Exception e) {
            throw new ExternalApiException("외부 날씨 API 호출 중 오류가 발생했습니다.", e);
        }
    }
}