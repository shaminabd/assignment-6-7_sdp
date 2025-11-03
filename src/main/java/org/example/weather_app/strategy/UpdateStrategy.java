package org.example.weather_app.strategy;

import org.example.weather_app.model.Weather;

public interface UpdateStrategy {
    
    Weather fetchWeatherData();
    
    String getStrategyName();
}

