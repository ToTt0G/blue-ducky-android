// usage: node shot.js in.html out.png w h [scale]
const { chromium } = require('playwright-core');
(async () => {
  const [,, inp, out, w, h, sc] = process.argv;
  const b = await chromium.launch({ executablePath: process.env.CHROME });
  const p = await b.newPage({ viewport: { width: +w, height: +h }, deviceScaleFactor: +(sc || 1) });
  await p.goto('file://' + require('path').resolve(inp));
  await p.evaluate(() => document.fonts.ready);
  await p.screenshot({ path: out, omitBackground: true });
  await b.close();
})();
