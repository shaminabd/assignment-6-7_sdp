package org.example.weather_app.observer;

import org.example.weather_app.model.Weather;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class PhoneDisplayObserver implements WeatherObserver {
    
    private static final Logger logger = LoggerFactory.getLogger(PhoneDisplayObserver.class);
    private final String phoneId;
    
    public PhoneDisplayObserver() {
        this.phoneId = "PhoneDisplay_Default";
    }
    
    public PhoneDisplayObserver(String phoneId) {
        this.phoneId = "PhoneDisplay_" + phoneId;
    }
    
    @Override
    public void update(Weather weather) {
        String temp = String.format("%.1f", weather.getTemperature());
        String humidity = String.format("%.1f", weather.getHumidity());
        String pressure = String.format("%.1f", weather.getPressure());
        
        logger.info("📱 Phone Display [{}] - Weather Update:", phoneId);
        logger.info("   Temperature: {}°C", temp);
        logger.info("   Humidity: {}%", humidity);
        logger.info("   Pressure: {} hPa", pressure);
        logger.info("   Time: {}", weather.getTimestamp());
    }
    
    @Override
    public String getObserverId() {
        return phoneId;
    }
}

