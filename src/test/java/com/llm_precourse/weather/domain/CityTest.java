package com.llm_precourse.weather.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CityTest {

    @Test
    @DisplayName("도시 이름으로 SupportedCity를 정상적으로 찾는다")
    void from_validCityName() {
        // given
        String city = "Seoul";

        // when
        City result = City.from(city);

        // then
        assertThat(result).isEqualTo(City.SEOUL);
        assertThat(result.getLatitude()).isEqualTo(37.5665);
        assertThat(result.getLongitude()).isEqualTo(126.9780);
    }

    @Test
    @DisplayName("대소문자를 구분하지 않고 도시를 찾을 수 있다")
    void from_ignoreCase() {
        // given
        String city = "seOul";

        // when
        City result = City.from(city);

        // then
        assertThat(result).isEqualTo(City.SEOUL);
    }

    @Test
    @DisplayName("지원하지 않는 도시는 null을 반환한다")
    void from_unsupportedCity() {
        // given
        String city = "Busan";

        // when
        City result = City.from(city);

        // then
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("null 또는 공백 문자열은 null을 반환한다")
    void from_nullOrBlank() {
        assertThat(City.from(null)).isNull();
        assertThat(City.from("")).isNull();
        assertThat(City.from("   ")).isNull();
    }
}
