# Loanverse theme

Trust-oriented, no blue. **Teal** (calm, trust) + **amber** (premium, warmth) + **warm neutrals**.

## Design scale

- **Type**: 1.25 (Major Third). `--font-size-xs` (13px) through `--font-size-3xl` (36px).
- **Spacing**: 4px base, ~1.5 step. `--space-1` (4px) to `--space-20` (80px).
- **Radius**: `--radius-sm` (4px) to `--radius-2xl` (24px).
- **Motion**: `--duration-fast` (150ms), `--duration-normal` (250ms), `--duration-slow` (400ms). Easing: `--ease-out`, `--ease-in-out`.

## Light / dark

- Set `data-theme="light"` or `data-theme="dark"` on `<html>` (e.g. via `ThemeService`).
- Default: light. If no saved preference, `prefers-color-scheme: dark` selects dark.

## Usage

- **Glass**: `.glass`, `.glass-strong`, `.glass-card`, `.glass-panel`.
- **Animations**: `.animate-fade-in`, `.animate-slide-up`, `.animate-scale-in`, `.stagger-children`.
- **Skeletons**: `.skeleton`, `.skeleton-text`, `.skeleton-heading`, `.skeleton-avatar`, `.skeleton-card`, `.skeleton-table-row`, `.skeleton-button`.
- **Tokens**: Use CSS vars in components, e.g. `padding: var(--space-4); border-radius: var(--radius-lg); color: var(--color-text);`.

## Files

- `_variables.scss` — SCSS design tokens (scale, motion, z-index).
- `_light.scss` / `_dark.scss` — Color and glass variables per theme.
- `_tokens.scss` — Tokens as CSS custom properties.
- `_base.scss` — Body, headings, links, focus, selection.
- `_glass.scss` — Glassmorphism classes.
- `_animations.scss` — Keyframes and transition utilities.
- `_skeletons.scss` — Skeleton placeholders.
- `_bootstrap-overrides.scss` — Cards, buttons, forms, tables aligned to theme.
