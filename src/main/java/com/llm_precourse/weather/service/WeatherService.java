package com.llm_precourse.weather.service;

import com.llm_precourse.weather.common.OpenMeteoClient;
import com.llm_precourse.weather.domain.City;
import com.llm_precourse.weather.domain.WeatherCondition;
import com.llm_precourse.weather.dto.Clothing;
import com.llm_precourse.weather.dto.OpenMeteoResponse;
import com.llm_precourse.weather.dto.WeatherResponse;
import com.llm_precourse.weather.exception.InvalidInputException;
import com.llm_precourse.weather.exception.InvalidRequestException;
import com.llm_precourse.weather.exception.UnsupportedCityException;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import com.llm_precourse.weather.domain.GeoInfo;

@Service
@Slf4j
public class WeatherService {

    private final OpenMeteoClient openMeteoClient;
    private final ChatClient client;

    public WeatherService(OpenMeteoClient openMeteoClient, ChatClient.Builder builder) {
        this.openMeteoClient = openMeteoClient;
        this.client = builder.build();
    }
    //private ChatClient client = ChatClient.Builder.build();

    public WeatherResponse getWeather(String city) {
        validateCityParameter(city);

        City supportedCity = resolveSupportedCity(city);
        OpenMeteoResponse response = fetchWeather(supportedCity);
        OpenMeteoResponse.Current current = extractCurrentWeather(response);

        return buildWeatherResponse(supportedCity, current);
    }

