# README asset generators

Sources for `docs/assets/` (banner, demo/connect/editor GIFs, icon.png and the legacy
launcher mipmaps). The phone screens are a DOM recreation of `ui/BlueDuckyHome.kt` and
`ui/BlueDuckySheets.kt` in `kit.js` / `kit.css`, at the Compose dp/sp sizes and
`Duck` palette. Update the kit when the UI changes, then re-render.
`architecture.svg` is hand-written and edited directly.

```sh
cd docs/assets/generators
npm i --no-save playwright-core@1 @fontsource/roboto   # uses a local Chromium
export CHROME=~/.cache/ms-playwright/chromium-*/chrome-linux64/chrome
node shot.js banner.html banner.png 1280 640           # -> copy to ../banner.png as RGB
node frames.js demo.html fr_demo 1000 560 12 12.425 && ./mkgif.sh fr_demo 12 ../demo.gif 160
node frames.js connect.html fr_connect 460 760 12 9.7 && ./mkgif.sh fr_connect 12 ../connect.gif 160
node frames.js editor.html fr_editor 460 760 12 12.06 && ./mkgif.sh fr_editor 12 ../editor.gif 160
node icons.js                                          # icon.png + mipmap-*/ic_launcher*.png
```

Keep graphics minimal: one idea per asset, no extra captions or chrome.
The Rune Duck 5a source of truth is `docs/logo-concepts/logo-5a.svg`.
