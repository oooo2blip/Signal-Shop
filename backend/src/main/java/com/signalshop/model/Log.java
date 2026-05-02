package com.signalshop.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "logs")
public class Log {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    private SignalType signalType;
    
    @Enumerated(EnumType.STRING)
    private Decision result;
    
    private Long customerId;
    
    private int round;
    
    private LocalDateTime timestamp;
    
    public Log() {
        this.timestamp = LocalDateTime.now();
    }
    
    public Log(SignalType signalType, Decision result, Long customerId, int round) {
        this.signalType = signalType;
        this.result = result;
        this.customerId = customerId;
        this.round = round;
        this.timestamp = LocalDateTime.now();
    }
    
    public boolean isMisleading() {
        return signalType == SignalType.DECREASE;
    }
    
    public boolean isHonest() {
        return signalType == SignalType.INCREASE;
    }
    
    public boolean isRandom() {
        return signalType == SignalType.RANDOM;
    }
}
