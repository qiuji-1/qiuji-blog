import { createRouter, createWebHistory } from 'vue-router'
import HomePage from './pages/HomePage.vue'
import WorksPage from './pages/WorksPage.vue'
import NotesPage from './pages/NotesPage.vue'
import LifePage from './pages/LifePage.vue'
import AboutPage from './pages/AboutPage.vue'
import ArticlePage from './pages/ArticlePage.vue'

export const router = createRouter({
  history: createWebHistory(),
  scrollBehavior() {
    return { top: 0 }
  },
  routes: [
    { path: '/', component: HomePage },
    { path: '/works', component: WorksPage },
    { path: '/notes', component: NotesPage },
    { path: '/life', component: LifePage },
    { path: '/about', component: AboutPage },
    { path: '/articles/:id', component: ArticlePage },
  ],
})
