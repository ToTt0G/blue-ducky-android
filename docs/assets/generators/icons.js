const { chromium } = require('playwright-core');
const fs = require('fs');
const R = require('path').resolve(__dirname, '../../..');
const kit0 = fs.readFileSync('kit.js', 'utf8');
const kit = kit0;
const RUNE_ = kit0.match(/const RUNE = '([^']+)'/)[1], BILL_ = kit0.match(/const BILL = '([^']+)'/)[1];
(async () => {
  const b = await chromium.launch({ executablePath: process.env.CHROME });
  const p = await b.newPage({ viewport: { width: 600, height: 600 } });
  await p.setContent(`<html><body style="margin:0;background:transparent"><div id="x" style="display:inline-block;line-height:0"></div><script>${kit}</script></body></html>`);
  async function shot(html, size, out) {
    await p.evaluate(([h]) => { document.getElementById('x').innerHTML = h; }, [html]);
    const el = await p.$('#x');
    await el.screenshot({ path: out, omitBackground: true });
    console.log(out, size);
  }
  const svg5a = fs.readFileSync(R + '/docs/logo-concepts/logo-5a.svg', 'utf8').replace(/<\?xml[^>]*>\s*/, '').replace(/<!--[\s\S]*?-->\s*/, '');
  // docs/assets/icon.png — exactly logo-5a.svg
  await shot(svg5a.replace('<svg ', '<svg width="512" height="512" '), 512, R + '/docs/assets/icon.png');
  const dens = { mdpi: 48, hdpi: 72, xhdpi: 96, xxhdpi: 144, xxxhdpi: 192 };
  for (const [d, s] of Object.entries(dens)) {
    const pad = s * 2 / 48;
    // Legacy square: the 5a tile with a 2 dp transparent margin.
    const sq = `<div style="box-sizing:border-box;width:${s}px;height:${s}px;padding:${pad}px">${svg5a.replace('<svg ', `<svg width="${s - 2 * pad}" height="${s - 2 * pad}" `)}</div>`;
    await shot(sq, s, `${R}/app/src/main/res/mipmap-${d}/ic_launcher.png`);
    // Legacy round: ink disc + the centred launcher-foreground mark, scaled to sit inside the circle.
        const rd = `<svg width="${s}" height="${s}" viewBox="0 0 512 512"><circle cx="256" cy="256" r="${256 - 512 / 48}" fill="#0C0E11"/><g transform="translate(256 256) scale(${1.32}) translate(-256 -256)"><path fill="#5BB8FF" fill-rule="evenodd" d="${RUNE_}"/><path fill="#FFC24B" d="${BILL_}"/></g></svg>`;
    await shot(rd, s, `${R}/app/src/main/res/mipmap-${d}/ic_launcher_round.png`);
  }
  await b.close();
})();
