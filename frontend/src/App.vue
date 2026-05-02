<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { gameApi } from './api/game'
import { Emotion, SignalType, type Customer, type GameState, type Decision } from './types'

const gameState = ref<GameState | null>(null)
const selectedCustomerId = ref<number | null>(null)
const showEmotionSelector = ref(false)
const selectedEmotion = ref<Emotion | null>(null)
const isSettled = ref(false)
const isLoading = ref(false)
const errorMessage = ref('')

const getPersonalityLabel = (p: string) => {
  return p === 'RATIONAL' ? '理性' : '感性'
}

const getPersonalityTagClass = (p: string) => {
  return p === 'RATIONAL' ? 'tag-rational' : 'tag-emotional'
}

const getEmotionLabel = (e: string) => {
  switch (e) {
    case 'CALM': return '冷静'
    case 'ANXIOUS': return '焦虑'
    case 'IMPULSIVE': return '冲动'
    default: return e
  }
}

const getEmotionTagClass = (e: string) => {
  switch (e) {
    case 'CALM': return 'tag-calm'
    case 'ANXIOUS': return 'tag-anxious'
    case 'IMPULSIVE': return 'tag-impulsive'
    default: return ''
  }
}

const getDecisionLabel = (d: Decision) => {
  switch (d) {
    case 'BUY': return '购买'
    case 'WAIT': return '观望'
    case 'LEAVE': return '离开'
    default: return d
  }
}

const getDecisionTagClass = (d: Decision) => {
  switch (d) {
    case 'BUY': return 'tag-buy'
    case 'WAIT': return 'tag-wait'
    case 'LEAVE': return 'tag-leave'
    default: return ''
  }
}

const getPatienceClass = (patience: number) => {
  return patience <= 30 ? 'patience-low' : 'patience'
}

const selectedCustomer = () => {
  if (!gameState.value || selectedCustomerId.value === null) return null
  return gameState.value.currentCustomers.find(c => c.id === selectedCustomerId.value) || null
}

const canUseSignal = () => {
  if (!gameState.value || !selectedCustomer.value) return false
  if (isSettled.value) return false
  if (gameState.value.gold < 10) return false
  if (selectedCustomer.value.patience <= 0) return false
  return true
}

const loadGameState = async () => {
  try {
    gameState.value = await gameApi.getGameState()
  } catch (e) {
    console.error('Failed to load game state:', e)
  }
}

const startNewGame = async () => {
  isLoading.value = true
  errorMessage.value = ''
  try {
    gameState.value = await gameApi.startNewGame()
    selectedCustomerId.value = null
    isSettled.value = false
  } catch (e) {
    errorMessage.value = '开始新游戏失败'
    console.error(e)
  } finally {
    isLoading.value = false
  }
}

const nextRound = async () => {
  isLoading.value = true
  errorMessage.value = ''
  try {
    gameState.value = await gameApi.nextRound()
    selectedCustomerId.value = null
    isSettled.value = false
  } catch (e) {
    errorMessage.value = '进入下一轮失败'
    console.error(e)
  } finally {
    isLoading.value = false
  }
}

const useSignal = async (type: SignalType, targetEmotion?: Emotion) => {
  if (!selectedCustomer.value || !canUseSignal()) return
  
  isLoading.value = true
  errorMessage.value = ''
  
  try {
    const request = {
      customerId: selectedCustomer.value.id,
      signalType: type,
      targetEmotion: targetEmotion
    }
    
    gameState.value = await gameApi.useSignal(request)
    showEmotionSelector.value = false
    selectedEmotion.value = null
  } catch (e) {
    errorMessage.value = '使用信号失败，请检查金币和耐心值'
    console.error(e)
  } finally {
    isLoading.value = false
  }
}

const settleRound = async () => {
  isLoading.value = true
  errorMessage.value = ''
  try {
    gameState.value = await gameApi.settleRound()
    isSettled.value = true
  } catch (e) {
    errorMessage.value = '结算失败'
    console.error(e)
  } finally {
    isLoading.value = false
  }
}

