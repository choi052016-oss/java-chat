package network;

import domain.WeatherInfo;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

// ⚠️ JSON 파싱을 위한 외부 라이브러리 import (org.json을 가정)
// 이 클래스가 작동하려면 프로젝트에 org.json 라이브러리가 반드시 추가되어 있어야 합니다.
import org.json.JSONObject;

/**
 * OpenWeatherMap API와의 통신을 처리하는 유틸리티 클래스입니다.
 */
public class WeatherAPI {
    
    private static final String API_KEY = System.getenv("OPENWEATHER_API_KEY"); 
    
    private static final String LATITUDE = "37.5665"; 
    private static final String LONGITUDE = "126.9780"; 

    /**
     * OpenWeatherMap API에서 현재 날씨 정보를 가져옵니다.
     * @return 파싱된 WeatherInfo 객체
     * @throws Exception 네트워크 오류, API 키 오류, 또는 JSON 파싱 오류 시 발생
     */
    public static WeatherInfo getCurrentWeather() throws Exception {
        if (API_KEY == null || API_KEY.isBlank()) {
            throw new IllegalStateException("OPENWEATHER_API_KEY 환경변수를 설정하세요.");
        }
        String apiUrl = String.format(
            "https://api.openweathermap.org/data/2.5/weather?lat=%s&lon=%s&appid=%s&units=metric&lang=kr",
            LATITUDE, LONGITUDE, API_KEY
        );

        URL url = new URL(apiUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000); // 연결 시간 제한 (5초)
        conn.setReadTimeout(5000);    // 읽기 시간 제한 (5초)
        
        int responseCode = conn.getResponseCode();

        // 1. HTTP 응답 코드 확인
        if (responseCode != HttpURLConnection.HTTP_OK) {
            // 401 (Unauthorized) 등 오류 발생 시 메시지 전달
            throw new Exception("날씨 API 호출 실패. 응답 코드: " + responseCode);
        }

        // 2. 응답 데이터 읽기
        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
        String inputLine;
        StringBuilder content = new StringBuilder();
        while ((inputLine = in.readLine()) != null) {
            content.append(inputLine);
        }
        in.close();
        conn.disconnect();

        // 3. JSON 파싱
        String jsonString = content.toString();
        JSONObject jsonResponse = new JSONObject(jsonString);
        
        // 메인 날씨 정보 (온도) 추출
        JSONObject main = jsonResponse.getJSONObject("main");
        double temp = main.getDouble("temp"); // 현재 온도
        
        // 날씨 설명 추출 (배열의 첫 번째 요소)
        JSONObject weather = jsonResponse.getJSONArray("weather").getJSONObject(0);
        String description = weather.getString("description"); // "맑음", "구름 조금" 등
        String iconCode = weather.getString("icon");
        
        // 4. WeatherInfo 객체로 반환
        return new WeatherInfo(description, temp, iconCode);
    }
}