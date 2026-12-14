<!-- 风带：沿用参考里的天空、云和草，先不改方向。 -->
<script setup>
import { onMounted } from 'vue'

onMounted(() => {
  const svg = document.getElementById('windSvg')
  const layer = document.getElementById('windGrass')
  const fluff = document.getElementById('windFluff')
  if (!svg || !layer) return
  const NS = 'http://www.w3.org/2000/svg'
  let seed = 20261214
  const rnd = () => {
    seed = (seed + 0x6d2b79f5) | 0
    let t = Math.imul(seed ^ (seed >>> 15), 1 | seed)
    t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296
  }
  const el = (tag, attrs) => {
    const node = document.createElementNS(NS, tag)
    for (const key in attrs) node.setAttribute(key, attrs[key])
    return node
  }
  const narrow = window.innerWidth < 760
  const groundY = (x) => 202 + Math.sin(x / 205) * 11 + Math.sin(x / 76 + 2.1) * 4
  const bladePath = (x, y, h, lean, w) => {
    const tip = lean * h
    const n = (value) => value.toFixed(1)
    return `M${n(x)} ${n(y)}C${n(x - w)} ${n(y - h * 0.34)} ${n(x + tip - w * 0.66)} ${n(y - h * 0.72)} ${n(x + tip)} ${n(y - h)}C${n(x + tip + w * 0.66)} ${n(y - h * 0.72)} ${n(x + w)} ${n(y - h * 0.34)} ${n(x)} ${n(y)}Z`
  }
  const swayOpts = (group, base, spread) => {
    group.style.setProperty('--sd', `${(base + rnd() * spread).toFixed(2)}s`)
    group.style.setProperty('--sdl', `${(-rnd() * 2.6).toFixed(2)}s`)
  }
  const blades = narrow ? 150 : 340
  for (let i = 0; i < blades; i += 1) {
    const x = 6 + ((i + rnd() * 0.95) / blades) * 1048
    const y = groundY(x) + 7 - rnd() * 14
    const depth = Math.min(1, Math.max(0, (y - 192) / 30))
    const height = 9 + Math.pow(rnd(), 1.7) * 44 + depth * 12
    const lean = (rnd() - 0.5) * 1.5
    const path = el('path', {
      d: bladePath(x, y, height, lean, Math.max(1.2, height * 0.105)),
      fill: rnd() > 0.62 ? 'var(--leaf)' : 'var(--leaf-mid)',
      opacity: (0.42 + depth * 0.34 + rnd() * 0.2).toFixed(2),
    })
    if (depth > 0.3) {
      path.setAttribute('class', 'blade')
      path.style.setProperty('--sd', `${(2 + rnd() * 2.2).toFixed(2)}s`)
      path.style.setProperty('--sdl', `${(-rnd() * 2.8).toFixed(2)}s`)
    }
    layer.appendChild(path)
  }
  const flowers = narrow ? 7 : 18
  for (let i = 0; i < flowers; i += 1) {
    const x = 20 + rnd() * 1020
    const y = groundY(x) + 2
    const depth = Math.min(1, Math.max(0, (y - 192) / 30))
    const height = 40 + rnd() * 22 + depth * 10
    const shell = el('g', { transform: `translate(${x.toFixed(1)} ${y.toFixed(1)})` })
    const group = el('g', { class: 'tuft' })
    swayOpts(group, 3, 2)
    group.appendChild(el('path', {
      d: `M0 0C-1.4 ${-height * 0.4} -1 ${-height * 0.7} .6 ${-height}`,
      stroke: 'var(--leaf)',
      'stroke-width': 1.1,
      fill: 'none',
      'stroke-linecap': 'round',
    }))
    const head = el('g', { transform: `translate(0.6 ${-height})` })
    const radius = 4.4 + rnd() * 1.9
    for (let k = 0; k < 5; k += 1) {
      const angle = (Math.PI * 2 * k) / 5 - Math.PI / 2
      head.appendChild(el('circle', {
        cx: (Math.cos(angle) * radius).toFixed(2),
        cy: (Math.sin(angle) * radius).toFixed(2),
        r: (radius * 0.82).toFixed(2),
        fill: 'var(--card)',
        opacity: '.95',
      }))
    }
    head.appendChild(el('circle', { r: (radius * 0.55).toFixed(2), fill: 'var(--sun)', opacity: '.9' }))
    group.appendChild(head)
    shell.appendChild(group)
    layer.appendChild(shell)
  }
  if (fluff) {
    const count = narrow ? 6 : 12
    for (let i = 0; i < count; i += 1) {
      const group = el('g', { class: 'fl' })
      group.style.setProperty('--ft', `${(10 + rnd() * 11).toFixed(1)}s`)
      group.style.setProperty('--fd', `${(-rnd() * 16).toFixed(1)}s`)
      group.style.setProperty('--fy', `${(46 + rnd() * 96).toFixed(0)}px`)
      if (rnd() > 0.42) {
        group.appendChild(el('ellipse', {
          rx: 4.2,
          ry: 1.9,
          fill: 'var(--leaf)',
          transform: `rotate(${(rnd() * 40 - 20).toFixed(0)})`,
        }))
      } else {
        group.appendChild(el('circle', { r: 1.9, fill: 'var(--cloud)', opacity: '.95' }))
      }
      fluff.appendChild(group)
    }
  }
})
</script>

