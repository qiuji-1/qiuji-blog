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

let press = null
let blinkLoop = 0
let waveTimer = 0
let raf = 0

function blink() {
  if (press?.dragging || hidden.value) return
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
  if (hidden.value || press?.dragging) return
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
  if (!pet.value || press || hidden.value) return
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

function unrotatedOrigin() {
  const node = pet.value
  const prev = node.style.rotate
  node.style.rotate = '0deg'
  const rect = node.getBoundingClientRect()
  node.style.rotate = prev
  return { left: rect.left, top: rect.top }
}

function place(left, top) {
  const node = pet.value
  const maxX = window.innerWidth - node.offsetWidth - 4
  const maxY = window.innerHeight - node.offsetHeight - 4
  node.style.right = 'auto'
  node.style.bottom = 'auto'
  node.style.left = `${Math.min(Math.max(left, 4), Math.max(4, maxX))}px`
  node.style.top = `${Math.min(Math.max(top, 4), Math.max(4, maxY))}px`
}

function onDown(event) {
  if (event.button !== 0) return
  if (event.target.closest('.pet-menu') || event.target.closest('.pet-tab')) return
  closeMenu()
  const origin = unrotatedOrigin()
  press = {
    x: event.clientX,
    y: event.clientY,
    left: origin.left,
    top: origin.top,
    dragging: false,
  }
  window.addEventListener('pointermove', onDrag)
  window.addEventListener('mousemove', onDrag)
  window.addEventListener('pointerup', onUp)
  window.addEventListener('mouseup', onUp)
}

function onDrag(event) {
  if (!press) return
  const dx = event.clientX - press.x
  const dy = event.clientY - press.y
  if (!press.dragging) {
    if (Math.hypot(dx, dy) < 6) return
    press.dragging = true
    pet.value.classList.add('is-drag')
    pet.value.style.rotate = '0deg'
  }
  place(press.left + dx, press.top + dy)
}

function endPress(event) {
  if (!press) return
  if (event && event.type === 'pointerup' && event.button !== 0) return
  window.removeEventListener('pointermove', onDrag)
  window.removeEventListener('mousemove', onDrag)
  window.removeEventListener('pointerup', onUp)
  window.removeEventListener('mouseup', onUp)
  const wasDrag = press.dragging
  press = null
  pet.value.classList.remove('is-drag')
  if (!wasDrag && !hidden.value) showHappy()
}

function onUp(event) {
  endPress(event)
}

function onContext(event) {
  const onPet = event.target.closest?.('.pet') || event.target.closest?.('.pet-tab')
  if (!onPet) return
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

function showAgain() {
  hidden.value = false
  if (!pet.value) return
  pet.value.style.left = 'auto'
  pet.value.style.top = 'auto'
  pet.value.style.right = '26px'
  pet.value.style.bottom = '12px'
  pet.value.style.rotate = ''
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
  window.removeEventListener('mousemove', onDrag)
  window.removeEventListener('pointerup', onUp)
  window.removeEventListener('mouseup', onUp)
  clearTimeout(blinkLoop)
  clearTimeout(waveTimer)
  clearTimeout(happyTimer)
  cancelAnimationFrame(raf)
})
</script>

<template>
  <button v-show="hidden" class="pet-tab" type="button" @click="showAgain" @contextmenu="onContext">桌宠</button>
  <div
    v-show="!hidden"
    ref="pet"
    class="pet"
    :style="{ width: `${width}px` }"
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
