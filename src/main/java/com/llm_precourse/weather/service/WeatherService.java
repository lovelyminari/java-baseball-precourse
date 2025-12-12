package com.llm_precourse.weather.service;

import com.llm_precourse.weather.common.OpenMeteoClient;
import com.llm_precourse.weather.domain.City;
import com.llm_precourse.weather.domain.WeatherCondition;
import com.llm_precourse.weather.dto.OpenMeteoResponse;
import com.llm_precourse.weather.dto.WeatherResponse;
import com.llm_precourse.weather.exception.InvalidRequestException;
import com.llm_precourse.weather.exception.UnsupportedCityException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class WeatherService {

    private final OpenMeteoClient openMeteoClient;

    public WeatherResponse getWeather(String city) {
        validateCityParameter(city);

        City supportedCity = resolveSupportedCity(city);
        OpenMeteoResponse response = fetchWeather(supportedCity);
        OpenMeteoResponse.Current current = extractCurrentWeather(response);

        return buildWeatherResponse(supportedCity, current);
    }

    private void validateCityParameter(String city) {
        if (!StringUtils.hasText(city)) {
            throw new InvalidRequestException("city 파라미터는 필수입니다.");
        }
    }

    private City resolveSupportedCity(String city) {
        City supportedCity = City.from(city);
        if (supportedCity == null) {
            throw new UnsupportedCityException(
                    "지원하지 않는 도시입니다. (Seoul, Tokyo, NewYork, Paris, London만 지원)");
        }
        return supportedCity;
    }

    private OpenMeteoResponse fetchWeather(City supportedCity) {
        OpenMeteoResponse response =
                openMeteoClient.getCurrentWeather(
                        supportedCity.getLatitude(), supportedCity.getLongitude());

        if (response == null || response.getCurrent() == null) {
            throw new UnsupportedCityException("날씨 정보를 조회할 수 없습니다.");
        }
        return response;
    }

    private OpenMeteoResponse.Current extractCurrentWeather(OpenMeteoResponse response) {
        return response.getCurrent();
    }

    private WeatherResponse buildWeatherResponse(
            City supportedCity, OpenMeteoResponse.Current current) {

        double temperature = current.getTemperature();
        double feelsLike = current.getApparentTemperature();
        double humidity = current.getHumidity();
        int weatherCode = current.getWeatherCode();
        String conditionKr = WeatherCondition.descriptionOf(weatherCode);

        String summary =
                String.format(
                        "현재 %s의 기온은 %.1f℃이고, 체감 온도는 %.1f℃입니다. 하늘 상태는 %s이며, 습도는 %.0f%%입니다.",
                        supportedCity.getCityNameKr(), temperature, feelsLike, conditionKr, humidity);

        return WeatherResponse.builder()
                .city(supportedCity.getCityName())
                .temperature(temperature)
                .feelsLike(feelsLike)
                .condition(conditionKr)
                .humidity(humidity)
                .summary(summary)
                .build();
    }
}