/* BlueDucky v2.0.0 UI kit: a faithful DOM recreation of ui/BlueDuckyHome.kt + BlueDuckySheets.kt.
 * Units are dp (1 CSS px == 1 dp at zoom 1). */
const C = { ink:'#0C0E11', surface:'#14171C', hi:'#1B1F26', line:'#262C35', blue:'#5BB8FF', bluedim:'#2A4256',
  amber:'#FFC24B', green:'#59E39A', red:'#FF6B6B', text:'#E7EBF0', muted:'#8A94A3', faint:'#7B8594' };

/* Rune Duck 5a — launcher-foreground geometry (res/drawable/ic_launcher_foreground.xml, 512 viewport). */
const RUNE = 'M167.6,217.0 L151.6,247.4 L183.2,263.9 L183.2,394.1 L360.4,318.1 L233.5,251.6 L274.3,223.3 L274.0,220.8 L274.0,186.4 L274.4,183.8 L275.3,181.7 L183.2,117.9 L183.2,225.2 Z M217.5,183.4 L244.6,202.2 L217.5,220.9 Z M280.5,315.0 L217.5,342.0 L217.5,281.9 Z';
const BILL = 'M283.3,186.4 L340.5,191.4 Q357.6,203.6 340.5,215.7 L283.3,220.8 Z';
const FG_SCALE = 0.96; // matches the <group> inset in ic_launcher_foreground.xml
function duckMark(size) {
  const t = `translate(256 256) scale(${FG_SCALE}) translate(-256 -256)`;
  return `<svg width="${size}" height="${size}" viewBox="0 0 512 512"><g transform="${t}"><path fill="${C.blue}" fill-rule="evenodd" d="${RUNE}"/><path fill="${C.amber}" d="${BILL}"/></g></svg>`;
}
/* Rune Duck 5a — full tile, exactly docs/logo-concepts/logo-5a.svg. */
let _lid = 0;
function logoTile(size) {
  const id = 'lm' + (++_lid);
  return `<svg width="${size}" height="${size}" viewBox="0 0 512 512"><rect width="512" height="512" rx="116" fill="${C.ink}"/><defs><mask id="${id}" maskUnits="userSpaceOnUse" x="0" y="0" width="512" height="512"><rect width="512" height="512" fill="#fff"/><path d="M312 154L392 161Q416 178 392 195L312 202Z" stroke="#000" stroke-width="26" stroke-linejoin="round" transform="translate(-12 -8)"/></mask></defs><g mask="url(#${id})"><path d="M139 218L364 336L196 408L196 104L300 176L196 248" transform="translate(-12 -8)" fill="none" stroke="${C.blue}" stroke-width="48" stroke-linejoin="miter" stroke-linecap="butt" stroke-miterlimit="8"/></g><path d="M312 154L392 161Q416 178 392 195L312 202Z" transform="translate(-12 -8)" fill="${C.amber}"/></svg>`;
}

