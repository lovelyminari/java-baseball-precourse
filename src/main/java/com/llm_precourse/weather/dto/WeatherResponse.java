package com.llm_precourse.weather.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class WeatherResponse {

    private final String city;
    private final double temperature;
    private final double feelsLike;
    private final String condition;
    private final double humidity;
    private final String summary;

    private final String recommendedClothes;
}
