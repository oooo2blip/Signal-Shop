package com.signalshop.model;

import lombok.Data;

@Data
public class CustomerResult {
    private Long customerId;
    private String name;
    private int finalProbability;
    private Emotion emotion;
    private Decision decision;
    private int reward;
    
    public CustomerResult(Customer customer, Decision decision, int reward, int finalProbability) {
        this.customerId = customer.getId();
        this.name = customer.getName();
        this.emotion = customer.getEmotion();
        this.decision = decision;
        this.reward = reward;
        this.finalProbability = finalProbability;
    }
}