const ICON = {
  settings: 'M19.43,12.98c0.04,-0.32 0.07,-0.64 0.07,-0.98s-0.03,-0.66 -0.07,-0.98l2.11,-1.65c0.19,-0.15 0.24,-0.42 0.12,-0.64l-2,-3.46c-0.12,-0.22 -0.39,-0.3 -0.61,-0.22l-2.49,1c-0.52,-0.4 -1.08,-0.73 -1.69,-0.98l-0.38,-2.65C14.46,2.18 14.25,2 14,2h-4c-0.25,0 -0.46,0.18 -0.49,0.42l-0.38,2.65c-0.61,0.25 -1.17,0.59 -1.69,0.98l-2.49,-1c-0.23,-0.09 -0.49,0 -0.61,0.22l-2,3.46c-0.13,0.22 -0.07,0.49 0.12,0.64l2.11,1.65c-0.04,0.32 -0.07,0.65 -0.07,0.98s0.03,0.66 0.07,0.98l-2.11,1.65c-0.19,0.15 -0.24,0.42 -0.12,0.64l2,3.46c0.12,0.22 0.39,0.3 0.61,0.22l2.49,-1c0.52,0.4 1.08,0.73 1.69,0.98l0.38,2.65c0.03,0.24 0.24,0.42 0.49,0.42h4c0.25,0 0.46,-0.18 0.49,-0.42l0.38,-2.65c0.61,-0.25 1.17,-0.59 1.69,-0.98l2.49,1c0.23,0.09 0.49,0 0.61,-0.22l2,-3.46c0.12,-0.22 0.07,-0.49 -0.12,-0.64l-2.11,-1.65zM12,15.5c-1.93,0 -3.5,-1.57 -3.5,-3.5s1.57,-3.5 3.5,-3.5 3.5,1.57 3.5,3.5 -1.57,3.5 -3.5,3.5z',
  star: 'M12,17.27L18.18,21l-1.64,-7.03L22,9.24l-7.19,-0.61L12,2 9.19,8.63 2,9.24l5.46,4.73L5.82,21z',
  edit: 'M3,17.25V21h3.75L17.81,9.94l-3.75,-3.75L3,17.25zM20.71,7.04c0.39,-0.39 0.39,-1.02 0,-1.41l-2.34,-2.34c-0.39,-0.39 -1.02,-0.39 -1.41,0l-1.83,1.83 3.75,3.75 1.83,-1.83z',
  del: 'M6,19c0,1.1 0.9,2 2,2h8c1.1,0 2,-0.9 2,-2V7H6v12zM19,4h-3.5l-1,-1h-5l-1,1H5v2h14V4z',
  refresh: 'M17.65,6.35C16.2,4.9 14.21,4 12,4c-4.42,0 -7.99,3.58 -7.99,8s3.57,8 7.99,8c3.73,0 6.84,-2.55 7.73,-6h-2.08c-0.82,2.33 -3.04,4 -5.65,4 -3.31,0 -6,-2.69 -6,-6s2.69,-6 6,-6c1.66,0 3.14,0.69 4.22,1.78L13,11h7V4l-2.35,2.35z',
  check: 'M9,16.17L4.83,12l-1.42,1.41L9,19 21,7l-1.41,-1.41z',
  folder: 'M20 6h-8l-2-2H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V8c0-1.1-.9-2-2-2zm0 12H4V8h16v10z',
  save: 'M17 3H5c-1.11 0-2 .9-2 2v14c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V7l-4-4zm2 16H5V5h11l3 3v11zm-7-7c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3zM7 7h8v3H7z',
  list: 'M3 13h2v-2H3v2zm0 4h2v-2H3v2zm0-8h2V7H3v2zm4 4h14v-2H7v2zm0 4h14v-2H7v2zM7 7v2h14V7H7z',
};
const icon = (n, size, color, rot) => `<svg width="${size}" height="${size}" viewBox="0 0 24 24"${rot ? ` style="transform:rotate(${rot}deg)"` : ''}><path fill="${color}" d="${ICON[n]}"/></svg>`;
const play = (s, c) => `<svg width="${s}" height="${s}" viewBox="0 0 16 16"><path fill="${c}" d="M4.8 3.52L12.8 8L4.8 12.48Z"/></svg>`;
const pause = (s, c) => `<svg width="${s}" height="${s}" viewBox="0 0 16 16"><rect x="2.72" y="3.84" width="3.52" height="8.32" rx="1.23" fill="${c}"/><rect x="9.76" y="3.84" width="3.52" height="8.32" rx="1.23" fill="${c}"/></svg>`;
const stopG = (s, c) => `<svg width="${s}" height="${s}" viewBox="0 0 16 16"><rect x="4" y="4" width="8" height="8" rx="1.76" fill="${c}"/></svg>`;
const esc = s => s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');

