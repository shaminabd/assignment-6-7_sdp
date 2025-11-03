package org.example.weather_app.strategy;

import org.example.weather_app.model.Weather;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Random;

@Component
public class RealTimeSensorStrategy implements UpdateStrategy {
    
    private final Random random = new Random();
    
    @Override
    public Weather fetchWeatherData() {
        double temperature = 15 + random.nextDouble() * 25;
        double humidity = 30 + random.nextDouble() * 50;
        double pressure = 980 + random.nextDouble() * 40;
        
        Weather weather = new Weather();
        weather.setTemperature(temperature);
        weather.setHumidity(humidity);
        weather.setPressure(pressure);
        weather.setTimestamp(LocalDateTime.now());
        weather.setDescription("Real-time sensor reading - Live data polled on-demand");
        
        return weather;
    }
    
    @Override
    public String getStrategyName() {
        return "REAL_TIME_SENSOR";
    }
}