    public WeatherResponse getWeatherByLlm(String query) {
        //query의 종류는 도시/구/군/권역 등
        validateCityParameter(query);
        try {
            return this.getWeather(query);
        } catch(UnsupportedCityException uce) {
            log.info("DB에 없는 도시입니다.");
        }

        GeoInfo geoInfo = resolveSupportedCityByLlm(query);

        OpenMeteoResponse response = fetchWeather(geoInfo);

        OpenMeteoResponse.Current current = extractCurrentWeather(response);

        return buildWeatherResponseWithRecommendClothing(current, query);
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

    private GeoInfo resolveSupportedCityByLlm(String query) {
        var beanOutputConverter = new BeanOutputConverter<>(GeoInfo.class);
        var format = beanOutputConverter.getFormat();
        log.info(format);
        var systemPromptTemplate = new SystemPromptTemplate("""
                You are a geocoding assistant.
                Goal:
                 - The user provides a city name, region name, or similar location descriptor.
                 - You must respond with the geographic coordinates (latitude and longitude) of that location.
                Rules:
                - latitude, longitude 필드는 반드시 숫자 타입이어야 한다 (문자열 X).
                - 한국어를 기본 언어로 사용하되, 국가명 등은 필요하다면 영어로 쓸 수 있다.
                Ambiguity:
                - If the input is ambiguous (e.g., "Paris"), and you choose the most common one (e.g., Paris, France), fill "note" with a short explanation in Korean (e.g., "가장 일반적인 파리(프랑스 기준)로 가정했습니다.").
                """);
        var userStr = """
            {query}의 위치이름, 위도, 경도를 알려줘.
            {format}
            """;

        var system = systemPromptTemplate.createMessage();
        var userMessage = new PromptTemplate(userStr).createMessage(Map.of("query", query, "format", format));
        var prompt = new Prompt(userMessage, system);

        var chatResponse = client.prompt(prompt).call().chatResponse();
        var usage = chatResponse.getMetadata().getUsage();
        var promptTokens = usage.getPromptTokens();
        var completionTokens = usage.getCompletionTokens();
        var totalTokens = usage.getTotalTokens();
        var text = chatResponse.getResult().getOutput().getText();

        log.info(">> Prompt Tokens = {}", promptTokens);
        log.info(">> Completion Tokens = {}", completionTokens);
        log.info(">> Total Tokens = {}", totalTokens);
        log.info(">> Output Text = {}", text);

        GeoInfo geoInfo =  beanOutputConverter.convert(text);

        if (geoInfo == null) {
            throw new UnsupportedCityException(
                    "지원하지 않는 도시입니다. (Seoul, Tokyo, NewYork, Paris, London만 지원)");
        }
        return geoInfo;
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

    private OpenMeteoResponse fetchWeather(GeoInfo geoInfo) {
        OpenMeteoResponse response =
                openMeteoClient.getCurrentWeather(
                        geoInfo.getLatitude(), geoInfo.getLongitude());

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

    private WeatherResponse buildWeatherResponseWithRecommendClothing(OpenMeteoResponse.Current current, String locationName) {

        double temperature = current.getTemperature();
        double feelsLike = current.getApparentTemperature();
        double humidity = current.getHumidity();
        int weatherCode = current.getWeatherCode();
        String conditionKr = WeatherCondition.descriptionOf(weatherCode);

        String summary =
                String.format(
                        "현재 %s의 기온은 %.1f℃이고, 체감 온도는 %.1f℃입니다. 하늘 상태는 %s이며, 습도는 %.0f%%입니다.",
                        locationName, temperature, feelsLike, conditionKr, humidity);

        Clothing recommendedClothing = recommendClothing(temperature, feelsLike);

        String recommend =
                String.format(
                        "오늘 체감온도와 기온에 따라 외투는 %s, 상의는 %s, 하의는 %s 추천드려요.\n* %s",
                        recommendedClothing.getOuter(), recommendedClothing.getTop(), recommendedClothing.getBottom(), recommendedClothing.getMessage());

        return WeatherResponse.builder()
                .city(locationName)
                .temperature(temperature)
                .feelsLike(feelsLike)
                .condition(conditionKr)
                .humidity(humidity)
                .summary(summary)
                .recommendedClothes(recommend)
                .build();
    }

    /**
     * 체감온도(feelsLike)를 기준으로 기본 복장을 추천
     */
    private static String[] baseOutfitByFeelsLike(double feelsLike) {
        String top;
        String bottom;
        String outer;
        String accessories;

        // 매우 추움 (체감온도 ≤ -5°C)
        if (feelsLike <= -5) {
            top = "두꺼운 니트 또는 기모 이너 + 티셔츠";
            bottom = "기모 바지 또는 두꺼운 슬랙스";
            outer = "두꺼운 롱패딩 또는 헤비 코트";
            accessories = "목도리, 장갑, 귀마개, 두꺼운 양말";
        }
        // 추움 (-4°C ~ 3°C)
        else if (feelsLike >= -4 && feelsLike <= 3) {
            top = "니트 또는 후드티 + 이너티";
            bottom = "기모 바지 또는 두께감 있는 바지";
            outer = "패딩 또는 두꺼운 코트";
            accessories = "장갑, 목도리(추위를 잘 타면), 따뜻한 양말";
        }
        // 쌀쌀함 (4°C ~ 9°C)
        else if (feelsLike >= 4 && feelsLike <= 9) {
            top = "니트, 맨투맨, 셔츠 + 가디건 중 택1";
            bottom = "일반 두께의 청바지 또는 슬랙스";
            outer = "울 코트, 점퍼, 가벼운 패딩 중 택1";
            accessories = "필요시 목도리, 얇은 양말";
        }
        // 선선함 (10°C ~ 16°C)
        else if (feelsLike >= 10 && feelsLike <= 16) {
            top = "얇은 니트, 가디건, 맨투맨";
            bottom = "청바지, 슬랙스 등 일반 바지";
            outer = "트렌치코트, 바람막이, 얇은 점퍼 중 택1";
            accessories = "겉옷은 상황에 따라 선택";
        }
        // 적당함 (17°C ~ 22°C)
        else if (feelsLike >= 17 && feelsLike <= 22) {
            top = "긴팔 티, 얇은 셔츠, 얇은 가디건";
            bottom = "청바지, 슬랙스, 롱스커트 등";
            outer = "겉옷은 얇은 가디건 정도만 선택적으로";
            accessories = "실내 에어컨을 고려해 얇은 겉옷 하나 챙기기 좋음";
        }
        // 따뜻함 (23°C ~ 26°C)
        else if (feelsLike >= 23 && feelsLike <= 26) {
            top = "반팔 티, 얇은 셔츠, 원피스";
            bottom = "얇은 바지나 스커트";
            outer = "대부분 불필요, 아주 얇은 셔츠 정도";
            accessories = "햇빛이 강하면 모자, 선크림";
        }
        // 더움 (27°C ~ 29°C)
        else if (feelsLike >= 27 && feelsLike <= 29) {
            top = "반팔 또는 민소매";
            bottom = "반바지, 얇은 원피스";
            outer = "불필요";
            accessories = "통풍 잘 되는 소재(린넨, 면), 선크림, 모자";
        }
        // 매우 더움 (체감온도 ≥ 30°C)
        else {
            top = "아주 얇은 반팔 또는 민소매";
            bottom = "반바지, 얇은 스커트/원피스";
            outer = "불필요";
            accessories = "모자, 선글라스, 선크림, 충분한 수분 섭취";
        }

        return new String[]{top, bottom, outer, accessories};
    }

    /**
     * 온도/체감온도를 입력받아 복장을 추천하는 메인 메소드
     */
    private static Clothing recommendClothing(
            Double temperature,   // 실제 기온 (nullable)
            Double feelsLike      // 체감온도 (nullable)
    ) {
        // 온도 정보가 전혀 없을 때
        if (temperature == null && feelsLike == null) {
            throw new InvalidInputException("기온 또는 체감온도를 입력하면 복장을 추천해 드릴 수 있습니다.");
        }

        // 비현실적인 값 체크 (선택적으로 조정 가능)
        Double[] values = {temperature, feelsLike};
        for (Double v : values) {
            if (v != null && (v < -60 || v > 60)) {
                throw new InvalidInputException("입력된 온도가 비현실적인 값 같습니다. 섭씨(°C) 기준으로 다시 입력해 주세요.");
            }
        }

        // 체감온도 우선, 없으면 실제 기온 사용
        double usedFeelsLike = (feelsLike != null) ? feelsLike : temperature;

        String[] baseOutfit = baseOutfitByFeelsLike(usedFeelsLike);
        String top = baseOutfit[0];
        String bottom = baseOutfit[1];
        String outer = baseOutfit[2];
        String accessories = baseOutfit[3];

        // 실제 기온 vs 체감온도 차이에 대한 메시지
        String tempDiffMsg = "";
        if (temperature != null && feelsLike != null) {
            double diff = feelsLike - temperature;
            if (Math.abs(diff) >= 3) {
                String direction = diff < 0 ? "더 춥게" : "더 덥게";
                tempDiffMsg = String.format(
                        "실제 기온보다 체감온도가 약 %.1f°C 정도 %s 느껴질 수 있습니다. 복장은 체감온도 기준으로 추천했습니다.",
                        Math.abs(diff), direction
                );
            }
        }

        String message;
        if (tempDiffMsg.isEmpty()) {
            message = "체감온도를 기준으로 일상적인 복장을 추천했습니다.";
        } else {
            message = tempDiffMsg;
        }

        return new Clothing(
                temperature,
                feelsLike,
                top,
                bottom,
                outer,
                accessories,
                message
        );
    }

}
