---
name: Aurora Liquid Glass
colors:
  surface: '#11131c'
  surface-dim: '#11131c'
  surface-bright: '#373942'
  surface-container-lowest: '#0b0e16'
  surface-container-low: '#191b24'
  surface-container: '#1d1f28'
  surface-container-high: '#272a33'
  surface-container-highest: '#32343e'
  on-surface: '#e1e1ee'
  on-surface-variant: '#bdc8d1'
  inverse-surface: '#e1e1ee'
  inverse-on-surface: '#2e3039'
  outline: '#87929a'
  outline-variant: '#3e484f'
  surface-tint: '#7bd0ff'
  primary: '#8ed5ff'
  on-primary: '#00354a'
  primary-container: '#38bdf8'
  on-primary-container: '#004965'
  inverse-primary: '#00668a'
  secondary: '#d0bcff'
  on-secondary: '#3c0091'
  secondary-container: '#571bc1'
  on-secondary-container: '#c4abff'
  tertiary: '#e1c0ff'
  on-tertiary: '#490081'
  tertiary-container: '#ce9cff'
  on-tertiary-container: '#5f2198'
  error: '#ffb4ab'
  on-error: '#690005'
  error-container: '#93000a'
  on-error-container: '#ffdad6'
  primary-fixed: '#c4e7ff'
  primary-fixed-dim: '#7bd0ff'
  on-primary-fixed: '#001e2c'
  on-primary-fixed-variant: '#004c69'
  secondary-fixed: '#e9ddff'
  secondary-fixed-dim: '#d0bcff'
  on-secondary-fixed: '#23005c'
  on-secondary-fixed-variant: '#5516be'
  tertiary-fixed: '#f0dbff'
  tertiary-fixed-dim: '#ddb8ff'
  on-tertiary-fixed: '#2c0051'
  on-tertiary-fixed-variant: '#62259b'
  background: '#11131c'
  on-background: '#e1e1ee'
  surface-variant: '#32343e'
typography:
  display-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 56px
    fontWeight: '700'
    lineHeight: 64px
    letterSpacing: -0.03em
  display-lg-mobile:
    fontFamily: Plus Jakarta Sans
    fontSize: 40px
    fontWeight: '700'
    lineHeight: 48px
    letterSpacing: -0.025em
  headline-xl:
    fontFamily: Plus Jakarta Sans
    fontSize: 40px
    fontWeight: '600'
    lineHeight: 48px
    letterSpacing: -0.02em
  headline-xl-mobile:
    fontFamily: Plus Jakarta Sans
    fontSize: 30px
    fontWeight: '600'
    lineHeight: 38px
    letterSpacing: -0.02em
  headline-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 32px
    fontWeight: '600'
    lineHeight: 40px
    letterSpacing: -0.015em
  headline-lg-mobile:
    fontFamily: Plus Jakarta Sans
    fontSize: 24px
    fontWeight: '600'
    lineHeight: 32px
    letterSpacing: -0.01em
  headline-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 24px
    fontWeight: '600'
    lineHeight: 32px
    letterSpacing: -0.01em
  headline-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 20px
    fontWeight: '600'
    lineHeight: 28px
    letterSpacing: -0.005em
  body-xl:
    fontFamily: Inter
    fontSize: 18px
    fontWeight: '400'
    lineHeight: 28px
    letterSpacing: -0.005em
  body-lg:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
    letterSpacing: 0em
  body-md:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
    letterSpacing: 0.005em
  body-sm:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '400'
    lineHeight: 16px
    letterSpacing: 0.01em
  label-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 14px
    fontWeight: '600'
    lineHeight: 20px
    letterSpacing: 0.01em
  label-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 12px
    fontWeight: '600'
    lineHeight: 16px
    letterSpacing: 0.02em
  label-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 10px
    fontWeight: '700'
    lineHeight: 14px
    letterSpacing: 0.04em
rounded:
  sm: 0.5rem
  DEFAULT: 1rem
  md: 1.5rem
  lg: 2rem
  xl: 3rem
  full: 9999px
spacing:
  gutter: 1.5rem
  gutter-sm: 1rem
  gutter-lg: 2rem
  margin: 1.5rem
  margin-sm: 1rem
  margin-lg: 3rem
  space-xs: 0.25rem
  space-sm: 0.5rem
  space-md: 1rem
  space-lg: 1.5rem
  space-xl: 2.5rem
---

## Brand & Style

This design system unites optical glass translucency, liquid crystal refractivity, and atmospheric fluid light into a tactile, crystalline interface. Rooted in spatial computing aesthetics, physical optical properties, and serene luxury, it evokes weightlessness, pristine technological craft, and calm clarity. 

