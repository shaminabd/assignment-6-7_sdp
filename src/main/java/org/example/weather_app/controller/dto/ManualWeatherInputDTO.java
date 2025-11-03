package org.example.weather_app.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ManualWeatherInputDTO {
    
    private Double temperature;
    private Double humidity;
    private Double pressure;
    private String description;
}