/* ScriptHighlight.kt */
const COMMANDS = new Set(['STRING','STRINGLN','STRING_DELAY','DELAY','DEFAULTDELAY','DEFAULT_DELAY','REM','REM_BLOCK','END_REM','REPEAT','KEYCODE','INJECT','ENTER','RETURN','TAB','SPACE','ESC','ESCAPE','BACKSPACE','DELETE','GUI','WINDOWS','WIN','META','COMMAND','CMD','CTRL','CONTROL','SHIFT','ALT','OPTION','RCTRL','RCONTROL','RSHIFT','RALT','RGUI','RWINDOWS','RCOMMAND']);
const NUMERIC = new Set(['DELAY','DEFAULTDELAY','DEFAULT_DELAY','STRING_DELAY','REPEAT','KEYCODE','INJECT']);
const MOD_RE = /\b(?:GUI|WINDOWS|WIN|META|COMMAND|CMD|CTRL|CONTROL|SHIFT|ALT|OPTION|RCTRL|RCONTROL|RSHIFT|RALT|RGUI|RWINDOWS|RCOMMAND)\b/gi;
const NUM_RE = /\b(?:0[xX][0-9A-Fa-f]+|\d+)\b/g;
function highlight(src, caretAt) {
  const lines = src.split('\n');
  let pos = 0, inRem = false;
  const out = lines.map(line => {
    const start = pos; pos += line.length + 1;
    const styles = new Array(line.length).fill('');
    const trimmed = line.replace(/^\s+/, ''); const off = line.length - trimmed.length;
    const tEnd = trimmed.replace(/\s+$/, ''); const up = tEnd.toUpperCase();
    const faint = () => { for (let i = off; i < line.length; i++) styles[i] = 'c'; };
    if (inRem) { faint(); if (up === 'END_REM' || up.startsWith('END_REM ')) inRem = false; }
    else if (up === 'REM_BLOCK' || up.startsWith('REM_BLOCK ') || tEnd.startsWith('//') || up === 'REM' || up.startsWith('REM ') || up.startsWith('REM\t')) {
      faint(); if (up === 'REM_BLOCK' || up.startsWith('REM_BLOCK ')) inRem = true;
    } else if (tEnd.length) {
      let te = tEnd.search(/\s/); if (te < 0) te = tEnd.length;
      const first = tEnd.slice(0, te).toUpperCase();
      if (COMMANDS.has(first)) for (let i = off; i < off + te; i++) styles[i] = 'k';
      for (const m of line.matchAll(MOD_RE)) for (let i = m.index; i < m.index + m[0].length; i++) styles[i] = 'k';
      if (NUMERIC.has(first)) for (const m of line.matchAll(NUM_RE)) { if (m.index < te) continue; for (let i = m.index; i < m.index + m[0].length; i++) styles[i] = 'n'; }
    }
    let html = '', cur = null, buf = '';
    const flush = () => { if (buf) html += cur ? `<span class="${cur}">${esc(buf)}</span>` : esc(buf); buf = ''; };
    for (let i = 0; i <= line.length; i++) {
      if (caretAt === start + i) { flush(); html += '<span class="caret"></span>'; }
      if (i === line.length) break;
      if (styles[i] !== cur) { flush(); cur = styles[i]; }
      buf += line[i];
    }
    flush();
    return html;
  });
  return out.join('\n');
}
function scriptLineCount(t) { if (!t) return 0; const tr = t.replace(/\n+$/, ''); return tr === '' ? 1 : tr.split('\n').length; }

/* PayloadParser.validate (STRING/STRINGLN character coverage only — what the demos exercise). */
const SWEDISH_EXTRA = 'åäöÅÄÖ§½¤£€éÉüÜ´`¨~^µ';
function validate(script, layout) {
  const issues = [];
  script.split('\n').forEach((raw, i) => {
    const line = raw.replace(/^\s+/, ''); if (!line.trim()) return;
    const ws = line.search(/[ \t]/);
    const cmd = (ws < 0 ? line.trim() : line.slice(0, ws)).toUpperCase();
    const arg = ws < 0 ? '' : line.slice(ws + 1).replace(/^\s+/, '');
    if (cmd === 'STRING' || cmd === 'STRINGLN') {
      const bad = [];
      for (const ch of arg) {
        const ok = (ch >= ' ' && ch <= '~') || ch === '\t' || (layout === 'SWEDISH' && SWEDISH_EXTRA.includes(ch));
        if (!ok && !bad.includes(ch)) bad.push(ch);
      }
      if (bad.length) issues.push({ line: i + 1, message: `Unsupported character(s) for ${layout === 'SWEDISH' ? 'Swedish' : 'US'}: ${bad.join(' ')}` });
    }
  });
  return issues;
}

/* ---------------- screen ---------------- */
const LOOK = {
  idle: ['Idle', C.faint, 0, 'Enable keyboard'],
  registered: ['Keyboard ready', C.blue, 1, 'Select host device'],
  connecting: ['Connecting', C.blue, 1, 'Cancel'],
  connected: ['Connected', C.green, 2, 'Change device'],
  disconnected: ['Disconnected', C.amber, 1, 'Select host device'],
};

