// node frames.js page.html outdir W H fps seconds
const { chromium } = require('playwright-core');
const fs = require('fs'), path = require('path');
(async () => {
  const [,, inp, out, W, H, fps, secs] = process.argv;
  fs.rmSync(out, { recursive: true, force: true }); fs.mkdirSync(out, { recursive: true });
  const b = await chromium.launch({ executablePath: process.env.CHROME });
  const p = await b.newPage({ viewport: { width: +W, height: +H } });
  p.on('pageerror', e => console.error('PAGEERR', e.message));
  await p.goto('file://' + path.resolve(inp));
  await p.evaluate(() => document.fonts.ready);
  const n = Math.round(+fps * +secs);
  for (let i = 0; i < n; i++) {
    await p.evaluate(t => window.frame(t), i / +fps);
    await p.screenshot({ path: path.join(out, `f${String(i).padStart(4, '0')}.png`) });
  }
  console.log('frames', n);
  await b.close();
})();