const selectCustomer = (customer: Customer) => {
  if (isSettled.value) return
  selectedCustomerId.value = customer.id
  showEmotionSelector.value = false
  selectedEmotion.value = null
}

const useEmotionSignal = (emotion: Emotion) => {
  useSignal(SignalType.EMOTION, emotion)
}

const getComboText = () => {
  if (!gameState.value) return '0'
  const combo = gameState.value.consecutiveBuys
  if (combo === 0) return '0'
  if (combo === 1) return '1次 (+60)'
  if (combo === 2) return '2次 (+80)'
  return `${combo}次 (+100)`
}

onMounted(async () => {
  await loadGameState()
  if (!gameState.value?.currentCustomers || gameState.value.currentCustomers.length === 0) {
    await startNewGame()
  }
})
</script>

<template>
  <div class="app">
    <!-- Header -->
    <div class="card header">
      <div class="stats">
        <div class="stat-item">
          <span class="stat-label">当前金币</span>
          <span class="stat-value gold">💰 {{ gameState?.gold || 0 }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">连击数</span>
          <span class="stat-value combo">🔥 {{ getComboText() }}</span>
        </div>
      </div>
      <div class="round-info">
        第 {{ gameState?.round || 0 }} 轮
      </div>
    </div>

    <!-- Error Message -->
    <div v-if="errorMessage" style="background: #fee2e2; color: #b91c1c; padding: 12px; border-radius: 8px; margin-bottom: 16px;">
      {{ errorMessage }}
    </div>

    <!-- Main Layout -->
    <div class="main-layout">
      <!-- Left: Customer List -->
      <div class="card">
        <h3 class="section-title">👥 顾客列表</h3>
        <div class="customer-list">
          <div
            v-for="customer in gameState?.currentCustomers"
            :key="customer.id"
            class="card customer-card"
            :class="{
              selected: customer.id === selectedCustomerId,
              'patience-zero': customer.patience <= 0
            }"
            @click="selectCustomer(customer)"
          >
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px;">
              <span style="font-weight: 600;">{{ customer.name }}</span>
              <span class="tag" :class="getPersonalityTagClass(customer.personality)">
                {{ getPersonalityLabel(customer.personality) }}
              </span>
            </div>
            <div class="detail-item">
              <span class="detail-label">购买概率</span>
              <div class="progress-bar">
                <div
                  class="progress-fill probability"
                  :style="{ width: customer.currentProbability + '%' }"
                ></div>
              </div>
              <span style="font-size: 12px; color: #6b7280;">{{ customer.currentProbability }}%</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">耐心值</span>
              <div class="progress-bar">
                <div
                  class="progress-fill"
                  :class="getPatienceClass(customer.patience)"
                  :style="{ width: customer.patience + '%' }"
                ></div>
              </div>
              <span style="font-size: 12px; color: #6b7280;">{{ customer.patience }} / 100</span>
            </div>
            <span class="tag" :class="getEmotionTagClass(customer.emotion)">
              {{ getEmotionLabel(customer.emotion) }}
            </span>
          </div>
        </div>
      </div>

      <!-- Middle: Customer Detail -->
      <div class="card">
        <h3 class="section-title">📋 顾客详情</h3>
        
        <template v-if="selectedCustomer()">
          <div class="detail-item">
            <span class="detail-label">姓名</span>
            <span class="detail-value">{{ selectedCustomer()?.name }}</span>
          </div>
          
          <div class="detail-item">
            <span class="detail-label">性格</span>
            <span class="tag" :class="getPersonalityTagClass(selectedCustomer()?.personality || '')">
              {{ getPersonalityLabel(selectedCustomer()?.personality || '') }}
            </span>
          </div>
          
          <div class="detail-item">
            <span class="detail-label">当前购买概率</span>
            <div class="progress-bar">
              <div
                class="progress-fill probability"
                :style="{ width: (selectedCustomer()?.currentProbability || 0) + '%' }"
              ></div>
            </div>
            <div style="display: flex; justify-content: space-between; font-size: 12px; color: #6b7280; margin-top: 4px;">
              <span>基础: {{ selectedCustomer()?.baseProbability }}%</span>
              <span>当前: {{ selectedCustomer()?.currentProbability }}%</span>
            </div>
          </div>
          
          <div class="detail-item">
            <span class="detail-label">情绪状态</span>
            <div style="margin-top: 8px;">
              <span class="tag" :class="getEmotionTagClass(selectedCustomer()?.emotion || '')">
                {{ getEmotionLabel(selectedCustomer()?.emotion || '') }}
              </span>
              <div style="font-size: 12px; color: #6b7280; margin-top: 8px;">
                <template v-if="selectedCustomer()?.emotion === 'CALM'">
                  冷静：最终概率不受随机影响
                </template>
                <template v-else-if="selectedCustomer()?.emotion === 'ANXIOUS'">
                  焦虑：最终概率 +15
                </template>
                <template v-else-if="selectedCustomer()?.emotion === 'IMPULSIVE'">
                  冲动：最终概率 ±20 随机波动
                </template>
              </div>
            </div>
          </div>
          
          <div class="detail-item">
            <span class="detail-label">耐心值</span>
            <div class="progress-bar">
              <div
                class="progress-fill"
                :class="getPatienceClass(selectedCustomer()?.patience || 0)"
                :style="{ width: (selectedCustomer()?.patience || 0) + '%' }"
              ></div>
            </div>
            <div style="font-size: 12px; color: #6b7280; margin-top: 4px;">
              {{ selectedCustomer()?.patience }} / 100
              <template v-if="selectedCustomer()?.patience === 0">
                <span style="color: #ef4444;">（耐心耗尽，强制离开）</span>
              </template>
            </div>
          </div>
        </template>
        
        <template v-else>
          <div class="no-selection">
            请在左侧选择一位顾客查看详情
          </div>
        </template>

        <!-- Results Section -->
        <div v-if="isSettled && gameState?.lastResults && gameState.lastResults.length > 0" class="results-section">
          <h3 class="section-title">📊 本轮结算</h3>
          <div v-for="result in gameState.lastResults" :key="result.customerId" class="result-item">
            <div>
              <span class="result-name">{{ result.name }}</span>
              <span class="tag" :class="getDecisionTagClass(result.decision)" style="margin-left: 8px;">
                {{ getDecisionLabel(result.decision) }}
              </span>
            </div>
            <span class="result-reward" :class="{ zero: result.reward === 0 }">
              {{ result.reward > 0 ? '+' : '' }}{{ result.reward }} 金币
            </span>
          </div>
        </div>
      </div>

      <!-- Right: Action Area -->
      <div class="card">
        <h3 class="section-title">🎮 操作区</h3>
        
        <template v-if="!isSettled">
          <div v-if="!selectedCustomer()" class="no-selection">
            请先选择一位顾客
          </div>
          
          <template v-else>
            <div class="action-area">
              <button
                class="btn btn-green"
                :disabled="!canUseSignal() || isLoading"
                @click="useSignal('INCREASE')"
              >
                ⬆️ +10 概率
              </button>
              
              <button
                class="btn btn-red"
                :disabled="!canUseSignal() || isLoading"
                @click="useSignal('DECREASE')"
              >
                ⬇️ -10 概率
              </button>
              
              <button
                class="btn btn-yellow"
                :disabled="!canUseSignal() || isLoading"
                @click="showEmotionSelector = !showEmotionSelector"
              >
                😐 改变情绪
              </button>
              
              <button
                class="btn btn-blue"
                :disabled="!canUseSignal() || isLoading"
                @click="useSignal('RANDOM')"
              >
                🎲 随机 ±20
              </button>
            </div>

            <!-- Emotion Selector -->
            <div v-if="showEmotionSelector" class="emotion-selector">
              <div style="font-size: 12px; font-weight: 500; margin-bottom: 8px;">选择目标情绪：</div>
              <div class="emotion-buttons">
                <button
                  class="btn emotion-btn"
                  :class="'tag-' + 'calm'.includes('calm') ? 'btn-green' : 'btn-primary'"
                  :disabled="isLoading"
                  @click="useEmotionSignal('CALM')"
                >
                  冷静
                </button>
                <button
                  class="btn emotion-btn btn-red"
                  :disabled="isLoading"
                  @click="useEmotionSignal('ANXIOUS')"
                >
                  焦虑
                </button>
                <button
                  class="btn emotion-btn btn-yellow"
                  :disabled="isLoading"
                  @click="useEmotionSignal('IMPULSIVE')"
                >
                  冲动
                </button>
              </div>
            </div>

            <div class="action-cost">
              💡 每次使用信号消耗：-10 金币，-10 耐心
            </div>

            <div class="footer-actions">
              <button
                class="btn btn-primary"
                :disabled="isLoading"
                @click="settleRound"
              >
                💰 结算本轮
              </button>
            </div>
          </template>
        </template>

        <template v-else>
          <div style="text-align: center; padding: 20px;">
            <div style="font-size: 18px; font-weight: 600; margin-bottom: 16px;">
              🎉 本轮已结算
            </div>
            <div style="margin-bottom: 16px; color: #6b7280;">
              <div>当前金币：<span style="color: #f59e0b; font-weight: 600;">{{ gameState?.gold }}</span></div>
              <div>连击数：<span style="color: #ef4444; font-weight: 600;">{{ getComboText() }}</span></div>
            </div>
            <button
              class="btn btn-primary"
              style="width: 100%;"
              :disabled="isLoading"
              @click="nextRound"
            >
              🎲 下一轮
            </button>
          </div>
        </template>

        <div class="footer-actions" style="margin-top: 24px;">
          <button
            class="btn btn-blue"
            style="flex: 1;"
            :disabled="isLoading"
            @click="startNewGame"
          >
            🔄 重新开始
          </button>
        </div>
      </div>
    </div>

    <!-- Decision Rules Info -->
    <div class="card" style="margin-top: 20px;">
      <h3 class="section-title">📖 游戏规则</h3>
      <div style="display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px;">
        <div>
          <div style="font-weight: 600; margin-bottom: 8px;">🎯 决策判定</div>
          <div style="font-size: 13px; color: #6b7280; line-height: 1.8;">
            <div>最终概率 = 当前概率 + 情绪影响</div>
            <div>≥ 70% → 购买 (+60~+100)</div>
            <div>30~69% → 观望 (+15)</div>
            <div>＜ 30% → 离开 (+0)</div>
            <div>耐心 = 0 → 强制离开</div>
          </div>
        </div>
        <div>
          <div style="font-weight: 600; margin-bottom: 8px;">😊 情绪影响</div>
          <div style="font-size: 13px; color: #6b7280; line-height: 1.8;">
            <div><span class="tag tag-calm">冷静</span>：稳定，无随机</div>
            <div><span class="tag tag-anxious">焦虑</span>：+15 概率</div>
            <div><span class="tag tag-impulsive">冲动</span>：±20 随机</div>
          </div>
        </div>
        <div>
          <div style="font-weight: 600; margin-bottom: 8px;">🔥 连击收益</div>
          <div style="font-size: 13px; color: #6b7280; line-height: 1.8;">
            <div>连续购买收益递增：</div>
            <div>第1次 → +60</div>
            <div>第2次 → +80</div>
            <div>第3次及以上 → +100</div>
            <div>中断（观望/离开）则重置</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.app {
  max-width: 1400px;
  margin: 0 auto;
}
</style>