function progressBar(t) {
  // Material3 indeterminate linear: two segments sweeping, 1.75 s cycle.
  const p = ((t || 0) % 1.75) / 1.75;
  const seg = (a, b) => { const l = Math.max(0, a) * 100, r = Math.min(1, b) * 100; return r > l ? `<i style="left:${l}%;width:${r - l}%"></i>` : ''; };
  const e = x => x < 0 ? 0 : x > 1 ? 1 : x;
  const ease = x => 1 - Math.pow(1 - x, 2);
  const h1 = ease(e(p / 0.62)) * 1.45 - 0.1, t1 = ease(e((p - 0.12) / 0.6)) * 1.3 - 0.3;
  const h2 = ease(e((p - 0.5) / 0.5)) * 1.3 - 0.05, t2 = ease(e((p - 0.62) / 0.38)) * 1.2 - 0.2;
  return `<div class="prog">${seg(t1, h1)}${seg(t2, h2)}</div>`;
}

function homeHTML(s) {
  const [label, dot, step, action0] = LOOK[s.conn];
  const action = s.conn === 'disconnected' && s.lastHost ? 'Reconnect' : action0;
  const steps = [0, 1, 2].map(i => `<div class="stp${i <= step ? ' on' : ''}">${i + 1}</div>`).join('<div class="stl"></div>');
  const link = s.conn === 'connected' ? '<div class="qlink" id="disconnect">Disconnect</div>' : (s.conn === 'disconnected' && s.lastHost ? '<div class="qlink">Choose another device</div>' : '');
  const script = s.script || '';
  const lines = scriptLineCount(script);
  const issues = validate(s.validateScript ?? script, s.layout || 'SWEDISH');
  const codeHTML = script === '' ? `<span class="ph">STRING Hello, world\nENTER</span>` : highlight(script, s.caret);
  const err = issues.length ? `<div class="err" id="err">Line ${issues[0].line}: ${esc(issues[0].message)}${issues.length > 1 ? ` · +${issues.length - 1} more` : ''}</div>` : '';
  let transport;
  const play_ = s.play || 'idle';
  if (play_ === 'idle') {
    const can = s.conn === 'connected' && script.trim() !== '';
    transport = `<div><div class="xbtn${can ? '' : ' off'}" id="run">${play(16, can ? C.ink : C.faint)}Run script</div>${can ? '' : `<div class="hint">${s.conn !== 'connected' ? 'Connect a host device to run your script.' : 'Add a command to run.'}</div>`}</div>`;
  } else if (play_ === 'running') {
    transport = `<div>${progressBar(s.t)}<div class="trow"><div class="xbtn" id="pause">${pause(16, C.ink)}Pause</div><div class="stop" id="stop">${stopG(16, C.red)}</div></div></div>`;
  } else {
    transport = `<div class="trow"><div class="xbtn" id="resume">${play(16, C.ink)}Resume</div><div class="stop" id="stop">${stopG(16, C.red)}</div></div>`;
  }
  const tool = (n, id, col) => `<div class="ghost" id="${id}">${icon(n, 18, col || C.muted)}</div>`;
  return `
  <div class="content">
    <div class="header">
      <div class="tile">${duckMark(30)}</div>
      <div class="htxt"><div class="t">BlueDucky</div><div class="s">Wireless keyboard</div></div>
      <div class="ghost" id="gear">${icon('settings', 18, C.muted)}</div>
      <div class="star">${icon('star', 15, C.amber)}Star</div>
    </div>
    <div class="card cpad" id="conncard">
      <div class="crow"><div class="dot" style="background:${dot}"></div><div class="clabel">${label}</div><div class="steps">${steps}</div></div>
      <div class="cmsg">${esc(s.msg || 'Register the keyboard, pick a host, then run your script.')}</div>
      <div class="pbtn" id="primary">${action}</div>
      ${link}
    </div>
    <div class="card" id="editorcard">
      <div class="ehead"><div class="kicker">SCRIPT</div>${tool('folder', 'tload')}${tool('save', 'tsave')}${tool('edit', 'tedit')}${tool('del', 'tdel')}${tool('list', 'tlib', C.blue)}</div>
      <div class="ewrap"><div class="editor"><div class="code">${codeHTML}</div></div></div>
      <div class="count${issues.length ? ' e' : ''}">${lines === 1 ? '1 line' : lines + ' lines'} · ${script.length === 1 ? '1 char' : script.length + ' chars'}</div>
      ${err}
    </div>
    ${transport}
  </div>`;
}

