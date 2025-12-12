package com.llm_precourse.weather.controller;

import com.llm_precourse.weather.dto.WeatherResponse;
import com.llm_precourse.weather.service.WeatherService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class WeatherController {

    private final WeatherService weatherService;

    @GetMapping("/api/weather")
    public WeatherResponse getWeather(@RequestParam("city") String city) {
        return weatherService.getWeather(city);
    }
}