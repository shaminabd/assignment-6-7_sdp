package org.example.weather_app.controller;

import org.example.weather_app.controller.dto.ObserverRegistrationDTO;
import org.example.weather_app.model.ObserverEntity;
import org.example.weather_app.observer.EmailNotificationObserver;
import org.example.weather_app.observer.PhoneDisplayObserver;
import org.example.weather_app.observer.TVDisplayObserver;
import org.example.weather_app.observer.WeatherObserver;
import org.example.weather_app.repository.ObserverRepository;
import org.example.weather_app.service.EmailNotificationService;
import org.example.weather_app.service.WeatherStation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/observers")
@CrossOrigin(origins = "*")
public class ObserverController {
    
    private final WeatherStation weatherStation;
    private final EmailNotificationService emailService;
    private final ObserverRepository observerRepository;
    
    @Autowired
    public ObserverController(
            WeatherStation weatherStation, 
            EmailNotificationService emailService,
            ObserverRepository observerRepository) {
        this.weatherStation = weatherStation;
        this.emailService = emailService;
        this.observerRepository = observerRepository;
    }
    
    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> registerObserver(@RequestBody ObserverRegistrationDTO registrationDTO) {
        WeatherObserver observer = createObserver(registrationDTO);
        String observerType = registrationDTO.getObserverType().toUpperCase();
        String identifier = registrationDTO.getIdentifier();
        
        // Register observer and persist to database
        weatherStation.registerObserver(observer, observerType, identifier);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Observer registered and saved successfully");
        response.put("observerId", observer.getObserverId());
        response.put("observerType", observerType);
        response.put("identifier", identifier);
        
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{uuid}")
    public ResponseEntity<Map<String, String>> removeObserver(@PathVariable UUID uuid) {
        ObserverEntity entity = observerRepository.findById(uuid)
                .orElse(null);
        
        if (entity == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Observer not found with UUID: " + uuid);
            return ResponseEntity.badRequest().body(error);
        }
        
        List<WeatherObserver> observers = weatherStation.getObservers();
        WeatherObserver toRemove = observers.stream()
                .filter(obs -> obs.getObserverId().equals(entity.getObserverId()))
                .findFirst()
                .orElse(null);
        
        if (toRemove != null) {
            weatherStation.removeObserver(toRemove);
        } else {
            entity.setIsActive(false);
            observerRepository.save(entity);
        }
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Observer removed successfully");
        response.put("uuid", uuid.toString());
        response.put("observerId", entity.getObserverId());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllObservers() {
        List<ObserverEntity> entities = observerRepository.findByIsActiveTrue();
        
        List<Map<String, Object>> observerInfo = entities.stream()
                .map(entity -> {
                    Map<String, Object> info = new HashMap<>();
                    info.put("uuid", entity.getId());
                    info.put("observerId", entity.getObserverId());
                    info.put("type", entity.getObserverType());
                    info.put("identifier", entity.getIdentifier());
                    info.put("registeredAt", entity.getRegisteredAt());
                    return info;
                })
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(observerInfo);
    }
    
    @GetMapping("/count")
    public ResponseEntity<Map<String, Integer>> getObserverCount() {
        Map<String, Integer> response = new HashMap<>();
        response.put("count", weatherStation.getObserverCount());
        return ResponseEntity.ok(response);
    }
    
    private WeatherObserver createObserver(ObserverRegistrationDTO dto) {
        String type = dto.getObserverType().toUpperCase();
        String identifier = dto.getIdentifier();
        
        return switch (type) {
            case "EMAIL" -> new EmailNotificationObserver(emailService, identifier);
            case "PHONE" -> new PhoneDisplayObserver(identifier);
            case "TV" -> new TVDisplayObserver(identifier);
            default -> throw new IllegalArgumentException("Unknown observer type: " + type);
        };
    }
}

