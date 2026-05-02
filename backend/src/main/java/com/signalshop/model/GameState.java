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
    
    private int consecutiveMisleading;
    private int consecutiveHonest;
    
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
    }
    
    public void resetGame() {
        this.gold = 100;
        this.consecutiveBuys = 0;
        this.round = 0;
        this.consecutiveMisleading = 0;
        this.consecutiveHonest = 0;
        this.currentCustomers.clear();
        this.lastResults.clear();
    }
    
    public void recordMisleading() {
        this.consecutiveMisleading++;
        this.consecutiveHonest = 0;
    }
    
    public void recordHonest() {
        this.consecutiveHonest++;
        this.consecutiveMisleading = 0;
    }
    
    public void recordRandom() {
        this.consecutiveMisleading = 0;
        this.consecutiveHonest = 0;
    }
}
