package org.example.weather_app.observer;

import org.example.weather_app.model.Weather;

public interface WeatherObserver {
    
    void update(Weather weather);
    
    String getObserverId();
}

