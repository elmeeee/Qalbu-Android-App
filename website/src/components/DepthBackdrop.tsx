import { useId } from 'react'

/** Decorative layers move independently of the section's readable content. */
export function DepthBackdrop() {
  const id = useId().replaceAll(':', '')
  return <div className="depth-backdrop" aria-hidden="true">
    <div className="depth-backdrop__glow" />
    <svg className="depth-backdrop__engraving" viewBox="0 0 360 420" fill="none">
      <defs><pattern id={id} width="48" height="48" patternUnits="userSpaceOnUse">
        <path d="M24 1 31 17 47 24 31 31 24 47 17 31 1 24 17 17Z M24 8 29 19 40 24 29 29 24 40 19 29 8 24 19 19Z" />
      </pattern></defs>
      <path d="M18 418V181C18 95 98 56 180 8c82 48 162 87 162 173v237" />
      <path d="M29 418V184C29 106 104 68 180 23c76 45 151 83 151 161v234" />
      <path d="M42 418V188C42 119 108 82 180 39c72 43 138 80 138 149v230Z" fill={`url(#${id})`} />
    </svg>
    <div className="depth-backdrop__orb" />
  </div>
}
