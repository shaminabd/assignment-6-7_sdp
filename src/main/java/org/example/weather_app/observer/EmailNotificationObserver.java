package org.example.weather_app.observer;

import org.example.weather_app.model.Weather;
import org.example.weather_app.service.EmailNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class EmailNotificationObserver implements WeatherObserver {
    
    private final EmailNotificationService emailService;
    private final String emailAddress;
    
    @Autowired
    public EmailNotificationObserver(EmailNotificationService emailService) {
        this.emailService = emailService;
        this.emailAddress = "subscriber@example.com";
    }
    
    public EmailNotificationObserver(EmailNotificationService emailService, String emailAddress) {
        this.emailService = emailService;
        this.emailAddress = emailAddress;
    }
    
    @Override
    public void update(Weather weather) {
        emailService.sendWeatherUpdateEmail(emailAddress, weather);
    }
    
    @Override
    public String getObserverId() {
        return "EmailObserver_" + emailAddress;
    }
    
    public String getEmailAddress() {
        return emailAddress;
    }
}