The aesthetic fuses **Glassmorphism** and **Tactile Optical Materiality**:
- **Multi-layered Translucency**: Panels mimic high-index refractive glass floating above an atmospheric field.
- **Iridescent Caustics**: Subtle spectral refractions—whisper-soft shifts between electric cyan, polar blue, and crystalline violet—dance along borders and specular rims.
- **Physical Optical Restraint**: Zero garish neon borders, flat plastic fills, or abrasive skeuomorphism. Depth is achieved strictly through physical optics: light capture, internal reflection, ultra-diffused atmospheric backdrops, and micron-fine gradient edges.

## Colors

The palette reproduces organic atmospheric phenomena across liquid crystal structures. The interface automatically responds to system-level appearance settings without redundant client toggles.

### Palette Architecture
- **Primary (`#38bdf8`) — Electric Cyan**: Emulates concentrated optical refractions; reserved for primary focal actions, active specular glints, and energetic indicators.
- **Secondary (`#8b5cf6`) — Aurora Violet**: Represents subterranean atmospheric depths; used for ambient radiance fields, depth cues, and subtle secondary interactions.
- **Tertiary (`#c084fc`) — Lavender Prismatic**: Provides prismatic edge reflections, chromatic fringes, and refined badges.
- **Neutral (`#060810`) — Obsidian Midnight**: The core dark ground plane, absorbing glare and allowing chromatic light layers to refract naturally.

### Environmental Adaptive Modes
- **Dark Mode (Default)**: Deep obsidian canvas (`#060810`) complemented by internal vitreous surface containers (`rgba(255, 255, 255, 0.04)` to `rgba(255, 255, 255, 0.09)`). Fluid background caustic glows in low-opacity violet (`rgba(139, 92, 246, 0.12)`) and cyan (`rgba(56, 189, 248, 0.08)`).
- **Light Mode**: Luminous pearl-white canvas (`#F7F9FD`) layered with milky quartz glass (`rgba(255, 255, 255, 0.65)` to `rgba(255, 255, 255, 0.85)`), deep indigo text (`#0E1322`), and icy blue-silver ambient refractions.

## Typography

The typographic hierarchy harmonizes geometric precision with utilitarian optical fidelity:
- **Headlines & Expressive Chrome (Plus Jakarta Sans)**: Delivers sculpted geometric modernism with subtle organic terminal curves that mirror the pill-shaped silhouettes of the glass containers.
- **Reading & Functional Copy (Inter)**: Handles continuous content flows and dense data matrices, maintaining pristine character distinction against dynamic, frosted translucent backgrounds.
- **Legibility Guidelines on Glass**: When setting light copy over translucent panels, text must maintain minimum 65% contrast purity against the calculated average luminance of the blurred background. Never drop body opacity below 75% white (`rgba(255, 255, 255, 0.75)`) on dark glass or 80% dark slate (`rgba(14, 19, 34, 0.80)`) on light glass.

## Layout & Spacing

Spatial cadence reflects fluid expansion and deliberate optical insulation. Layouts rely on ample visual breathing room to ensure translucent materials do not muddy overlapping content.

### Grid Architecture
- **Desktop (>= 1024px)**: 12-column responsive fluid grid, `2rem` gutters, `3rem` canvas margins. Floating modular windows and wide-ratio glass panes.
- **Tablet (768px - 1023px)**: 8-column grid, `1.5rem` gutters, `2rem` canvas margins. Floating sidebars collapse into suspended pill docks.
- **Mobile (<= 767px)**: 4-column grid, `1rem` gutters, `1rem` edge margins. Primary view transforms into stacked translucent sheet layers with anchored bottom docks.

### Spacing Principles
Translucent glass elements demand generous exterior padding (`space-lg` to `space-xl`) to establish negative space between blurred fields. Internal padding within glass cards must never fall below `space-md` (`1rem`) to keep text clearly inside the perimeter specular highlight rim.

## Elevation & Depth

Depth is treated as physical optical thickness and elevation above atmospheric backdrops, achieved via multi-layered refraction rather than simple opaque drop shadows:

1. **Backdrop Refraction**:
   All surface planes enforce a signature frosted transmission:
   `backdrop-filter: blur(36px) saturate(210%)`
   This hyper-saturates underlying atmospheric glow colors while rendering underlying structural forms into soft, cohesive gradients.

2. **Specular Rim Reflections (Micro-Borders)**:
   Elevated surfaces must never use solid opaque strokes. Borders are rendered using 1px gradient rings simulating directional light catching a polished bevel:
   - *Top/Left edge*: `rgba(255, 255, 255, 0.45)` transitioning into `rgba(56, 189, 248, 0.30)` (cyan reflection).
   - *Bottom/Right edge*: `rgba(139, 92, 246, 0.15)` fading into `rgba(255, 255, 255, 0.05)`.
   In Light Mode, replace the upper rim with pure white specular brilliance (`rgba(255, 255, 255, 0.85)`) over subtle slate contouring (`rgba(14, 19, 34, 0.08)`).

