package com.llm_precourse.weather.controller;

import com.llm_precourse.weather.dto.WeatherResponse;
import com.llm_precourse.weather.exception.ExternalApiException;
import com.llm_precourse.weather.exception.InvalidRequestException;
import com.llm_precourse.weather.exception.UnsupportedCityException;
import com.llm_precourse.weather.service.WeatherService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = WeatherController.class)
class WeatherControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WeatherService weatherService;

    @Test
    @DisplayName("정상적인 city 파라미터로 요청 시 200 OK와 WeatherResponse를 반환한다")
    void getWeather_success() throws Exception {
        // given
        WeatherResponse response = WeatherResponse.builder()
                .city("Seoul")
                .temperature(3.4)
                .feelsLike(1.2)
                .condition("부분적으로 흐림")
                .humidity(65.0)
                .summary("현재 서울의 기온은 3.4℃이고, 체감 온도는 1.2℃입니다. 하늘 상태는 부분적으로 흐림이며, 습도는 65%입니다.")
                .build();

        Mockito.when(weatherService.getWeather("Seoul"))
                .thenReturn(response);

        // when & then
        mockMvc.perform(get("/api/weather")
                        .param("city", "Seoul"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Seoul"))
                .andExpect(jsonPath("$.temperature").value(3.4))
                .andExpect(jsonPath("$.feelsLike").value(1.2))
                .andExpect(jsonPath("$.condition").value("부분적으로 흐림"))
                .andExpect(jsonPath("$.humidity").value(65.0))
                .andExpect(jsonPath("$.summary").exists());
    }

    @Test
    @DisplayName("WeatherService에서 InvalidRequestException이 발생하면 400과 INVALID_REQUEST 코드를 반환한다")
    void getWeather_invalidRequest() throws Exception {
        // given
        Mockito.when(weatherService.getWeather(anyString()))
                .thenThrow(new InvalidRequestException("city 파라미터는 필수입니다."));

        // when & then
        mockMvc.perform(get("/api/weather")
                        .param("city", "")) // 빈 문자열로 호출
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").value("city 파라미터는 필수입니다."));
    }

    @Test
    @DisplayName("지원하지 않는 도시일 경우 400과 CITY_NOT_SUPPORTED 코드를 반환한다")
    void getWeather_unsupportedCity() throws Exception {
        // given
        Mockito.when(weatherService.getWeather("Busan"))
                .thenThrow(new UnsupportedCityException("지원하지 않는 도시입니다."));

        // when & then
        mockMvc.perform(get("/api/weather")
                        .param("city", "Busan"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("CITY_NOT_SUPPORTED"))
                .andExpect(jsonPath("$.message").value("지원하지 않는 도시입니다."));
    }

    @Test
    @DisplayName("외부 API 에러가 발생하면 502와 EXTERNAL_API_ERROR 코드를 반환한다")
    void getWeather_externalApiError() throws Exception {
        // given
        Mockito.when(weatherService.getWeather("Seoul"))
                .thenThrow(new ExternalApiException("외부 날씨 API 호출 중 오류가 발생했습니다."));

        // when & then
        mockMvc.perform(get("/api/weather")
                        .param("city", "Seoul"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.code").value("EXTERNAL_API_ERROR"))
                .andExpect(jsonPath("$.message").value("외부 날씨 API 호출 중 오류가 발생했습니다."));
    }
}