function statusBar(time) {
  const wifi = `<svg width="15" height="12" viewBox="0 0 24 19"><path fill="${C.text}" d="M12 18.5L0 4.3C3.3 1.6 7.5 0 12 0s8.7 1.6 12 4.3z"/></svg>`;
  const cell = `<svg width="13" height="13" viewBox="0 0 24 24"><path fill="${C.text}" d="M2 22h20V2z"/></svg>`;
  const bat = `<svg width="9" height="15" viewBox="0 0 12 20"><rect x="3.5" y="0" width="5" height="2" rx="0.6" fill="${C.text}"/><rect x="0" y="1.6" width="12" height="18.4" rx="2" fill="${C.text}"/></svg>`;
  return `<div class="sb"><span>${time || '9:41'}</span><span class="r">${wifi}${cell}${bat}</span></div>`;
}

/* Sheets. `vis` = visible height fraction of the sheet's natural (or capped) height, 0..1. */
function devicesSheet(s) {
  const scanning = !!s.scanning;
  const row = (d, id) => `<div class="drow" id="${id}"><div class="dd" style="background:${d.bonded ? C.green : C.faint}"></div><div style="flex:1"><div class="nm">${esc(d.name)}</div><div class="ad">${d.addr}</div></div><div class="tpill${d.bonded ? ' p' : ''}">${d.bonded ? 'Connect' : 'Pair'}</div></div>`;
  const paired = (s.paired || []);
  const nearby = (s.nearby || []);
  return `<div class="sbody">
    <div class="stitle"><div class="t">Target device</div><div class="pill" id="scan">${icon('refresh', 15, scanning ? C.blue : C.muted, s.scanRot || 0)}<span style="color:${scanning ? C.blue : C.muted}">${scanning ? 'Stop scan' : 'Scan'}</span></div></div>
    ${paired.length ? `<div class="glabel">PAIRED</div>${paired.map((d, i) => row(d, 'paired' + i)).join('')}<div style="height:16px"></div>` : ''}
    <div class="glabel">NEARBY</div>
    ${nearby.length ? nearby.map((d, i) => row(d, 'near' + i)).join('') : `<div class="empty">${scanning ? 'Looking for devices…' : 'No devices found. Tap Scan to search.'}</div>`}
  </div>`;
}
function optionsSheet(s) {
  const v = s.delay ?? 15; const f = Math.max(0, Math.min(250, v)) / 250;
  const W = 360, gap = 6, tw = 4; const x = f * (W - tw);
  const act = x - gap > 0 ? `<div class="ta" style="left:0;width:${Math.max(0, x - gap)}px"></div>` : '';
  const ina = `<div class="ti" style="left:${x + tw + gap}px;width:${W - (x + tw + gap)}px"></div>`;
  const lay = s.layout || 'SWEDISH';
  const segItem = (key, txt, id) => `<div id="${id}" class="${lay === key ? 'on' : ''}">${lay === key ? icon('check', 18, C.blue) : ''}${txt}</div>`;
  return `<div class="sbody">
    <div class="stitle"><div class="t">Options</div></div>
    <div class="orow"><div class="t">Typing speed</div><div class="v">${v} ms / key</div></div>
    <div class="slider" id="slider">${act}${ina}<div class="sd" style="left:${W - 10}px"></div><div class="th" id="thumb" style="left:${x}px"></div></div>
    <div class="ends"><span>Fast</span><span>Reliable</span></div>
    <div style="height:22px"></div>
    <div class="orow" style="padding-bottom:10px"><div class="t">Keyboard layout</div></div>
    <div class="seg">${segItem('SWEDISH', 'Swedish', 'segSE')}${segItem('US', 'US English', 'segUS')}</div>
  </div>`;
}
const SNIPPETS = [
  ['Hello world', 'Type a line and press enter'],
  ['Open Notepad', 'Windows: open Run and type a note'],
  ['Spotlight', 'macOS: open Spotlight and launch Safari'],
  ['Terminal greeting', 'Open Run, start cmd, echo a message'],
];
function librarySheet(s) {
  const saved = s.saved || [];
  return `<div class="sbody">
    <div class="stitle"><div class="t">Library</div></div>
    <div class="glabel">SAVED SCRIPTS</div>
    ${saved.length ? saved.map(x => `<div class="srow"><div style="flex:1"><div class="nm">${esc(x.name)}</div><div class="sub">${scriptLineCount(x.script) === 1 ? '1 line' : scriptLineCount(x.script) + ' lines'}</div></div><div class="ghost">${icon('del', 17, C.muted)}</div></div>`).join('')
      : '<div class="empty" style="padding:0 0 8px">No saved scripts yet. Save the current editor script for quick reuse.</div>'}
    <div class="savebtn">Save current script</div>
    <div style="height:20px"></div>
    <div class="glabel">STARTER TEMPLATES</div>
    ${SNIPPETS.map((x, i) => `<div class="trow2" id="tpl${i}"><div class="nm">${x[0]}</div><div class="sub">${x[1]}</div></div>`).join('')}
    <div style="height:20px"></div>
    <div class="glabel">QUICK REFERENCE</div>
    <div class="qref">STRING / STRINGLN — type text / text + Enter<br>DELAY / DEFAULTDELAY / STRING_DELAY — timing in ms<br>REPEAT 3 — repeat last line · REPEAT 5 ENTER — repeat command<br>KEYCODE 0x04 — explicit HID code (0x0204 = Shift+A)<br>PAGE_UP · DOWN_ARROW · NUMPAD0 · CTRL-ALT DELETE — aliases &amp; combos</div>
  </div>`;
}

