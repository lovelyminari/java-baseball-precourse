package com.llm_precourse.weather.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Clothing {

    // 결과를 담는 DTO 클래스
    private final Double temperature;   // 실제 기온 (섭씨, nullable)
    private final Double feelsLike;     // 체감온도 (섭씨, nullable)
    private final String top;           // 상의
    private final String bottom;        // 하의
    private final String outer;         // 겉옷
    private final String accessories;   // 액세서리/기타
    private final String message;       // 추가 메시지


    @Override
    public String toString() {
        return "현재 기온: " + temperature + "°C, 체감온도: " + feelsLike + "°C\n"
                + "[상의] " + top + "\n"
                + "[하의] " + bottom + "\n"
                + "[겉옷] " + outer + "\n"
                + "[액세서리] " + accessories + "\n"
                + "[메시지] " + message;
    }

}