3. **Multi-tier Ambient Shadows**:
   Shadows simulate physical light passing through crystalline structures:
   - **Level 1 (Subtle Panes/Cards)**: `0 8px 32px -4px rgba(0, 0, 0, 0.35), 0 2px 8px -2px rgba(6, 8, 16, 0.4)`.
   - **Level 2 (Floating Docks, Overlays)**: `0 16px 48px -8px rgba(0, 0, 0, 0.5), 0 4px 16px 0 rgba(56, 189, 248, 0.08)`.
   - **Level 3 (Modals & Focus Elements)**: `0 24px 64px -12px rgba(0, 0, 0, 0.65), 0 0 40px -4px rgba(139, 92, 246, 0.15)`.

4. **Internal Liquid Gloss**:
   A delicate top-to-bottom inner gradient wash (`background: linear-gradient(135deg, rgba(255, 255, 255, 0.08) 0%, rgba(255, 255, 255, 0.01) 100%)`) creates visual volume without sacrificing translucency.

## Shapes

The geometric identity relies on soft capsule contours, pebble geometries, and curved crystal perimeters (Level 3: Pill-shaped).

- **Pill Elements (`border-radius: 9999px`)**: Interactive buttons, floating dock chassis, search inputs, tags, and segmented pills.
- **Glass Cards & Windows (`border-radius: 2rem` to `3rem`)**: Primary content sheets, modal dialogues, and visual cards.
- **Interior Sub-elements (`border-radius: 1rem` to `1.5rem`)**: Inner list items, nested inputs, and image media wrappers.

Curves match the surface tension of liquid droplets, preventing sharp angles from disrupting the smooth refraction gradients along perimeter rims.

## Components

### Buttons
- **Primary Liquid**: Curvature `9999px`. Filled with fluid cyan-to-violet refraction (`linear-gradient(135deg, #38bdf8 0%, #8b5cf6 100%)`). Overlay a specular top-edge gloss (`inset 0 1px 0 rgba(255, 255, 255, 0.4)`). Text: pure white `label-lg`.
- **Secondary Glass**: Curvature `9999px`. Background `rgba(255, 255, 255, 0.06)`, `backdrop-filter: blur(36px) saturate(210%)`. 1px iridescent perimeter stroke. On hover, increase background tint to `rgba(255, 255, 255, 0.12)` and cast an ambient cyan glow (`0 0 20px rgba(56, 189, 248, 0.25)`).

### Floating Liquid Dock
- Suspended navigation bar pinned horizontally with bottom clearance (`space-lg`).
- Fully rounded capsule enclosure (`9999px`) enveloped in `backdrop-filter: blur(40px) saturate(220%)`.
- 1px whisper-thin gradient perimeter rim with cyan-lavender spectral highlights.
- Dock items utilize tactile pill highlights on selection (`rgba(255, 255, 255, 0.15)`) coupled with an ethereal cyan caustic glow spot directly beneath the active glyph.

### Cards & Panels
- Translucent container with internal liquid gloss, minimum padding of `1.5rem`, and `2rem` rounded corners.
- Specular rim reflecting lighter light on top edge, trailing to soft transparency on bottom edge.
- Subtle nested depth: content within cards rests on secondary recessed glass wells (`rgba(0, 0, 0, 0.2)` on dark, `rgba(255, 255, 255, 0.4)` on light).

### Input Fields
- Capsule profile (`9999px`) or soft pill (`1rem`), background `rgba(255, 255, 255, 0.04)`.
- Rest state: 1px border `rgba(255, 255, 255, 0.12)`.
- Active/Focused state: Specular border intensifies to vibrant cyan (`#38bdf8`) with an optical caustic halo (`box-shadow: 0 0 16px rgba(56, 189, 248, 0.3)`). Placeholder text set in `rgba(255, 255, 255, 0.4)`.

### Chips & Filter Pills
- Petite pill contour (`border-radius: 9999px`), padding `0.25rem 0.75rem`.
- Inactive: Frosted translucent quartz (`rgba(255, 255, 255, 0.05)`).
- Active: Prismatic lavender border with subtle inner iridescent wash (`linear-gradient(135deg, rgba(56, 189, 248, 0.2), rgba(139, 92, 246, 0.2))`).

### Checkboxes & Radios
- Radios are concentric crystalline rings; checkboxes are soft-rounded capsules (`0.375rem`).
- Unchecked: 1px specular rim border around an optical void (`rgba(255, 255, 255, 0.08)`).
- Checked: Electric cyan fill, displaying a high-contrast white check or radial dot, shielded by a `0 0 12px rgba(56, 189, 248, 0.45)` light bloom.

### Lists
- Frameless, fluid rows separated by subtle gradient dividers (`linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.08), transparent)`).
- Interactive rows transition to an elevated rounded glass highlight pill on hover (`rgba(255, 255, 255, 0.05)`).