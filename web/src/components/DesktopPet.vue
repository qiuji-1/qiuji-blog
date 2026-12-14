<!-- 桌宠：薄荷雾。左键点按像敲木鱼，左键拖动。右键菜单：回到原位、收起、调整大小。 -->
<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'

const pet = ref(null)
const stage = ref(null)
const blinking = ref(false)
const waving = ref(false)
const happy = ref(false)
const hidden = ref(false)
const menu = ref(false)
const sizing = ref(false)
const menuX = ref(0)
const menuY = ref(0)
const width = ref(118)

let dragging = false
let moved = false
let offX = 0
let offY = 0
let blinkLoop = 0
let waveTimer = 0
let raf = 0

function blink() {
  if (dragging || hidden.value) return
  blinking.value = true
  setTimeout(() => {
    blinking.value = false
  }, 140)
}

function scheduleBlink() {
  clearTimeout(blinkLoop)
  blinkLoop = setTimeout(() => {
    blink()
    scheduleBlink()
  }, 2400 + Math.random() * 2200)
}

function wave(hold = 900) {
  if (hidden.value || dragging) return
  waving.value = true
  clearTimeout(waveTimer)
  waveTimer = setTimeout(() => {
    waving.value = false
  }, hold)
}

let happyTimer = 0

function popHeart() {
  const node = pet.value
  if (!node) return
  const heart = document.createElement('span')
  heart.className = 'pet-heart'
  heart.style.left = `${38 + Math.random() * 24}%`
  node.appendChild(heart)
  setTimeout(() => heart.remove(), 950)
}

function showHappy() {
  happy.value = false
  requestAnimationFrame(() => {
    happy.value = true
    clearTimeout(happyTimer)
    happyTimer = setTimeout(() => {
      happy.value = false
    }, 560)
  })
  popHeart()
  popHeart()
}

function closeMenu() {
  menu.value = false
  sizing.value = false
}

function onMove(event) {
  if (!pet.value || dragging || hidden.value) return
  cancelAnimationFrame(raf)
  raf = requestAnimationFrame(() => {
    const rect = pet.value.getBoundingClientRect()
    const dx = event.clientX - (rect.left + rect.width / 2)
    const dy = event.clientY - (rect.top + rect.height * 0.6)
    const distance = Math.hypot(dx, dy) || 1
    const near = Math.max(0, 1 - distance / 430)
    const lean = (dx / distance) * 6 * near
    pet.value.style.rotate = `${lean.toFixed(2)}deg`
  })
}

function onDown(event) {
  if (event.button !== 0) return
  if (event.target.closest('.pet-menu')) return
  closeMenu()
  dragging = true
  moved = false
  pet.value.classList.add('is-drag')
  const rect = pet.value.getBoundingClientRect()
  offX = event.clientX - rect.left
  offY = event.clientY - rect.top
  pet.value.style.right = 'auto'
  pet.value.style.bottom = 'auto'
  pet.value.style.left = `${rect.left}px`
  pet.value.style.top = `${rect.top}px`
  window.addEventListener('pointermove', onDrag)
  window.addEventListener('pointerup', onUp)
}

function onDrag(event) {
  if (!dragging) return
  const maxX = window.innerWidth - pet.value.offsetWidth - 4
  const maxY = window.innerHeight - pet.value.offsetHeight - 4
  const x = Math.min(Math.max(event.clientX - offX, 4), Math.max(4, maxX))
  const y = Math.min(Math.max(event.clientY - offY, 4), Math.max(4, maxY))
  if (Math.abs(x - parseFloat(pet.value.style.left)) > 3 || Math.abs(y - parseFloat(pet.value.style.top)) > 3) {
    moved = true
  }
  pet.value.style.left = `${x}px`
  pet.value.style.top = `${y}px`
}

function onUp(event) {
  if (!dragging || (event.button !== undefined && event.button !== 0)) return
  window.removeEventListener('pointermove', onDrag)
  window.removeEventListener('pointerup', onUp)
  dragging = false
  pet.value.classList.remove('is-drag')
  if (!moved && !hidden.value) showHappy()
}

function onContext(event) {
  if (!pet.value?.contains(event.target)) return
  event.preventDefault()
  menuX.value = Math.min(event.clientX, window.innerWidth - 148)
  menuY.value = Math.min(event.clientY, window.innerHeight - 160)
  menu.value = true
  sizing.value = false
}

function goHome() {
  hidden.value = false
  width.value = 118
  pet.value.style.left = 'auto'
  pet.value.style.top = 'auto'
  pet.value.style.right = '26px'
  pet.value.style.bottom = '12px'
  pet.value.style.rotate = ''
  closeMenu()
}

function putAway() {
  hidden.value = true
  closeMenu()
}

function setSize(next) {
  width.value = next
  closeMenu()
}

function onDocDown(event) {
  if (!event.target.closest('.pet-menu') && event.button === 0) closeMenu()
}

onMounted(() => {
  window.addEventListener('mousemove', onMove, { passive: true })
  window.addEventListener('contextmenu', onContext)
  document.addEventListener('pointerdown', onDocDown)
  scheduleBlink()
})

onBeforeUnmount(() => {
  window.removeEventListener('mousemove', onMove)
  window.removeEventListener('contextmenu', onContext)
  document.removeEventListener('pointerdown', onDocDown)
  window.removeEventListener('pointermove', onDrag)
  window.removeEventListener('pointerup', onUp)
  clearTimeout(blinkLoop)
  clearTimeout(waveTimer)
  clearTimeout(happyTimer)
  cancelAnimationFrame(raf)
})
</script>

<template>
  <div
    ref="pet"
    class="pet"
    :class="{ 'is-away': hidden }"
    :style="{ width: hidden ? '36px' : `${width}px` }"
    title="左键敲一下，按住拖动"
    @pointerdown="onDown"
    @pointermove="onDrag"
    @pointerup="onUp"
    @pointercancel="onUp"
    @pointerenter="wave(900)"
    @contextmenu="onContext"
  >
    <div ref="stage" class="pet-stage" :class="{ waving, happy }">
      <img class="pet-img" src="/pets/pet-chibi.png" alt="薄荷雾" />
      <span class="lids" :class="{ on: blinking }" aria-hidden="true"><i></i><i></i></span>
    </div>
  </div>
  <Teleport to="body">
    <ul v-if="menu" class="pet-menu" :style="{ left: `${menuX}px`, top: `${menuY}px` }" @pointerdown.stop @contextmenu.prevent>
      <li><button type="button" @click="goHome">回到原位</button></li>
      <li><button type="button" @click="putAway">收起</button></li>
      <li>
        <button type="button" @click="sizing = !sizing">调整大小</button>
        <div v-if="sizing" class="pet-sizes">
          <button type="button" @click="setSize(88)">小</button>
          <button type="button" @click="setSize(118)">中</button>
          <button type="button" @click="setSize(156)">大</button>
        </div>
      </li>
    </ul>
  </Teleport>
</template>
