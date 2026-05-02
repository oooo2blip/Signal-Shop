package com.signalshop.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "game_state")
public class GameState {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private int gold;
    private int consecutiveBuys;
    private int round;
    
    @Deprecated
    private int consecutiveMisleading;
    
    @Deprecated
    private int consecutiveHonest;
    
    private int lastRoundHonestCustomerCount;
    
    private int lastRoundMisleadingCustomerCount;
    
    private int consecutiveHonestRounds;
    
    private int consecutiveMisleadingRounds;
    
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "game_state_id")
    private List<Customer> currentCustomers = new ArrayList<>();
    
    @Transient
    private List<CustomerResult> lastResults = new ArrayList<>();
    
    public GameState() {
        this.gold = 100;
        this.consecutiveBuys = 0;
        this.round = 0;
        this.consecutiveMisleading = 0;
        this.consecutiveHonest = 0;
        this.lastRoundHonestCustomerCount = 0;
        this.lastRoundMisleadingCustomerCount = 0;
        this.consecutiveHonestRounds = 0;
        this.consecutiveMisleadingRounds = 0;
    }
    
    public void resetGame() {
        this.gold = 100;
        this.consecutiveBuys = 0;
        this.round = 0;
        this.consecutiveMisleading = 0;
        this.consecutiveHonest = 0;
        this.lastRoundHonestCustomerCount = 0;
        this.lastRoundMisleadingCustomerCount = 0;
        this.consecutiveHonestRounds = 0;
        this.consecutiveMisleadingRounds = 0;
        this.currentCustomers.clear();
        this.lastResults.clear();
    }
    
    @Deprecated
    public void recordMisleading() {
        this.consecutiveMisleading++;
        this.consecutiveHonest = 0;
    }
    
    @Deprecated
    public void recordHonest() {
        this.consecutiveHonest++;
        this.consecutiveMisleading = 0;
    }
    
    @Deprecated
    public void recordRandom() {
        this.consecutiveMisleading = 0;
        this.consecutiveHonest = 0;
    }
    
    public void updateRoundStats(int honestCount, int misleadingCount, int threshold) {
        this.lastRoundHonestCustomerCount = honestCount;
        this.lastRoundMisleadingCustomerCount = misleadingCount;
        
        if (honestCount >= threshold) {
            this.consecutiveHonestRounds++;
            this.consecutiveMisleadingRounds = 0;
        } else if (misleadingCount >= threshold) {
            this.consecutiveMisleadingRounds++;
            this.consecutiveHonestRounds = 0;
        } else {
            this.consecutiveHonestRounds = 0;
            this.consecutiveMisleadingRounds = 0;
        }
    }
    
    public boolean shouldApplyHonestBonus(int threshold) {
        return this.lastRoundHonestCustomerCount >= threshold || this.consecutiveHonestRounds >= threshold;
    }
    
    public boolean shouldApplyMisleadingPenalty(int threshold) {
        return this.lastRoundMisleadingCustomerCount >= threshold || this.consecutiveMisleadingRounds >= threshold;
    }
}
