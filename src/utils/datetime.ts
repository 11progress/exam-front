/** 解析后端 LocalDateTime：ISO 字符串或 Jackson 数组 [y, mo, d, h, mi, s, ...] */
export function parseBackendDateTime(val: unknown): Date | null {
  if (val == null) return null
  if (typeof val === 'string') {
    const d = new Date(val)
    return Number.isNaN(d.getTime()) ? null : d
  }
  if (Array.isArray(val) && val.length >= 3) {
    const y = Number(val[0])
    const mo = Number(val[1])
    const d = Number(val[2])
    const h = val.length > 3 ? Number(val[3]) : 0
    const mi = val.length > 4 ? Number(val[4]) : 0
    const s = val.length > 5 ? Number(val[5]) : 0
    if ([y, mo, d, h, mi, s].some((n) => Number.isNaN(n))) return null
    return new Date(y, mo - 1, d, h, mi, s)
  }
  return null
}

/** 剩余总秒数格式化为 HH:mm:ss（用于考试倒计时，可超过 24 小时） */
export function formatCountdown(totalSeconds: number): string {
  if (totalSeconds <= 0) return '00:00:00'
  const h = Math.floor(totalSeconds / 3600)
  const m = Math.floor((totalSeconds % 3600) / 60)
  const s = totalSeconds % 60
  const pad = (n: number) => String(n).padStart(2, '0')
  return `${pad(h)}:${pad(m)}:${pad(s)}`
}

export function formatDateTime(d: Date): string {
  const pad = (n: number) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
}
