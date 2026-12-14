<!-- 这一页显示：一篇笔记或生活的正文。编号不存在时，在原处显示错误。 -->
<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { fetchArticle } from '../api'
import { zhDate } from '../format'

const route = useRoute()
const article = ref(null)
const error = ref('')

const paragraphs = computed(() =>
  (article.value?.body || '')
    .split(/\n{2,}/)
    .map((part) => part.trim())
    .filter(Boolean),
)

async function load(id) {
  article.value = null
  error.value = ''
  document.title = '文章 · 秋霁'
  try {
    article.value = await fetchArticle(id)
    document.title = `${article.value.title} · 秋霁`
  } catch (err) {
    error.value = err.messageText || '找不到这篇文章'
    document.title = '找不到这篇文章 · 秋霁'
  }
}

watch(() => route.params.id, (id) => load(id), { immediate: true })
</script>

<template>
  <div class="page-article">
    <p v-if="error" class="missing">{{ error }}</p>
    <template v-else-if="article">
      <p class="kicker">{{ article.category === 'life' ? '生活' : '笔记' }}</p>
      <h1>{{ article.title }}</h1>
      <time :datetime="article.publishedOn">{{ zhDate(article.publishedOn) }}</time>
      <div class="article-body">
        <p v-for="(paragraph, index) in paragraphs" :key="index">{{ paragraph }}</p>
      </div>
      <router-link class="back" :to="article.category === 'life' ? '/life' : '/notes'">返回</router-link>
    </template>
  </div>
</template>
