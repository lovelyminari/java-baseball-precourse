package com.llm_precourse.weather.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class OpenMeteoResponse {

    @JsonProperty("latitude")
    private double latitude;

    @JsonProperty("longitude")
    private double longitude;

    @JsonProperty("current")
    private Current current;

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Current {

        @JsonProperty("temperature_2m")
        private double temperature;

        @JsonProperty("apparent_temperature")
        private double apparentTemperature;

        @JsonProperty("relative_humidity_2m")
        private double humidity;

        @JsonProperty("weather_code")
        private int weatherCode;
    }
}
