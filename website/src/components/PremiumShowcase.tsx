import { DepthBackdrop } from './DepthBackdrop'
import { WorshipArt, type WorshipArtName } from './WorshipArt'
import { useI18n } from '../i18n'
import { refreshCopy } from '../content/siteRefresh'
import { StoreButton } from './StoreButton'

const ICONS: WorshipArtName[] = ['book', 'mat', 'star', 'calendar']

export function PremiumShowcase() {
  const { locale } = useI18n()
  const c = refreshCopy[locale]
  return (
    <section className="premium-showcase section" id="premium" aria-labelledby="premium-title" data-parallax>
      <DepthBackdrop />
      <div className="container">
        <header className="premium-showcase__header">
          <div>
            <p className="refresh-kicker"><span />{c.premiumEyebrow}</p>
            <h2 id="premium-title" className="refresh-title">{c.premiumTitle}</h2>
            <p className="refresh-lead">{c.premiumLead}</p>
          </div>
          <img src="/assets/app/saat-mark.webp" alt="" width="128" height="128" loading="lazy" />
        </header>
        <div className="premium-showcase__grid">
          {c.premiumItems.map(([title, body], i) => (
            <article className="premium-tile" key={title}>
              <div className="premium-tile__art"><WorshipArt name={ICONS[i]} /></div>
              <h3>{title}</h3><p>{body}</p>
            </article>
          ))}
        </div>
        <div className="premium-showcase__footer"><p>{c.premiumNote}</p><StoreButton variant="light" /></div>
      </div>
    </section>
  )
}
