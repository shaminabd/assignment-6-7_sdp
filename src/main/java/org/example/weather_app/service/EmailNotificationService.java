package org.example.weather_app.service;

import org.example.weather_app.model.Weather;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(EmailNotificationService.class);
    
    @SuppressWarnings("unused")
    private final JavaMailSender mailSender;
    
    @Autowired
    public EmailNotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }
    
    public void sendWeatherUpdateEmail(String toEmail, Weather weather) {
        try {
            logger.info("📧 Preparing to send email notification to: {}", toEmail);
            
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Weather Update - " + weather.getTimestamp());
            message.setText(buildEmailBody(weather));
            
            String temp = String.format("%.1f", weather.getTemperature());
            String humidity = String.format("%.1f", weather.getHumidity());
            String pressure = String.format("%.1f", weather.getPressure());
            
            logger.info("📧 Email details:");
            logger.info("   To: {}", toEmail);
            logger.info("   Subject: {}", message.getSubject());
            logger.info("   Temperature: {}°C", temp);
            logger.info("   Humidity: {}%", humidity);
            logger.info("   Pressure: {} hPa", pressure);
            
            // Send the email
            mailSender.send(message);
            logger.info("✅ Email successfully sent to: {}", toEmail);
            
        } catch (Exception e) {
            logger.error("❌ Failed to send email notification to {}: {}", toEmail, e.getMessage(), e);
        }
    }
    
    private String buildEmailBody(Weather weather) {
        return String.format(
            "Hello,\n\n" +
            "This is your weather update:\n\n" +
            "Temperature: %.1f°C\n" +
            "Humidity: %.1f%%\n" +
            "Pressure: %.1f hPa\n" +
            "Timestamp: %s\n" +
            "Description: %s\n\n" +
            "Stay informed!\n" +
            "Weather Notification System",
            weather.getTemperature(),
            weather.getHumidity(),
            weather.getPressure(),
            weather.getTimestamp(),
            weather.getDescription() != null ? weather.getDescription() : "N/A"
        );
    }
}

