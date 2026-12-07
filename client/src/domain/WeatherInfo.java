package domain; // 또는 dto

/**
 * OpenWeatherMap API 응답에서 필요한 핵심 날씨 정보를 저장하는 DTO (Data Transfer Object)
 */
public class WeatherInfo {
    
    private final String description; // 날씨 설명 (예: 맑음, 구름 많음)
    private final double temp;        // 현재 온도 (섭씨, Kelvin이 아닌 metric 설정 가정)
    private final String iconCode;    // 날씨 아이콘 코드 (예: "01d")

    /**
     * @param description 날씨 상태 설명
     * @param temp 현재 온도
     * @param iconCode 날씨 아이콘을 나타내는 코드
     */
    public WeatherInfo(String description, double temp, String iconCode) {
        this.description = description;
        this.temp = temp;
        this.iconCode = iconCode;
    }

    // --- Getter 메서드 ---
    
    public String getDescription() {
        return description;
    }

    public double getTemp() {
        return temp;
    }

    public String getIconCode() {
        return iconCode;
    }
    
    // --- 로그인 화면에 표시할 문자열 포맷팅 메서드 ---

    /**
     * 표시용 문자열을 반환합니다. 온도는 반올림하여 정수로 표시합니다.
     * @return "날씨 설명, 기온 XX°C" 형태의 문자열
     */
    public String getEmoji() {
        if (iconCode == null || iconCode.isEmpty()) return "";
        
        String code = iconCode.substring(0, 2); // 코드 앞 두 자리만 사용 (예: "01d" -> "01")

        switch (code) {
            case "01": return "☀️"; // 맑음 (Clear sky)
            case "02": // 구름 조금 (Few clouds)
            case "03": return "⛅"; // 구름 흩어짐 (Scattered clouds)
            case "04": return "☁️"; // 구름 많음/흐림 (Broken clouds / Overcast clouds)
            case "09": return "☔"; // 소나기 (Shower rain)
            case "10": return "🌧️"; // 비 (Rain)
            case "11": return "🌩️"; // 천둥번개 (Thunderstorm)
            case "13": return "❄️"; // 눈 (Snow)
            case "50": return "🌫️"; // 안개/연기 (Mist)
            default: return "";
        }
    }
    
    // 🚀 [재수정] 이모지를 포함하여 표시할 문자열 포맷팅 메서드
    public String toDisplayString() {
        long roundedTemp = Math.round(temp); 
        // 이모지, 날씨 설명, 기온 순으로 표시
        return String.format("%s %s, 기온 %d°C", getEmoji(), description, roundedTemp);
    }
}
   /*public String toDisplayString() {
        // 소수점 첫째 자리에서 반올림하여 정수로 표시
        long roundedTemp = Math.round(temp); 
        // 유니코드 이모지 추가 (예: 아이콘 코드에 따라 간단한 이모지를 추가할 수 있지만, 여기서는 단순화)
        
        return String.format("%s, 기온 %d°C", description, roundedTemp);
    }
} */