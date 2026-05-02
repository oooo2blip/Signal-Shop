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
  signalUsed?: SignalType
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
  /** @deprecated 已废弃，使用新的统计字段 */
  consecutiveMisleading: number
  /** @deprecated 已废弃，使用新的统计字段 */
  consecutiveHonest: number
  lastRoundHonestCustomerCount: number
  lastRoundMisleadingCustomerCount: number
  consecutiveHonestRounds: number
  consecutiveMisleadingRounds: number
  round: number
  currentCustomers: Customer[]
  lastResults: CustomerResult[]
}

export interface SignalRequest {
  customerId: number
  signalType: SignalType
  targetEmotion?: Emotion
}
