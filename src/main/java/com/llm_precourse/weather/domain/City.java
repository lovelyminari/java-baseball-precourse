package com.llm_precourse.weather.domain;

import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum City {
    SEOUL("Seoul", "서울", 37.5665, 126.9780),
    TOKYO("Tokyo", "도쿄", 35.6762, 139.6503),
    NEW_YORK("NewYork", "뉴욕", 40.7128, -74.0060),
    PARIS("Paris", "파리", 48.8566, 2.3522),
    LONDON("London", "런던", 51.5074, -0.1278);

    private static final Map<String, City> BY_NAME =
            Arrays.stream(values())
                    .collect(
                            Collectors.toUnmodifiableMap(
                                    city -> city.cityName.toLowerCase(Locale.ROOT), Function.identity()));

    private final String cityName;
    private final String cityNameKr;
    private final double latitude;
    private final double longitude;

    public static City from(String city) {
        if (city == null) {
            return null;
        }
        String normalized = city.trim().toLowerCase(Locale.ROOT);
        return BY_NAME.get(normalized);
    }
}
