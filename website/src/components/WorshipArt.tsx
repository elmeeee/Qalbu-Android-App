export type WorshipArtName = 'qibla' | 'tasbih' | 'book' | 'mat' | 'calendar' | 'kaaba' | 'scale' | 'star' | 'radio'

export function WorshipArt({ name, className = '' }: { name: WorshipArtName; className?: string }) {
  return <svg className={'worship-art ' + className} viewBox="0 0 96 96" aria-hidden="true">
    <use href={`/assets/worship-art.svg#${name}`} width="96" height="96" />
  </svg>
}
