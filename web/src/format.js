// 把 2026-11-02 显示成 2026年11月2日
export function zhDate(iso) {
  if (!iso) return ''
  const [year, month, day] = iso.split('-')
  return `${year}年${Number(month)}月${Number(day)}日`
}
