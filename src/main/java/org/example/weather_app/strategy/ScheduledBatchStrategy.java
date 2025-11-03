package org.example.weather_app.strategy;

import org.example.weather_app.model.Weather;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Random;

@Component
public class ScheduledBatchStrategy implements UpdateStrategy {
    
    private final Random random = new Random();
    private Weather lastBatchWeather;
    private LocalDateTime lastBatchTime;
    
    @Override
    public Weather fetchWeatherData() {
        if (lastBatchWeather != null && lastBatchTime != null) {
            long minutesSinceBatch = java.time.Duration.between(lastBatchTime, LocalDateTime.now()).toMinutes();
            if (minutesSinceBatch < 1) {
                Weather cached = new Weather();
                cached.setTemperature(lastBatchWeather.getTemperature());
                cached.setHumidity(lastBatchWeather.getHumidity());
                cached.setPressure(lastBatchWeather.getPressure());
                cached.setTimestamp(LocalDateTime.now());
                cached.setDescription("Scheduled batch update - Using cached batch data from last collection");
                return cached;
            }
        }
        
        double temperature = 18 + random.nextDouble() * 20;
        double humidity = 40 + random.nextDouble() * 40;
        double pressure = 990 + random.nextDouble() * 30;
        
        Weather weather = new Weather();
        weather.setTemperature(temperature);
        weather.setHumidity(humidity);
        weather.setPressure(pressure);
        weather.setTimestamp(LocalDateTime.now());
        weather.setDescription("Scheduled batch update - Automatically collected at scheduled interval");
        
        this.lastBatchWeather = weather;
        this.lastBatchTime = LocalDateTime.now();
        
        return weather;
    }
    
    @Override
    public String getStrategyName() {
        return "SCHEDULED_BATCH";
    }
}

