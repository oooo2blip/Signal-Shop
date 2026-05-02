package com.signalshop.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "customers")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    
    @Enumerated(EnumType.STRING)
    private Personality personality;
    
    private int baseProbability;
    private int currentProbability;
    
    @Enumerated(EnumType.STRING)
    private Emotion emotion;
    
    private int patience;
    
    private int trust = 50;
    
    private boolean exposed = false;
    
    @Enumerated(EnumType.STRING)
    private SignalType signalUsed;
    
    @Transient
    private Decision decision;
    
    @Transient
    private int reward;
    
    public Customer() {
    }
    
    public Customer(String name, Personality personality, int baseProbability, Emotion emotion, int patience) {
        this.name = name;
        this.personality = personality;
        this.baseProbability = baseProbability;
        this.currentProbability = baseProbability;
        this.emotion = emotion;
        this.patience = patience;
        this.trust = 50;
    }
    
    public Customer(String name, Personality personality, int baseProbability, Emotion emotion, int patience, int initialTrust) {
        this.name = name;
        this.personality = personality;
        this.baseProbability = baseProbability;
        this.currentProbability = baseProbability;
        this.emotion = emotion;
        this.patience = patience;
        this.trust = Math.max(0, Math.min(100, initialTrust));
    }
    
    public void decreasePatience(int amount) {
        this.patience = Math.max(0, this.patience - amount);
    }
    
    public void adjustProbability(int delta) {
        this.currentProbability = Math.max(0, Math.min(100, this.currentProbability + delta));
    }
    
    public void adjustTrust(int delta) {
        this.trust = Math.max(0, Math.min(100, this.trust + delta));
    }
    
    public void expose() {
        this.exposed = true;
    }
    
    public void recordSignalUsed(SignalType signalType) {
        if (this.signalUsed == null) {
            this.signalUsed = signalType;
        }
    }
}
