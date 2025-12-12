package com.llm_precourse.weather.domain;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum WeatherCondition {

    CLEAR(0, "맑음"),
    PARTLY_CLOUDY_1(1, "부분적으로 흐림"),
    PARTLY_CLOUDY_2(2, "부분적으로 흐림"),
    PARTLY_CLOUDY_3(3, "부분적으로 흐림"),
    FOG_45(45, "안개"),
    FOG_48(48, "안개"),
    DRIZZLE_51(51, "이슬비"),
    DRIZZLE_53(53, "이슬비"),
    DRIZZLE_55(55, "이슬비"),
    RAIN_61(61, "비"),
    RAIN_63(63, "비"),
    RAIN_65(65, "비"),
    SNOW_71(71, "눈"),
    SNOW_73(73, "눈"),
    SNOW_75(75, "눈"),
    SHOWER_80(80, "소나기"),
    SHOWER_81(81, "소나기"),
    SHOWER_82(82, "소나기"),
    THUNDERSTORM_95(95, "뇌우"),
    UNKNOWN(-1, "알 수 없음");

    private static final Map<Integer, WeatherCondition> BY_CODE =
            Arrays.stream(values())
                    .collect(
                            Collectors.toUnmodifiableMap(
                                    WeatherCondition::getCode, Function.identity(), (first, second) -> second));

    private final int code;
    private final String description;

    public static String descriptionOf(int code) {
        WeatherCondition condition = BY_CODE.get(code);
        if (condition == null) {
            return UNKNOWN.description;
        }
        return condition.description;
    }
}