/* Build a full screen into `el`. s.H = screen height in dp. */
function renderScreen(el, s) {
  const H = s.H;
  let html = statusBar(s.time) + homeHTML(s);
  let overlay = '';
  if (s.sheet && s.sheet.vis > 0) {
    const sh = s.sheet;
    const body = sh.type === 'devices' ? devicesSheet(sh) : sh.type === 'options' ? optionsSheet(sh) : librarySheet(sh);
    overlay += `<div class="scrim" style="opacity:${0.32 * Math.min(1, sh.vis * 1.4)}"></div>`;
    overlay += `<div class="sheet" id="sheet" style="top:${H}px"><div class="handle"><i></i></div><div class="sscroll" style="overflow:hidden">${body}</div></div>`;
  }
  if (s.dialog) overlay += `<div class="scrim" style="opacity:${0.4 * s.dialog.a}"></div>${s.dialog.html}`;
  el.innerHTML = html + overlay + '<div class="punch"></div>';
  el.style.height = H + 'px';
  if (s.sheet && s.sheet.vis > 0) {
    const sheet = el.querySelector('#sheet');
    const natural = sheet.querySelector('.handle').offsetHeight + sheet.querySelector('.sbody').offsetHeight;
    const cap = s.sheet.cap ? Math.min(natural, s.sheet.cap) : Math.min(natural, H - 36);
    const shown = cap * s.sheet.vis;
    sheet.style.top = (H - shown) + 'px';
    sheet.style.height = Math.max(shown, natural) + 'px';
    sheet.querySelector('.sscroll').style.height = (cap - 28) + 'px';
    if (s.sheet.scrollK) sheet.querySelector('.sbody').style.marginTop = (-(natural - cap) * s.sheet.scrollK) + 'px';
  }
}

/* Touch indicator (Android "show taps" style). */
function touchHTML(x, y, k) {
  // k: 0..1 press progress; ring expands and fades.
  const r = 18 + 10 * k, a = 0.55 * (1 - k * 0.6);
  return `<div class="touch" style="left:${x - 18}px;top:${y - 18}px;width:36px;height:36px;background:rgba(231,235,240,${0.28 * (1 - k * 0.5)});box-shadow:0 0 0 1.5px rgba(231,235,240,${a})"></div>` +
    `<div class="touch" style="left:${x - r}px;top:${y - r}px;width:${2 * r}px;height:${2 * r}px;border:1.5px solid rgba(91,184,255,${0.7 * (1 - k)})"></div>`;
}
function centerOf(root, sel) {
  const e = root.querySelector(sel); if (!e) return null;
  const a = e.getBoundingClientRect(), b = root.getBoundingClientRect();
  const z = root.offsetWidth ? b.width / root.offsetWidth : 1;
  return { x: (a.left - b.left + a.width / 2) / z, y: (a.top - b.top + a.height / 2) / z, w: a.width / z, h: a.height / z, l: (a.left - b.left) / z, t: (a.top - b.top) / z };
}
const clamp = (x, a = 0, b = 1) => Math.max(a, Math.min(b, x));
const easeOut = x => 1 - Math.pow(1 - clamp(x), 3);
const easeInOut = x => { x = clamp(x); return x < .5 ? 4 * x * x * x : 1 - Math.pow(-2 * x + 2, 3) / 2; };
const lerp = (a, b, k) => a + (b - a) * k;
