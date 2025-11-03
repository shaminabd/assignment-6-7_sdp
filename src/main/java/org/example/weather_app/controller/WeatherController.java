package org.example.weather_app.controller;

import org.example.weather_app.controller.dto.ManualWeatherInputDTO;
import org.example.weather_app.controller.dto.WeatherDTO;
import org.example.weather_app.model.Weather;
import org.example.weather_app.repository.WeatherRepository;
import org.example.weather_app.service.WeatherStation;
import org.example.weather_app.strategy.ManualInputStrategy;
import org.example.weather_app.strategy.ScheduledBatchStrategy;
import org.example.weather_app.strategy.RealTimeSensorStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/weather")
@CrossOrigin(origins = "*")
public class WeatherController {
    
    private final WeatherStation weatherStation;
    private final WeatherRepository weatherRepository;
    private final RealTimeSensorStrategy realTimeStrategy;
    private final ScheduledBatchStrategy scheduledBatchStrategy;
    private final ManualInputStrategy manualInputStrategy;
    
    @Autowired
    public WeatherController(
            WeatherStation weatherStation,
            WeatherRepository weatherRepository,
            RealTimeSensorStrategy realTimeStrategy,
            ScheduledBatchStrategy scheduledBatchStrategy,
            ManualInputStrategy manualInputStrategy) {
        this.weatherStation = weatherStation;
        this.weatherRepository = weatherRepository;
        this.realTimeStrategy = realTimeStrategy;
        this.scheduledBatchStrategy = scheduledBatchStrategy;
        this.manualInputStrategy = manualInputStrategy;
    }
    
    @PostMapping("/notifyAllObservers")
    public ResponseEntity<WeatherDTO> notifyAllObservers() {
        Weather weather = weatherStation.updateWeatherData();
        Weather savedWeather = weatherRepository.save(weather);
        return ResponseEntity.ok(convertToDTO(savedWeather));
    }
    
    @GetMapping("/current")
    public ResponseEntity<WeatherDTO> getCurrentWeather() {
        Weather currentWeather = weatherStation.getCurrentWeather();
        if (currentWeather == null) {
            Weather latestWeather = weatherRepository.findFirstByOrderByTimestampDesc()
                    .orElse(null);
            if (latestWeather == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(convertToDTO(latestWeather));
        }
        return ResponseEntity.ok(convertToDTO(currentWeather));
    }
    
    @GetMapping("/history")
    public ResponseEntity<List<WeatherDTO>> getWeatherHistory() {
        List<Weather> weatherList = weatherRepository.findAll();
        List<WeatherDTO> dtoList = weatherList.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtoList);
    }
    
    @PutMapping("/strategy/realtime")
    public ResponseEntity<String> switchToRealTimeStrategy() {
        weatherStation.setUpdateStrategy(realTimeStrategy);
        return ResponseEntity.ok("Switched to Real-Time Sensor Strategy - Updates on-demand with live sensor simulation");
    }
    
    @PutMapping("/strategy/batch")
    public ResponseEntity<String> switchToBatchStrategy() {
        weatherStation.setUpdateStrategy(scheduledBatchStrategy);
        return ResponseEntity.ok("Switched to Scheduled Batch Strategy - Updates automatically every hour");
    }
    
    @PutMapping("/strategy/manual")
    public ResponseEntity<String> switchToManualStrategy() {
        weatherStation.setUpdateStrategy(manualInputStrategy);
        return ResponseEntity.ok("Switched to Manual Input Strategy - Weather data must be provided manually");
    }
    
    @GetMapping("/strategy/current")
    public ResponseEntity<String> getCurrentStrategy() {
        return ResponseEntity.ok(weatherStation.getCurrentStrategy().getStrategyName());
    }
    
    @PostMapping("/manual")
    public ResponseEntity<WeatherDTO> submitManualWeather(@RequestBody ManualWeatherInputDTO inputDTO) {
        weatherStation.setUpdateStrategy(manualInputStrategy);
        
        Weather manualWeather = new Weather();
        manualWeather.setTemperature(inputDTO.getTemperature());
        manualWeather.setHumidity(inputDTO.getHumidity());
        manualWeather.setPressure(inputDTO.getPressure());
        manualWeather.setTimestamp(LocalDateTime.now());
        manualWeather.setDescription(inputDTO.getDescription() != null ? 
                inputDTO.getDescription() : "Manual input");
        
        manualInputStrategy.setManualWeather(manualWeather);
        
        Weather updatedWeather = weatherStation.updateWeatherData();
        Weather savedWeather = weatherRepository.save(updatedWeather);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(savedWeather));
    }
    
    private WeatherDTO convertToDTO(Weather weather) {
        return new WeatherDTO(
                weather.getId(),
                weather.getTemperature(),
                weather.getHumidity(),
                weather.getPressure(),
                weather.getTimestamp(),
                weather.getDescription()
        );
    }
}

