<!-- 桌宠：薄荷雾 Q 版。点击、拖动、双击回位。待机是做工作台再收起来。 -->
<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'

const pet = ref(null)
const bubble = ref(null)
const phase = ref('rest')
const planks = ref(0)
const blinking = ref(false)
const waving = ref(false)
const hopping = ref(false)
const bubbleOn = ref(false)
const bubbleText = ref('')

const lines = ['你好呀', '今天也在写代码', '记得喝水', '要不要看看笔记？', '别熬夜了', '工作台收好了']

let dragging = false
let moved = false
let offX = 0
let offY = 0
let timers = []
let craftLoop = 0
let blinkLoop = 0
let waveLoop = 0
let bubbleTimer = 0
let hopTimer = 0
let raf = 0

function later(fn, ms) {
  const id = setTimeout(fn, ms)
  timers.push(id)
  return id
}

function clearCraft() {
  timers.forEach((id) => clearTimeout(id))
  timers = []
}

function say(text) {
  bubbleText.value = text
  bubbleOn.value = true
  clearTimeout(bubbleTimer)
  bubbleTimer = setTimeout(() => {
    bubbleOn.value = false
  }, 2200)
}

function popHeart() {
  const node = pet.value
  if (!node) return
  const heart = document.createElement('span')
  heart.className = 'pet-heart'
  heart.style.left = `${40 + Math.random() * 22}%`
  node.appendChild(heart)
  setTimeout(() => heart.remove(), 1000)
}

function hop() {
  hopping.value = false
  requestAnimationFrame(() => {
    hopping.value = true
    clearTimeout(hopTimer)
    hopTimer = setTimeout(() => {
      hopping.value = false
    }, 680)
  })
}

function wave(hold = 1500) {
  waving.value = true
  clearTimeout(waveLoop)
  waveLoop = setTimeout(() => {
    waving.value = false
  }, hold)
}

function blink() {
  if (dragging || waving.value) return
  blinking.value = true
  setTimeout(() => {
    blinking.value = false
  }, 160)
}

function scheduleBlink() {
  clearTimeout(blinkLoop)
  blinkLoop = setTimeout(() => {
    blink()
    scheduleBlink()
  }, 2200 + Math.random() * 2600)
}

function runCraft() {
  if (dragging) return
  clearCraft()
  phase.value = 'lean'
  planks.value = 0
  later(() => {
    phase.value = 'build'
    let n = 0
    const drop = () => {
      n += 1
      planks.value = n
      if (n < 4) later(drop, 320)
      else {
        later(() => {
          phase.value = 'hold'
          later(() => {
            phase.value = 'away'
            if (Math.random() > 0.55) say('工作台收好了')
            later(() => {
              phase.value = 'rest'
              planks.value = 0
            }, 700)
          }, 900)
        }, 280)
      }
    }
    later(drop, 180)
  }, 420)
}

function scheduleCraft() {
  clearInterval(craftLoop)
  runCraft()
  craftLoop = setInterval(runCraft, 9200)
}

function onMove(event) {
  if (!pet.value || dragging) return
  cancelAnimationFrame(raf)
  raf = requestAnimationFrame(() => {
    const rect = pet.value.getBoundingClientRect()
    const dx = event.clientX - (rect.left + rect.width / 2)
    const dy = event.clientY - (rect.top + rect.height * 0.6)
    const distance = Math.hypot(dx, dy) || 1
    const near = Math.max(0, 1 - distance / 430)
    const lean = (dx / distance) * 7 * near
    pet.value.style.transform = `rotate(${lean.toFixed(2)}deg) translate(${(lean * 0.9).toFixed(1)}px, ${(Math.abs(lean) * 0.2).toFixed(1)}px)`
  })
}

function onDown(event) {
  dragging = true
  moved = false
  pet.value.classList.add('is-drag')
  pet.value.setPointerCapture(event.pointerId)
  const rect = pet.value.getBoundingClientRect()
  offX = event.clientX - rect.left
  offY = event.clientY - rect.top
  pet.value.style.right = 'auto'
  pet.value.style.bottom = 'auto'
  pet.value.style.left = `${rect.left}px`
  pet.value.style.top = `${rect.top}px`
  pet.value.style.transform = 'none'
}

function onDrag(event) {
  if (!dragging) return
  const maxX = window.innerWidth - pet.value.offsetWidth - 4
  const maxY = window.innerHeight - pet.value.offsetHeight - 4
  const x = Math.min(Math.max(event.clientX - offX, 4), Math.max(4, maxX))
  const y = Math.min(Math.max(event.clientY - offY, 4), Math.max(4, maxY))
  if (Math.abs(x - parseFloat(pet.value.style.left)) > 2 || Math.abs(y - parseFloat(pet.value.style.top)) > 2) {
    moved = true
  }
  pet.value.style.left = `${x}px`
  pet.value.style.top = `${y}px`
}

function onUp() {
  if (!dragging) return
  dragging = false
  pet.value.classList.remove('is-drag')
  if (!moved) {
    hop()
    popHeart()
    wave(1600)
    say(lines[Math.floor(Math.random() * lines.length)])
  }
}

function onDouble() {
  pet.value.style.left = 'auto'
  pet.value.style.top = 'auto'
  pet.value.style.right = '26px'
  pet.value.style.bottom = '12px'
  pet.value.style.transform = ''
  say('回来了')
}

function onHide() {
  if (document.hidden) {
    clearTimeout(blinkLoop)
    clearCraft()
    clearInterval(craftLoop)
  } else {
    scheduleBlink()
    scheduleCraft()
  }
}

onMounted(() => {
  window.addEventListener('mousemove', onMove, { passive: true })
  document.addEventListener('visibilitychange', onHide)
  scheduleBlink()
  scheduleCraft()
})

onBeforeUnmount(() => {
  window.removeEventListener('mousemove', onMove)
  document.removeEventListener('visibilitychange', onHide)
  clearCraft()
  clearInterval(craftLoop)
  clearTimeout(blinkLoop)
  clearTimeout(waveLoop)
  clearTimeout(bubbleTimer)
  clearTimeout(hopTimer)
  cancelAnimationFrame(raf)
})
</script>

<template>
  <div
    ref="pet"
    class="pet"
    title="点我一下 · 拖我走 · 双击回原位"
    @pointerdown="onDown"
    @pointermove="onDrag"
    @pointerup="onUp"
    @pointercancel="onUp"
    @dblclick="onDouble"
    @pointerenter="wave(1200)"
  >
    <span ref="bubble" class="pet-bubble" :class="{ 'is-show': bubbleOn }">{{ bubbleText }}</span>
    <div class="pet-stage" :class="[phase, { waving, hopping }]">
      <div class="craft" :data-phase="phase" aria-hidden="true">
        <div class="craft-table">
          <i v-for="n in planks" :key="n" class="plank"></i>
        </div>
      </div>
      <img class="pet-img" src="/pets/pet-chibi.png" alt="薄荷雾，穿印着镐子的衣服" />
      <span class="lids" :class="{ on: blinking }" aria-hidden="true"><i></i><i></i></span>
    </div>
  </div>
</template>
