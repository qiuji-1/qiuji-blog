<!-- 全站外壳：秋霁、导航、纸面纹理，以及右下角的桌宠。 -->
<script setup>
import { onMounted, onBeforeUnmount, ref } from 'vue'
import { useRoute } from 'vue-router'
import DesktopPet from './components/DesktopPet.vue'

const route = useRoute()
const theme = ref('light')
const scrolled = ref(false)
const links = [
  { to: '/works', label: '作品' },
  { to: '/notes', label: '笔记' },
  { to: '/life', label: '生活' },
  { to: '/about', label: '关于我' },
]

function current(path) {
  return route.path === path
}

function toggleTheme() {
  theme.value = theme.value === 'dark' ? 'light' : 'dark'
  document.documentElement.dataset.theme = theme.value
}

function onScroll() {
  scrolled.value = window.scrollY > 8
}

onMounted(() => {
  document.documentElement.dataset.theme = theme.value
  document.documentElement.classList.add('js')
  window.addEventListener('scroll', onScroll, { passive: true })
})

onBeforeUnmount(() => {
  window.removeEventListener('scroll', onScroll)
})
</script>

<template>
  <div class="quiet-marks" aria-hidden="true">
    <svg class="mark mark-leaf" viewBox="0 0 48 48">
      <path d="M8 36c8-18 18-26 32-30-2 14-8 24-20 32-4 2-8 1-12-2z" fill="currentColor" />
      <path d="M16 34c4-8 10-14 18-18" fill="none" stroke="currentColor" stroke-width="1.2" />
    </svg>
    <span class="mark mark-mist"></span>
    <span class="mark mark-mint"></span>
  </div>
  <div class="site">
    <header class="nav" :class="{ 'is-scrolled': scrolled }">
      <div class="wrap nav-inner">
        <router-link class="logo" to="/">秋霁</router-link>
        <nav class="nav-links" aria-label="页面">
          <router-link
            v-for="link in links"
            :key="link.to"
            :to="link.to"
            :aria-current="current(link.to) ? 'page' : undefined"
          >
            {{ link.label }}
          </router-link>
          <button class="theme-btn" type="button" aria-label="切换深浅色" @click="toggleTheme">
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round">
              <circle cx="12" cy="12" r="4.2" />
              <path d="M12 2.6v2.2M12 19.2v2.2M2.6 12h2.2M19.2 12h2.2M5.4 5.4l1.6 1.6M17 17l1.6 1.6M18.6 5.4 17 7M7 17l-1.6 1.6" />
            </svg>
          </button>
        </nav>
      </div>
    </header>
    <main>
      <router-view />
    </main>
    <DesktopPet />
  </div>
</template>
