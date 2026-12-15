# BlueDucky logo concepts

Five original, minimal marks for BlueDucky. Open [`preview.html`](preview.html) in a browser to see each one large on dark and light, in single-colour (themed icon) form, at 48 px and 24 px, and inside a circular launcher mask.

| # | File | Concept | Direction |
|---|------|---------|-----------|
| 1 | [`logo-1.svg`](logo-1.svg) | **Horizon** | Emblem, negative space |
| 2 | [`logo-2.svg`](logo-2.svg) | **Prompt** | Terminal glyphs |
| 3 | [`logo-3.svg`](logo-3.svg) | **Single Stroke** | Continuous line |
| 4 | [`logo-4.svg`](logo-4.svg) | **Keyset** | Keycap grid |
| 5 | [`logo-5.svg`](logo-5.svg) | **Bill B** | Monogram, letterform |

Every file is a 512 × 512 `viewBox` app icon: an ink `#0C0E11` tile (`rx` 116) under the mark in the primary dark colourway. The marks use only the brand palette: duck amber `#FFC24B`, signal blue `#5BB8FF`, emerald `#59E39A`, ink `#0C0E11`, surface `#14171C` and off-white `#E7EBF0`. None of them contains text, a stock Bluetooth glyph or raster data.

## Concepts

### 1 · Horizon
A signal-blue disc with an amber duck rising out of its lower half. A single 16 px cut, which is real transparency made with a mask rather than painted ink, separates the duck from the sky, so the duck's outline exists only as negative space.
- **Scale:** this is the strongest silhouette at 24–48 px. The disc keeps it solid, and the head, bill and tail flick stay legible.
- **Light:** blue sky with an ink duck.
- **Mono:** sky and duck merge into one colour, and the gap line alone draws the duck. This makes it an excellent Android 13 themed icon.

### 2 · Prompt
The duck written in terminal glyphs: a round head with a cut-out eye, a `>` prompt as the bill and a `_` cursor (emerald) as the waterline. It points to DuckyScript and the app's scripting core.
- **Scale:** the three parts stay distinct at 48 px. At 24 px it reads as "face + arrow", which is still recognisable.
- **Light:** ink head and cursor, blue prompt.
- **Mono:** works unchanged. The cursor could blink in an animated splash.

### 3 · Single Stroke
One unbroken 28 px stroke runs flat as a keystroke signal, loops up into a rubber-duck outline (chest, solid bill, head, back, tail) and lands back on its own waterline. A blue dot is the only other element.
- **Scale:** it is clear at 48 px, but it is the lightest-weight mark of the five. For a 24 px or notification icon, thicken the stroke to about 36 px.
- **Light / mono:** the stroke switches to ink or off-white, and the eye takes the stroke colour in mono.

### 4 · Keyset
A duck assembled only from keycaps: a 1u head with a square "pixel" eye, two ½u keys for the tail and the bill (the bill is the lit blue key), and a spacebar for the body. It is the most "keyboard" of the set and feels modular and systematic.
- **Scale:** blocky shapes with 12 px gaps hold up extremely well down to 24 px.
- **Light:** ink keys with the blue bill.
- **Mono:** all keys share one colour, and the gaps preserve the structure.

### 5 · Bill B
A geometric **B** monogram whose upper bowl is the duck's head. The upper counter becomes the eye, the lower counter becomes a wing slot, and a blue bill breaks out to the right through a 12 px masked gap.
- **Scale:** it has a dense, heavy silhouette and stays legible at 24 px. It also doubles as a wordmark initial.
- **Light:** ink B with the blue bill.
- **Mono:** the bill gap keeps the bill reading as a separate piece.

## Concept 5 iterations: Rune Duck

Bill B, pushed toward Bluetooth. See [`preview-5.html`](preview-5.html) for every variant in dark, light, mono, 48 px, 24 px and circle mask.

The Bluetooth logo is built from the runic B **ᛒ** (Bjarkan) combined with ᚼ (Hagall). The Rune Duck takes the public-domain part: an angular B with two pointed bowls and a single crossing arm. In the duck, the upper bowl is the head (its triangular counter is the eye), the lower and larger bowl is the body (its counter is the wing), and the one crossing arm is the tail. The bill is a separate piece set off by a 13 px masked gap.

The variants deliberately stop short of the Bluetooth logo itself: there is no second crossing arm and no vertical oval badge. The Bluetooth word mark and logo belong to Bluetooth SIG, and its brand guidelines don't allow modified versions of the logo, so an app icon has to stay clearly its own mark.

| File | Variant | Notes |
|------|---------|-------|
| [`logo-5a.svg`](logo-5a.svg) | **Rune Duck** | Sharp mitred tips, signal-blue rune on ink, amber bill. This is the closest to Bluetooth's crisp rune. |
| [`logo-5b.svg`](logo-5b.svg) | **Rune Duck · Signal** | Same geometry as an ink rune on a signal-blue tile with an amber bill. It borrows Bluetooth's colour feel. |
| [`logo-5c.svg`](logo-5c.svg) | **Rune Duck · Soft** | Round joins and caps, amber on ink. This reads most clearly as a duck. |
| [`logo-5d.svg`](logo-5d.svg) | **Rune Duck · Soft Signal** | The soft geometry on the signal-blue tile. |

- **Scale:** these are single 48 px strokes, so they stay legible at 24 px. The triangular eye is the first detail to fill in. Below 24 px, drop the bill gap or the eye.
- **Mono:** rune and bill share one colour. The masked gap keeps the bill separate.

## Production notes

- **Adaptive icon:** the marks sit roughly inside the central 320 px of the 512 canvas. For an Android adaptive foreground (108 dp canvas, 72 dp visible, about 66 dp safe circle), scale the mark group to about 85% so that the tips of the bill and tail stay inside the safe circle under circle and squircle masks. The circle-mask row in the preview shows the current fit.
- **Themed (monochrome) icon:** use the mono variant geometry. Horizon and Bill B rely on masks for their gaps. When converting to `VectorDrawable`, flatten each mask into explicit cut-out paths (a boolean subtract in any vector editor), because `VectorDrawable` has no mask support.
- **IDs:** each standalone SVG uses unique mask and clip IDs (`*f1` … `*f5`), so the files can be inlined together on one page.
- **Regenerating:** the preview inlines the same geometry recoloured per variant, so any change to an SVG must be mirrored in `preview.html`.

## Chosen mark: 5a Rune Duck

[`logo-5a.svg`](logo-5a.svg) is the BlueDucky mark and the source of truth; `docs/assets/icon.svg` is an identical copy. Everything else derives from it:

- **Adaptive icon:** `res/drawable/ic_launcher_foreground.xml` holds the 5a rune flattened to filled paths (bill gap cut out), inset 4% so every tip clears the 66 dp safe circle. `ic_launcher_monochrome.xml` is the same geometry in white; the background is flat ink `#0C0E11`.
- **In-app header:** `DuckMark` draws the launcher foreground.
- **Legacy mipmaps and `docs/assets/icon.png`:** rendered from 5a by `docs/assets/generators/icons.js`.
