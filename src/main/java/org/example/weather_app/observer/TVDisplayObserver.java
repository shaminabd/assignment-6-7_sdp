package org.example.weather_app.observer;

import org.example.weather_app.model.Weather;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class TVDisplayObserver implements WeatherObserver {
    
    private static final Logger logger = LoggerFactory.getLogger(TVDisplayObserver.class);
    private final String tvId;
    
    public TVDisplayObserver() {
        this.tvId = "TVDisplay_Default";
    }
    
    public TVDisplayObserver(String tvId) {
        this.tvId = "TVDisplay_" + tvId;
    }
    
    @Override
    public void update(Weather weather) {
        String temp = String.format("%.1f", weather.getTemperature());
        String humidity = String.format("%.1f", weather.getHumidity());
        String pressure = String.format("%.1f", weather.getPressure());
        String time = weather.getTimestamp().toString();
        
        logger.info("📺 TV Display [{}] - Weather Update:", tvId);
        logger.info("   ╔══════════════════════════════════╗");
        logger.info("   ║  WEATHER UPDATE                 ║");
        logger.info("   ╠══════════════════════════════════╣");
        logger.info("   ║  Temp: {}°C                ║", temp);
        logger.info("   ║  Humidity: {}%              ║", humidity);
        logger.info("   ║  Pressure: {} hPa           ║", pressure);
        logger.info("   ║  Time: {}    ║", time);
        logger.info("   ╚══════════════════════════════════╝");
    }
    
    @Override
    public String getObserverId() {
        return tvId;
    }
}

