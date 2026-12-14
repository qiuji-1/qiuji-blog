import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 浏览器只打到本站。笔记、生活、文章、作品进内容服务；首页、关于、皮肤进站点服务。
const content = process.env.CONTENT_URL || 'http://127.0.0.1:8081'
const site = process.env.SITE_URL || 'http://127.0.0.1:8082'

const proxy = {
  '/api/notes': { target: content, changeOrigin: true },
  '/api/life': { target: content, changeOrigin: true },
  '/api/articles': { target: content, changeOrigin: true },
  '/api/works': { target: content, changeOrigin: true },
  '/api/home': { target: site, changeOrigin: true },
  '/api/about': { target: site, changeOrigin: true },
  '/api/skin': { target: site, changeOrigin: true },
}

export default defineConfig({
  plugins: [vue()],
  server: { proxy, host: true, port: 5173 },
  preview: { proxy, host: true, port: 5173 },
})
