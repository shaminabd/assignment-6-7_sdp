package org.example.weather_app.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Observer entity for persisting observers to the database.
 * This allows observers to survive application restarts.
 */
@Entity
@Table(name = "observers")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ObserverEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY, generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    private UUID id;
    
    @Column(nullable = false, unique = true)
    private String observerId;
    
    @Column(nullable = false)
    private String observerType; 
    
    @Column(nullable = false)
    private String identifier; 
    
    @Column(nullable = false)
    private LocalDateTime registeredAt;
    
    @Column(nullable = false)
    private Boolean isActive = true;
    
    public ObserverEntity(String observerId, String observerType, String identifier) {
        this.observerId = observerId;
        this.observerType = observerType;
        this.identifier = identifier;
        this.registeredAt = LocalDateTime.now();
        this.isActive = true;
    }
}

