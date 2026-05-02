export enum Personality {
  RATIONAL = 'RATIONAL',
  EMOTIONAL = 'EMOTIONAL'
}

export enum Emotion {
  CALM = 'CALM',
  ANXIOUS = 'ANXIOUS',
  IMPULSIVE = 'IMPULSIVE'
}

export enum SignalType {
  INCREASE = 'INCREASE',
  DECREASE = 'DECREASE',
  EMOTION = 'EMOTION',
  RANDOM = 'RANDOM'
}

export enum Decision {
  BUY = 'BUY',
  WAIT = 'WAIT',
  LEAVE = 'LEAVE'
}

export enum TrustStatus {
  TRUSTING = 'TRUSTING',
  NEUTRAL = 'NEUTRAL',
  SUSPICIOUS = 'SUSPICIOUS',
  EXPOSED = 'EXPOSED'
}

export interface Customer {
  id: number
  name: string
  personality: Personality
  baseProbability: number
  currentProbability: number
  emotion: Emotion
  patience: number
  trust: number
  exposed: boolean
  decision?: Decision
  reward?: number
}

export interface CustomerResult {
  customerId: number
  name: string
  finalProbability: number
  emotion: Emotion
  decision: Decision
  reward: number
}

export interface GameState {
  id: number
  gold: number
  consecutiveBuys: number
  consecutiveMisleading: number
  consecutiveHonest: number
  round: number
  currentCustomers: Customer[]
  lastResults: CustomerResult[]
}

export interface SignalRequest {
  customerId: number
  signalType: SignalType
  targetEmotion?: Emotion
}
