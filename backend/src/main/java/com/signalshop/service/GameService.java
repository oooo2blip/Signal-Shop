package com.signalshop.service;

import com.signalshop.dto.SignalRequest;
import com.signalshop.model.*;
import com.signalshop.repository.GameStateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class GameService {
    
    private final GameStateRepository gameStateRepository;
    private final Random random = new Random();
    
    private static final List<String> CUSTOMER_NAMES = Arrays.asList(
        "小明", "小红", "小华", "小李", "小王", "小张", "小陈", "小刘",
        "Alex", "Bob", "Carol", "David", "Emma", "Frank", "Grace", "Henry"
    );
    
    private static final int SIGNAL_COST = 10;
    private static final int PATIENCE_DECREASE = 10;
    
    private GameState getCurrentGameState() {
        return gameStateRepository.findAll().stream()
            .findFirst()
            .orElseGet(() -> gameStateRepository.save(new GameState()));
    }
    
    public GameState getGameState() {
        return getCurrentGameState();
    }
    
    @Transactional
    public GameState startNewGame() {
        GameState gameState = getCurrentGameState();
        gameState.resetGame();
        gameState = gameStateRepository.save(gameState);
        return generateNewRound(gameState);
    }
    
    @Transactional
    public GameState generateNewRound() {
        GameState gameState = getCurrentGameState();
        return generateNewRound(gameState);
    }
    
    private GameState generateNewRound(GameState gameState) {
        gameState.setRound(gameState.getRound() + 1);
        gameState.getCurrentCustomers().clear();
        gameState.setLastResults(new ArrayList<>());
        
        for (int i = 0; i < 3; i++) {
            Customer customer = createRandomCustomer();
            gameState.getCurrentCustomers().add(customer);
        }
        
        return gameStateRepository.save(gameState);
    }
    
    private Customer createRandomCustomer() {
        String name = CUSTOMER_NAMES.get(random.nextInt(CUSTOMER_NAMES.size())) + 
                     (random.nextInt(100) + 1);
        Personality personality = random.nextBoolean() ? Personality.RATIONAL : Personality.EMOTIONAL;
        int baseProbability = random.nextInt(101); 
        Emotion emotion = Emotion.values()[random.nextInt(Emotion.values().length)];
        int patience = 100;
        
        return new Customer(name, personality, baseProbability, emotion, patience);
    }
    
    @Transactional
    public GameState useSignal(SignalRequest request) {
        GameState gameState = getCurrentGameState();
        
        if (gameState.getGold() < SIGNAL_COST) {
            throw new IllegalArgumentException("金币不足，无法使用信号");
        }
        
        Customer customer = gameState.getCurrentCustomers().stream()
            .filter(c -> c.getId().equals(request.getCustomerId()))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("未找到该顾客"));
        
        if (customer.getPatience() <= 0) {
            throw new IllegalArgumentException("该顾客耐心已耗尽，无法再使用信号");
        }
        
        gameState.setGold(gameState.getGold() - SIGNAL_COST);
        customer.decreasePatience(PATIENCE_DECREASE);
        
        applySignalEffect(customer, request);
        
        return gameStateRepository.save(gameState);
    }
    
    private void applySignalEffect(Customer customer, SignalRequest request) {
        SignalType type = request.getSignalType();
        
        switch (type) {
            case INCREASE -> customer.adjustProbability(10);
            case DECREASE -> customer.adjustProbability(-10);
            case EMOTION -> {
                if (request.getTargetEmotion() != null) {
                    customer.setEmotion(request.getTargetEmotion());
                }
            }
            case RANDOM -> {
                int delta = random.nextInt(41) - 20; 
                customer.adjustProbability(delta);
            }
        }
    }
    
    @Transactional
    public GameState settleRound() {
        GameState gameState = getCurrentGameState();
        List<CustomerResult> results = new ArrayList<>();
        
        int startCombo = gameState.getConsecutiveBuys();
        boolean hasInterrupt = false;
        int totalReward = 0;
        
        for (Customer customer : gameState.getCurrentCustomers()) {
            SettlementResult result = settleCustomer(customer, startCombo);
            results.add(result.customerResult());
            totalReward += result.reward();
            
            if (result.decision() != Decision.BUY) {
                hasInterrupt = true;
            }
        }
        
        gameState.setGold(gameState.getGold() + totalReward);
        
        if (hasInterrupt) {
            gameState.setConsecutiveBuys(0);
        } else {
            gameState.setConsecutiveBuys(startCombo + 1);
        }
        
        gameState.setLastResults(results);
        gameState = gameStateRepository.save(gameState);
        
        return gameState;
    }
    
    private SettlementResult settleCustomer(Customer customer, int startCombo) {
        Decision decision;
        int reward = 0;
        int finalProbability;
        
        if (customer.getPatience() <= 0) {
            decision = Decision.LEAVE;
            finalProbability = customer.getCurrentProbability();
        } else {
            finalProbability = calculateFinalProbability(customer);
            decision = calculateDecision(finalProbability);
            
            if (decision == Decision.BUY) {
                reward = switch (startCombo) {
                    case 0 -> 60;
                    case 1 -> 80;
                    default -> 100;
                };
            } else if (decision == Decision.WAIT) {
                reward = 15;
            }
        }
        
        CustomerResult customerResult = new CustomerResult(customer, decision, reward, finalProbability);
        return new SettlementResult(customerResult, decision, reward);
    }
    
    private record SettlementResult(CustomerResult customerResult, Decision decision, int reward) {}
    
    private int calculateFinalProbability(Customer customer) {
        int base = customer.getCurrentProbability();
        Emotion emotion = customer.getEmotion();
        
        return switch (emotion) {
            case CALM -> Math.min(100, Math.max(0, base));
            case ANXIOUS -> Math.min(100, Math.max(0, base + 15));
            case IMPULSIVE -> {
                int delta = random.nextInt(41) - 20; 
                yield Math.min(100, Math.max(0, base + delta));
            }
        };
    }
    
    private Decision calculateDecision(int finalProbability) {
        if (finalProbability >= 70) {
            return Decision.BUY;
        } else if (finalProbability >= 30) {
            return Decision.WAIT;
        } else {
            return Decision.LEAVE;
        }
    }
}