<template>
  <div class="windband" aria-hidden="true">
    <svg id="windSvg" viewBox="0 0 1060 262" preserveAspectRatio="xMidYMax meet">
      <defs>
        <linearGradient id="skyFade" x1="0" y1="0" x2="0" y2="1">
          <stop class="g-mist-0" offset="0" />
          <stop class="g-mist-2" offset=".52" />
          <stop class="g-mist-3" offset=".92" />
        </linearGradient>
        <linearGradient id="hillFade" x1="0" y1="0" x2="0" y2="1">
          <stop class="g-mist-2" offset="0" />
          <stop class="g-mist-0" offset="1" />
        </linearGradient>
        <linearGradient id="midSlope" x1="0" y1="0" x2="0" y2="1">
          <stop class="g-mint-1" offset="0" />
          <stop class="g-mint-0" offset="1" />
        </linearGradient>
        <linearGradient id="nearSlope" x1="0" y1="0" x2="0" y2="1">
          <stop class="g-leaf-1" offset="0" />
          <stop class="g-leaf-0" offset="1" />
        </linearGradient>
      </defs>
      <rect x="0" y="0" width="1060" height="196" fill="url(#skyFade)" />
      <path d="M0 158c86-26 158-8 244 8s150 22 236 4 128-34 212-22 154 34 214 24 96-14 154-26v116H0z" fill="url(#hillFade)" opacity=".5" />
      <g>
        <g class="drift" style="--dt:26s;--dx1:-16px;--dx2:34px">
          <ellipse cx="172" cy="86" rx="46" ry="12" fill="var(--mist)" opacity=".7" />
          <ellipse cx="150" cy="70" rx="36" ry="19" fill="var(--cloud)" />
          <ellipse cx="186" cy="56" rx="28" ry="25" fill="var(--cloud)" />
          <ellipse cx="216" cy="70" rx="30" ry="17" fill="var(--cloud)" />
          <rect x="116" y="68" width="130" height="21" rx="10.5" fill="var(--cloud)" />
        </g>
        <g class="drift" style="--dt:35s;--dx1:-8px;--dx2:16px">
          <ellipse cx="604" cy="52" rx="34" ry="9" fill="var(--mist)" opacity=".55" />
          <ellipse cx="588" cy="42" rx="25" ry="14" fill="var(--cloud)" opacity=".92" />
          <ellipse cx="616" cy="32" rx="19" ry="17" fill="var(--cloud)" opacity=".92" />
          <ellipse cx="638" cy="44" rx="21" ry="11" fill="var(--cloud)" opacity=".92" />
          <rect x="564" y="42" width="90" height="14" rx="7" fill="var(--cloud)" opacity=".92" />
        </g>
        <g class="drift" style="--dt:20s;--dx1:-22px;--dx2:40px">
          <ellipse cx="890" cy="112" rx="30" ry="8" fill="var(--mist)" opacity=".6" />
          <ellipse cx="878" cy="102" rx="22" ry="13" fill="var(--cloud)" opacity=".95" />
          <ellipse cx="902" cy="92" rx="17" ry="15" fill="var(--cloud)" opacity=".95" />
          <ellipse cx="922" cy="104" rx="19" ry="11" fill="var(--cloud)" opacity=".95" />
          <rect x="856" y="102" width="82" height="13" rx="6.5" fill="var(--cloud)" opacity=".95" />
        </g>
      </g>
      <g stroke="var(--leaf)" fill="none" stroke-linecap="round" opacity=".55">
        <path class="flow" d="M196 128c36-13 72 11 108 2s74-16 112-4" stroke-width="2.1" stroke-dasharray="36 12" />
        <path class="flow flow-2" d="M604 86c28-9 56 8 84 1s56-11 86-2" stroke-width="1.6" stroke-dasharray="26 10" />
        <path class="flow flow-3" d="M52 146c24-7 48 6 72 1" stroke-width="1.2" stroke-dasharray="18 8" />
        <path class="flow flow-2" d="M868 148c20-6 40 5 60 1" stroke-width="1.2" stroke-dasharray="16 8" />
      </g>
      <path d="M0 172c88-18 172 6 260 4s180-20 270-12 180 24 270 18 176-14 260-8v88H0z" fill="url(#midSlope)" />
      <path d="M0 198c106-14 200 8 306 4s200-16 302-10 200 20 302 14 92-4 150-2v58H0z" fill="url(#nearSlope)" opacity=".95" />
      <g id="windGrass"></g>
      <g id="windFluff"></g>
    </svg>
  </div>
</template>
