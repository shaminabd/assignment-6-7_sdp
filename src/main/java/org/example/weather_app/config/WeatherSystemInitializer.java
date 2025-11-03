package org.example.weather_app.config;

import org.example.weather_app.observer.EmailNotificationObserver;
import org.example.weather_app.observer.PhoneDisplayObserver;
import org.example.weather_app.observer.TVDisplayObserver;
import org.example.weather_app.service.EmailNotificationService;
import org.example.weather_app.service.WeatherStation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class WeatherSystemInitializer implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(WeatherSystemInitializer.class);
    
    private final WeatherStation weatherStation;
    private final EmailNotificationService emailService;
    
    @Autowired
    public WeatherSystemInitializer(WeatherStation weatherStation, EmailNotificationService emailService) {
        this.weatherStation = weatherStation;
        this.emailService = emailService;
    }
    
    @Override
    public void run(String... args) {
        logger.info("=== Initializing Weather Notification System ===");
        
        weatherStation.loadObserversFromDatabase();
        
        if (weatherStation.getObserverCount() == 0) {
            logger.info("No observers found in database. Registering default observers...");
            
            PhoneDisplayObserver phoneObserver = new PhoneDisplayObserver("Default");
            TVDisplayObserver tvObserver = new TVDisplayObserver("Default");
            EmailNotificationObserver emailObserver = new EmailNotificationObserver(emailService, "default@example.com");
            
            weatherStation.registerObserver(phoneObserver, "PHONE", "Default");
            weatherStation.registerObserver(tvObserver, "TV", "Default");
            weatherStation.registerObserver(emailObserver, "EMAIL", "default@example.com");
            
            logger.info("✅ Registered {} default observers", weatherStation.getObserverCount());
        }
        
        logger.info("Current update strategy: {}", weatherStation.getCurrentStrategy().getStrategyName());
        logger.info("Total active observers: {}", weatherStation.getObserverCount());
        logger.info("=== Weather System Ready ===");
        logger.info("Access Swagger UI at: http://localhost:8080/swagger-ui.html");
        logger.info("Access API docs at: http://localhost:8080/api-docs");
    }
}

