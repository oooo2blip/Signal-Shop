package com.signalshop.service;

import com.signalshop.dto.SignalRequest;
import com.signalshop.model.*;
import com.signalshop.repository.GameStateRepository;
import com.signalshop.repository.LogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class GameService {
    
    private final GameStateRepository gameStateRepository;
    private final LogRepository logRepository;
    private final Random random = new Random();
    
    private static final List<String> CUSTOMER_NAMES = Arrays.asList(
        "小明", "小红", "小华", "小李", "小王", "小张", "小陈", "小刘",
        "Alex", "Bob", "Carol", "David", "Emma", "Frank", "Grace", "Henry"
    );
    
    private static final int SIGNAL_COST = 10;
    private static final int PATIENCE_DECREASE = 10;
    private static final int EXPOSED_PATIENCE_DECREASE = 20;
    
    private static final int TRUST_INCREASE_HONEST = 5;
    private static final int TRUST_DECREASE_MISLEAD = 10;
    private static final int TRUST_DECREASE_RANDOM = 5;
    
    private static final int TRUST_THRESHOLD_HIGH = 70;
    private static final int TRUST_THRESHOLD_LOW = 30;
    private static final int TRUST_THRESHOLD_EXPOSE = 20;
    
    private static final int TRUST_MODIFIER_HIGH = 10;
    private static final int TRUST_MODIFIER_LOW = -15;
    
    private static final double EFFECT_BONUS_HIGH_TRUST = 1.5;
    private static final double EFFECT_PENALTY_LOW_TRUST = 0.5;
    
    private static final int INITIAL_TRUST_BONUS_HONEST = 10;
    private static final int INITIAL_TRUST_PENALTY_MISLEAD = 10;
    private static final int CONSECUTIVE_THRESHOLD = 3;
    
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
        logRepository.deleteAll();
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
            Customer customer = createRandomCustomer(gameState);
            gameState.getCurrentCustomers().add(customer);
        }
        
        return gameStateRepository.save(gameState);
    }
    
    private Customer createRandomCustomer(GameState gameState) {
        String name = CUSTOMER_NAMES.get(random.nextInt(CUSTOMER_NAMES.size())) + 
                     (random.nextInt(100) + 1);
        Personality personality = random.nextBoolean() ? Personality.RATIONAL : Personality.EMOTIONAL;
        int baseProbability = random.nextInt(101); 
        Emotion emotion = Emotion.values()[random.nextInt(Emotion.values().length)];
        int patience = 100;
        
        int initialTrust = calculateInitialTrust(gameState);
        
        return new Customer(name, personality, baseProbability, emotion, patience, initialTrust);
    }
    
    private int calculateInitialTrust(GameState gameState) {
        int baseTrust = 50;
        
        if (gameState.shouldApplyHonestBonus(CONSECUTIVE_THRESHOLD)) {
            baseTrust += INITIAL_TRUST_BONUS_HONEST;
        } else if (gameState.shouldApplyMisleadingPenalty(CONSECUTIVE_THRESHOLD)) {
            baseTrust -= INITIAL_TRUST_PENALTY_MISLEAD;
        }
        
        return Math.max(0, Math.min(100, baseTrust));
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
        
        int patienceDecrease = customer.isExposed() ? EXPOSED_PATIENCE_DECREASE : PATIENCE_DECREASE;
        customer.decreasePatience(patienceDecrease);
        
        checkAndTriggerExpose(customer);
        
        updateTrust(customer, request.getSignalType());
        
        customer.recordSignalUsed(request.getSignalType());
        
        applySignalEffect(customer, request);
        
        return gameStateRepository.save(gameState);
    }
    
    private void checkAndTriggerExpose(Customer customer) {
        if (customer.isExposed()) {
            return;
        }
        
        if (customer.getTrust() < TRUST_THRESHOLD_EXPOSE) {
            int exposeChance = (TRUST_THRESHOLD_EXPOSE - customer.getTrust()) * 5;
            if (random.nextInt(100) < exposeChance) {
                customer.expose();
            }
        }
    }
    
    private void updateTrust(Customer customer, SignalType signalType) {
        switch (signalType) {
            case INCREASE -> customer.adjustTrust(TRUST_INCREASE_HONEST);
            case DECREASE -> customer.adjustTrust(-TRUST_DECREASE_MISLEAD);
            case RANDOM -> customer.adjustTrust(-TRUST_DECREASE_RANDOM);
            case EMOTION -> {}
        }
    }
    
    private void applySignalEffect(Customer customer, SignalRequest request) {
        SignalType type = request.getSignalType();
        int baseDelta;
        
        switch (type) {
            case INCREASE -> {
                baseDelta = 10;
                int adjustedDelta = applyTrustEffectModifier(baseDelta, customer.getTrust(), true);
                if (customer.isExposed()) {
                    adjustedDelta = -adjustedDelta;
                }
                customer.adjustProbability(adjustedDelta);
            }
            case DECREASE -> {
                baseDelta = -10;
                int adjustedDelta = applyTrustEffectModifier(baseDelta, customer.getTrust(), false);
                if (customer.isExposed()) {
                    adjustedDelta = -adjustedDelta;
                }
                customer.adjustProbability(adjustedDelta);
            }
            case EMOTION -> {
                if (request.getTargetEmotion() != null) {
                    customer.setEmotion(request.getTargetEmotion());
                }
            }
            case RANDOM -> {
                baseDelta = random.nextInt(41) - 20;
                int adjustedDelta = applyTrustEffectModifier(baseDelta, customer.getTrust(), baseDelta > 0);
                if (customer.isExposed()) {
                    adjustedDelta = -adjustedDelta;
                }
                customer.adjustProbability(adjustedDelta);
            }
        }
    }
    
    private int applyTrustEffectModifier(int baseDelta, int trust, boolean isPositive) {
        if (trust > TRUST_THRESHOLD_HIGH && isPositive) {
            return (int) (baseDelta * EFFECT_BONUS_HIGH_TRUST);
        } else if (trust < TRUST_THRESHOLD_LOW) {
            return (int) (baseDelta * EFFECT_PENALTY_LOW_TRUST);
        }
        return baseDelta;
    }
    
    @Transactional
    public GameState settleRound() {
        GameState gameState = getCurrentGameState();
        List<CustomerResult> results = new ArrayList<>();
        
        int startCombo = gameState.getConsecutiveBuys();
        boolean hasInterrupt = false;
        int totalReward = 0;
        
        int honestCustomerCount = 0;
        int misleadingCustomerCount = 0;
        
        for (Customer customer : gameState.getCurrentCustomers()) {
            SettlementResult result = settleCustomer(customer, startCombo);
            results.add(result.customerResult());
            totalReward += result.reward();
            
            SignalType signalUsed = customer.getSignalUsed();
            if (signalUsed == SignalType.INCREASE) {
                honestCustomerCount++;
            } else if (signalUsed == SignalType.DECREASE) {
                misleadingCustomerCount++;
            }
            
            Log log = new Log(null, result.decision(), customer.getId(), gameState.getRound());
            logRepository.save(log);
            
            if (result.decision() != Decision.BUY) {
                hasInterrupt = true;
            }
        }
        
        gameState.updateRoundStats(honestCustomerCount, misleadingCustomerCount, CONSECUTIVE_THRESHOLD);
        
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
            decision = calculateDecision(finalProbability, customer.isExposed());
            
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
        int trust = customer.getTrust();
        
        int emotionEffect = switch (emotion) {
            case CALM -> 0;
            case ANXIOUS -> 15;
            case IMPULSIVE -> random.nextInt(41) - 20;
        };
        
        int trustModifier = calculateTrustModifier(trust);
        
        int result = base + emotionEffect + trustModifier;
        return Math.min(100, Math.max(0, result));
    }
    
    private int calculateTrustModifier(int trust) {
        if (trust > TRUST_THRESHOLD_HIGH) {
            return TRUST_MODIFIER_HIGH;
        } else if (trust < TRUST_THRESHOLD_LOW) {
            return TRUST_MODIFIER_LOW;
        }
        return 0;
    }
    
    private Decision calculateDecision(int finalProbability, boolean isExposed) {
        if (isExposed) {
            return Decision.LEAVE;
        }
        
        if (finalProbability >= 70) {
            return Decision.BUY;
        } else if (finalProbability >= 30) {
            return Decision.WAIT;
        } else {
            return Decision.LEAVE;
        }
    }
}
