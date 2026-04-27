/** 解析选择题 options JSON，按键名排序 */
export function parseChoiceOptions(optionsJson: string | null | undefined): { key: string; text: string }[] {
  if (!optionsJson?.trim()) return []
  try {
    const obj = JSON.parse(optionsJson) as Record<string, string>
    if (!obj || typeof obj !== 'object') return []
    return Object.keys(obj)
      .sort()
      .map((key) => ({ key, text: String(obj[key] ?? '') }))
  } catch {
    return []
  }
}
