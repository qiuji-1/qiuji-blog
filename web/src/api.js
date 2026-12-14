async function getJson(url) {
  const res = await fetch(url)
  const data = await res.json().catch(() => null)
  if (!res.ok) {
    const error = new Error(data?.message || '没有载入')
    error.messageText = data?.message || '没有载入'
    throw error
  }
  return data
}

// 首页调用，返回昵称和短介绍
export function fetchHome() {
  return getJson('/api/home')
}

// 关于页调用，返回完整介绍
export function fetchAbout() {
  return getJson('/api/about')
}

// 首页调用，返回皮肤名称和正面图路径
export function fetchSkin() {
  return getJson('/api/skin')
}

// 作品页和首页调用，返回作品名、链接和一句说明
export function fetchWorks() {
  return getJson('/api/works')
}

// 笔记列表页和首页调用，只返回标题、日期、摘要
export function fetchNotes() {
  return getJson('/api/notes')
}

// 生活列表页调用，只返回标题、日期、摘要
export function fetchLife() {
  return getJson('/api/life')
}

// 文章页调用，按 id 返回正文；没有这条就返回明确错误
export function fetchArticle(id) {
  return getJson(`/api/articles/${id}`)
}
