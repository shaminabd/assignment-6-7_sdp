package org.example.weather_app.service;

import org.example.weather_app.model.ObserverEntity;
import org.example.weather_app.model.Weather;
import org.example.weather_app.observer.EmailNotificationObserver;
import org.example.weather_app.observer.PhoneDisplayObserver;
import org.example.weather_app.observer.TVDisplayObserver;
import org.example.weather_app.observer.WeatherObserver;
import org.example.weather_app.repository.ObserverRepository;
import org.example.weather_app.strategy.RealTimeSensorStrategy;
import org.example.weather_app.strategy.UpdateStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class WeatherStation {
    
    private static final Logger logger = LoggerFactory.getLogger(WeatherStation.class);
    
    private final List<WeatherObserver> observers = new CopyOnWriteArrayList<>();
    private final ObserverRepository observerRepository;
    private final EmailNotificationService emailService;
    
    private UpdateStrategy currentStrategy;
    
    private Weather currentWeather;
    
    @Autowired
    public WeatherStation(
            RealTimeSensorStrategy defaultStrategy,
            ObserverRepository observerRepository,
            EmailNotificationService emailService) {
        this.currentStrategy = defaultStrategy;
        this.observerRepository = observerRepository;
        this.emailService = emailService;
        logger.info("WeatherStation initialized with strategy: {}", currentStrategy.getStrategyName());
    }
    
    /**
     * Register an observer and persist it to the database.
     * 
     * @param observer The observer to register
     * @param observerType Type of observer (EMAIL, PHONE, TV)
     * @param identifier Unique identifier (email, phone ID, TV ID)
     */
    public void registerObserver(WeatherObserver observer, String observerType, String identifier) {
        if (!observers.contains(observer)) {
            observers.add(observer);
            
            // Persist to database
            ObserverEntity entity = observerRepository.findByObserverId(observer.getObserverId())
                    .orElse(new ObserverEntity(observer.getObserverId(), observerType, identifier));
            entity.setIsActive(true);
            observerRepository.save(entity);
            
            logger.info("✅ Observer registered and saved: {} ({})", observer.getObserverId(), observerType);
        }
    }
    
    /**
     * Remove an observer and mark it as inactive in the database.
     * 
     * @param observer The observer to remove
     */
    public void removeObserver(WeatherObserver observer) {
        if (observers.remove(observer)) {
            // Mark as inactive in database
            observerRepository.findByObserverId(observer.getObserverId())
                    .ifPresent(entity -> {
                        entity.setIsActive(false);
                        observerRepository.save(entity);
                    });
            
            logger.info("✅ Observer removed and deactivated: {}", observer.getObserverId());
        }
    }
    
    /**
     * Load observers from database on startup.
     */
    public void loadObserversFromDatabase() {
        List<ObserverEntity> activeObservers = observerRepository.findByIsActiveTrue();
        logger.info("Loading {} observers from database...", activeObservers.size());
        
        for (ObserverEntity entity : activeObservers) {
            try {
                WeatherObserver observer = createObserverFromEntity(entity);
                observers.add(observer);
                logger.info("✅ Loaded observer: {} ({})", entity.getObserverId(), entity.getObserverType());
            } catch (Exception e) {
                logger.error("Failed to load observer {}: {}", entity.getObserverId(), e.getMessage());
            }
        }
        
        logger.info("Successfully loaded {} observers from database", observers.size());
    }
    
    /**
     * Create observer instance from database entity.
     */
    private WeatherObserver createObserverFromEntity(ObserverEntity entity) {
        return switch (entity.getObserverType().toUpperCase()) {
            case "EMAIL" -> new EmailNotificationObserver(emailService, entity.getIdentifier());
            case "PHONE" -> new PhoneDisplayObserver(entity.getIdentifier());
            case "TV" -> new TVDisplayObserver(entity.getIdentifier());
            default -> throw new IllegalArgumentException("Unknown observer type: " + entity.getObserverType());
        };
    }
    
    public void setUpdateStrategy(UpdateStrategy strategy) {
        this.currentStrategy = strategy;
        logger.info("Update strategy changed to: {}", strategy.getStrategyName());
    }
    
    public UpdateStrategy getCurrentStrategy() {
        return currentStrategy;
    }
    
    public Weather updateWeatherData() {
        logger.info("Updating weather data using strategy: {}", currentStrategy.getStrategyName());
        
        Weather newWeather = currentStrategy.fetchWeatherData();
        this.currentWeather = newWeather;
        
        notifyObservers(newWeather);
        
        return newWeather;
    }
    
    private void notifyObservers(Weather weather) {
        logger.info("Notifying {} observers about weather update", observers.size());
        
        for (WeatherObserver observer : observers) {
            try {
                observer.update(weather);
            } catch (Exception e) {
                logger.error("Error notifying observer {}: {}", observer.getObserverId(), e.getMessage());
            }
        }
    }
    
    public Weather getCurrentWeather() {
        return currentWeather;
    }
    
    public List<WeatherObserver> getObservers() {
        return new ArrayList<>(observers);
    }
    
    public int getObserverCount() {
        return observers.size();
    }
}

