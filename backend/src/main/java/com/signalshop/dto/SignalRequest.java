package com.signalshop.dto;

import com.signalshop.model.Emotion;
import com.signalshop.model.SignalType;
import lombok.Data;

@Data
public class SignalRequest {
    private Long customerId;
    private SignalType signalType;
    private Emotion targetEmotion;
}
