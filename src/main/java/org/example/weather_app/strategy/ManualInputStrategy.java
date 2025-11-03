package org.example.weather_app.strategy;

import org.example.weather_app.model.Weather;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ManualInputStrategy implements UpdateStrategy {
    
    private Weather lastManualWeather;
    
    @Override
    public Weather fetchWeatherData() {
        if (lastManualWeather == null) {
            Weather defaultWeather = new Weather();
            defaultWeather.setTemperature(20.0);
            defaultWeather.setHumidity(50.0);
            defaultWeather.setPressure(1013.25);
            defaultWeather.setTimestamp(LocalDateTime.now());
            defaultWeather.setDescription("Manual input - No data provided yet, using defaults");
            return defaultWeather;
        }
        
        Weather weather = new Weather();
        weather.setTemperature(lastManualWeather.getTemperature());
        weather.setHumidity(lastManualWeather.getHumidity());
        weather.setPressure(lastManualWeather.getPressure());
        weather.setTimestamp(LocalDateTime.now());
        weather.setDescription("Manual input - User-provided weather data");
        
        return weather;
    }
    
    public void setManualWeather(Weather weather) {
        this.lastManualWeather = weather;
    }
    
    @Override
    public String getStrategyName() {
        return "MANUAL_INPUT";
    }
}
