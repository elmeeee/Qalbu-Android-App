// Support language links from older app builds that use ?lang=.
const lang = new URLSearchParams(location.search).get('lang')
if ((lang === 'en' || lang === 'ms') && /^\/(privacy|terms)\.html$/.test(location.pathname)) {
  location.replace(location.pathname.replace('.html', '-' + lang + '.html'))
}
