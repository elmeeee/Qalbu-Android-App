import { useEffect } from 'react'

/** Layer offsets are written directly to visible scenes to avoid React renders on pointer movement. */
export function ParallaxMotion() {
  useEffect(() => {
    const media = window.matchMedia('(prefers-reduced-motion: reduce)')
    const scenes = Array.from(document.querySelectorAll<HTMLElement>('[data-parallax]'))
    let frame = 0
    let pointer: { x: number; y: number } | null = null
    const update = () => {
      frame = 0
      if (media.matches || document.hidden) return
      for (const scene of scenes) {
        const r = scene.getBoundingClientRect()
        if (r.bottom < 0 || r.top > window.innerHeight) continue
        const x = pointer ? Math.max(-1, Math.min(1, (pointer.x - r.left - r.width / 2) / (r.width / 2))) : 0
        const y = pointer ? Math.max(-1, Math.min(1, (pointer.y - r.top - r.height / 2) / (r.height / 2))) : 0
        const scroll = Math.max(-1, Math.min(1, (window.innerHeight / 2 - r.top - r.height / 2) / window.innerHeight))
        scene.style.setProperty('--px', String(x))
        scene.style.setProperty('--py', String(y))
        scene.style.setProperty('--ps', String(scroll))
      }
    }
    const queue = () => { if (!frame && !media.matches) frame = window.requestAnimationFrame(update) }
    const move = (e: PointerEvent) => {
      if (e.pointerType !== 'mouse') return
      pointer = { x: e.clientX, y: e.clientY }
      queue()
    }
    const leave = () => { pointer = null; queue() }
    const preference = () => {
      if (media.matches) {
        for (const s of scenes) for (const key of ['--px', '--py', '--ps']) s.style.removeProperty(key)
      } else queue()
    }
    window.addEventListener('pointermove', move, { passive: true })
    document.addEventListener('pointerleave', leave)
    window.addEventListener('scroll', queue, { passive: true })
    window.addEventListener('resize', queue)
    media.addEventListener('change', preference)
    document.addEventListener('visibilitychange', queue)
    queue()
    return () => {
      window.cancelAnimationFrame(frame)
      window.removeEventListener('pointermove', move)
      document.removeEventListener('pointerleave', leave)
      window.removeEventListener('scroll', queue)
      window.removeEventListener('resize', queue)
      media.removeEventListener('change', preference)
      document.removeEventListener('visibilitychange', queue)
      for (const s of scenes) for (const key of ['--px', '--py', '--ps']) s.style.removeProperty(key)
    }
  }, [])
  return null
}
