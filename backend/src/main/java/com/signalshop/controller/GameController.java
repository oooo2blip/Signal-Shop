package com.signalshop.controller;

import com.signalshop.dto.SignalRequest;
import com.signalshop.model.GameState;
import com.signalshop.service.GameService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/game")
@RequiredArgsConstructor
public class GameController {
    
    private final GameService gameService;
    
    @GetMapping
    public ResponseEntity<GameState> getGameState() {
        return ResponseEntity.ok(gameService.getGameState());
    }
    
    @PostMapping("/new")
    public ResponseEntity<GameState> startNewGame() {
        return ResponseEntity.ok(gameService.startNewGame());
    }
    
    @PostMapping("/next-round")
    public ResponseEntity<GameState> nextRound() {
        return ResponseEntity.ok(gameService.generateNewRound());
    }
    
    @PostMapping("/signal")
    public ResponseEntity<GameState> useSignal(@RequestBody SignalRequest request) {
        try {
            return ResponseEntity.ok(gameService.useSignal(request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PostMapping("/settle")
    public ResponseEntity<GameState> settleRound() {
        return ResponseEntity.ok(gameService.settleRound());
    }
}
