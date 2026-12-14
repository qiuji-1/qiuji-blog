<!-- 全站外壳：站名秋霁，以及到首页、作品、笔记、生活、关于的导航。 -->
<script setup>
import { useRoute } from 'vue-router'

const route = useRoute()
const links = [
  { to: '/', label: '首页' },
  { to: '/works', label: '作品' },
  { to: '/notes', label: '笔记' },
  { to: '/life', label: '生活' },
  { to: '/about', label: '关于' },
]

function current(path) {
  if (path === '/') return route.path === '/'
  return route.path === path
}
</script>

<template>
  <div class="site">
    <header class="site-header">
      <router-link class="brand" to="/">秋霁</router-link>
      <nav class="nav" aria-label="页面">
        <router-link
          v-for="link in links"
          :key="link.to"
          :to="link.to"
          :aria-current="current(link.to) ? 'page' : undefined"
        >
          {{ link.label }}
        </router-link>
      </nav>
    </header>
    <main>
      <router-view />
    </main>
    <footer class="site-footer">秋霁</footer>
  </div>
</template>
