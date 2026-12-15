/* Shared 460x760 portrait stage: phone frame + screen + touch layer + loop fades. */
const PZ = 1.035, PH = 690;
document.body.insertAdjacentHTML('beforeend', `
<div style="position:absolute;inset:0;background:radial-gradient(ellipse 80% 60% at 50% 40%, rgba(91,184,255,.07), transparent 70%), #08090B"></div>
<div class="phone" style="left:14px;top:14px"><div class="glass" id="glass"><div class="screen" id="scr"></div><div id="touch" style="position:absolute;left:0;top:0;width:400px;height:${PH}px;zoom:${PZ}"></div></div></div>
<div id="ov" style="position:absolute;inset:0;background:#08090B;pointer-events:none;opacity:0"></div>`);
const scr = document.getElementById('scr');
scr.style.zoom = PZ;
document.getElementById('glass').style.width = 400 * PZ + 'px';
document.getElementById('glass').style.height = PH * PZ + 'px';
function stage(t, END, stateFn, touchFn) {
  const fade = Math.max(0, (t - END) / 0.4);
  const tt = fade > 0 ? END : t;
  renderScreen(scr, stateFn(tt));
  document.getElementById('touch').innerHTML = fade > 0 ? '' : touchFn(tt);
  document.getElementById('ov').style.opacity = fade > 0 ? Math.sin(Math.min(1, fade) * Math.PI / 2) : (t < 0.25 ? 1 - t / 0.25 : 0);
}
/* taps: [[t0, selector | {x,y}]] ; drags: [[t0, t1, from{x,y}|sel, to{x,y}|fn]] */
const _pos = {};
function tapLayer(t, taps, drags) {
  let h = '';
  for (const [t0, sel] of taps) {
    const k = (t - t0) / 0.32;
    if (k >= 0 && k <= 1) { const c = typeof sel === 'string' ? (centerOf(scr, sel) || _pos[sel]) : sel; if (c) { if (typeof sel === 'string') _pos[sel] = c; h += touchHTML(c.x, c.y, k); } }
  }
  for (const [t0, t1, fn] of (drags || [])) {
    if (t >= t0 - 0.12 && t <= t1 + 0.12) { const c = fn(clamp((t - t0) / (t1 - t0))); h += touchHTML(c.x, c.y, 0.15); }
  }
  return h;
}
