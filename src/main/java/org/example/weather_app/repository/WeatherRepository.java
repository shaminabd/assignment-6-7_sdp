package org.example.weather_app.repository;

import org.example.weather_app.model.Weather;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WeatherRepository extends JpaRepository<Weather, UUID> {
    
    Optional<Weather> findFirstByOrderByTimestampDesc();
    
    List<Weather> findByTimestampBetween(LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT COUNT(w) FROM Weather w")
    long countAll();
}

