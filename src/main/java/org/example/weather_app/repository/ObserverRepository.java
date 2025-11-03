package org.example.weather_app.repository;

import org.example.weather_app.model.ObserverEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Repository
public interface ObserverRepository extends JpaRepository<ObserverEntity, UUID> {
    
    Optional<ObserverEntity> findByObserverId(String observerId);
    
    List<ObserverEntity> findByIsActiveTrue();
    
    List<ObserverEntity> findByObserverType(String observerType);
}

