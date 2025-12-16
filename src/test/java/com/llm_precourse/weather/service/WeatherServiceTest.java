package com.llm_precourse.weather.service;

import com.llm_precourse.weather.common.OpenMeteoClient;
import com.llm_precourse.weather.domain.City;
import com.llm_precourse.weather.dto.OpenMeteoResponse;
import com.llm_precourse.weather.dto.WeatherResponse;
import com.llm_precourse.weather.exception.InvalidRequestException;
import com.llm_precourse.weather.exception.UnsupportedCityException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class WeatherServiceTest {

    /**
     * 테스트용 가짜 OpenMeteoClient - 실제 HTTP 호출 없이, 우리가 원하는 OpenMeteoResponse만 돌려준다.
     */
    private static class FakeOpenMeteoClient extends OpenMeteoClient {

        public FakeOpenMeteoClient() {
            super(null); // 부모 생성자에 WebClient가 필요하지만, 테스트에서는 사용하지 않으므로 null 전달
        }

        @Override
        public OpenMeteoResponse getCurrentWeather(double latitude, double longitude) {
            // latitude/longitude 가 SEOUL 과 일치한다고 가정
            OpenMeteoResponse.Current current = new OpenMeteoResponse.Current(
                    3.4,   // temperature
                    1.2,   // apparentTemperature
                    65.0,  // humidity
                    3      // weatherCode (부분적으로 흐림)
            );
            return new OpenMeteoResponse(latitude, longitude, current);
        }
    }

    /*@Test
    @DisplayName("정상적인 도시 이름에 대해 날씨 정보와 요약 문장을 생성한다")
    void getWeather_success() {
        // given
        FakeOpenMeteoClient fakeClient = new FakeOpenMeteoClient();
        WeatherService weatherService = new WeatherService(fakeClient);

        // when
        WeatherResponse response = weatherService.getWeather("Seoul");

        // then
        assertThat(response.getCity()).isEqualTo(City.SEOUL.getCityName());
        assertThat(response.getTemperature()).isEqualTo(3.4);
        assertThat(response.getFeelsLike()).isEqualTo(1.2);
        assertThat(response.getHumidity()).isEqualTo(65.0);
        assertThat(response.getCondition()).isNotBlank();

        // 요약 문장 검증 (대략적인 형태)
        assertThat(response.getSummary())
                .contains("현재")
                .contains("서울")
                .contains("기온은 3.4")
                .contains("체감 온도는 1.2")
                .contains("습도는 65");
    }

    @Test
    @DisplayName("city 파라미터가 비어 있으면 InvalidRequestException 이 발생한다")
    void getWeather_invalidCityParam() {
        FakeOpenMeteoClient fakeClient = new FakeOpenMeteoClient();
        WeatherService weatherService = new WeatherService(fakeClient);

        assertThatThrownBy(() -> weatherService.getWeather(null))
                .isInstanceOf(InvalidRequestException.class);

        assertThatThrownBy(() -> weatherService.getWeather(""))
                .isInstanceOf(InvalidRequestException.class);

        assertThatThrownBy(() -> weatherService.getWeather("   "))
                .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    @DisplayName("지원하지 않는 도시 이름이면 UnsupportedCityException 이 발생한다")
    void getWeather_unsupportedCity() {
        FakeOpenMeteoClient fakeClient = new FakeOpenMeteoClient();
        WeatherService weatherService = new WeatherService(fakeClient);

        assertThatThrownBy(() -> weatherService.getWeather("Busan"))
                .isInstanceOf(UnsupportedCityException.class);
    }*/
}

