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

export interface Customer {
  id: number
  name: string
  personality: Personality
  baseProbability: number
  currentProbability: number
  emotion: Emotion
  patience: number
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
  round: number
  currentCustomers: Customer[]
  lastResults: CustomerResult[]
}

export interface SignalRequest {
  customerId: number
  signalType: SignalType
  targetEmotion?: Emotion
}
