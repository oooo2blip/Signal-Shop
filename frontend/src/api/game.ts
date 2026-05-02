import axios from 'axios'
import type { GameState, SignalRequest } from '../types'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

export const gameApi = {
  getGameState: (): Promise<GameState> => 
    api.get('/game').then(res => res.data),
  
  startNewGame: (): Promise<GameState> => 
    api.post('/game/new').then(res => res.data),
  
  nextRound: (): Promise<GameState> => 
    api.post('/game/next-round').then(res => res.data),
  
  useSignal: (request: SignalRequest): Promise<GameState> => 
    api.post('/game/signal', request).then(res => res.data),
  
  settleRound: (): Promise<GameState> => 
    api.post('/game/settle').then(res => res.data)
}
