package org.example.weather_app.service;

import org.example.weather_app.model.Weather;
import org.example.weather_app.repository.WeatherRepository;
import org.example.weather_app.strategy.ScheduledBatchStrategy;
import org.example.weather_app.strategy.UpdateStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class ScheduledWeatherService {
    
    private static final Logger logger = LoggerFactory.getLogger(ScheduledWeatherService.class);
    
    private final WeatherStation weatherStation;
    private final WeatherRepository weatherRepository;
    
    @Autowired
    public ScheduledWeatherService(
            WeatherStation weatherStation,
            WeatherRepository weatherRepository) {
        this.weatherStation = weatherStation;
        this.weatherRepository = weatherRepository;
    }
    
    @Scheduled(fixedRate = 3600000)
    public void scheduledWeatherUpdate() {
        UpdateStrategy currentStrategy = weatherStation.getCurrentStrategy();
        
        if (currentStrategy instanceof ScheduledBatchStrategy) {
            logger.info("⏰ Scheduled batch update triggered automatically (every hour)");
            
            try {
                Weather weather = weatherStation.updateWeatherData();
                
                weatherRepository.save(weather);
                
                logger.info("✅ Scheduled batch update completed successfully");
                logger.info("   Temperature: {:.1f}°C, Humidity: {:.1f}%, Pressure: {:.1f} hPa",
                        String.format("%.1f", weather.getTemperature()),
                        String.format("%.1f", weather.getHumidity()),
                        String.format("%.1f", weather.getPressure()));
            } catch (Exception e) {
                logger.error("❌ Error during scheduled batch update: {}", e.getMessage());
            }
        } else {
            logger.debug("Scheduled update skipped - Current strategy is not SCHEDULED_BATCH");
        }
    }
}

