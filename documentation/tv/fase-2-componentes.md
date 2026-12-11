# Fase 2 — Componentes compartidos TV

Aplica los tokens de Fase 1 a los componentes que ya usan las pantallas TV.
Sin cambios de lógica, ViewModels, navegación ni strings.

## Qué cambió

- `core/ui/tv/TvFoundation.kt` (nuevo): `TvFocus.border()/scale()` (borde
  3.dp + escala 1.08 en un solo lugar) y `Modifier.tvSafeArea()` para que la
  Fase 3 aplique el overscan una sola vez en cada raíz.
- `core/ui/components/MiteveFeedbackTv.kt` (nuevo): `MiteveLoadingTv`,
  `MiteveErrorTv`, `MiteveEmptyTv`. Misma firma y textos que phone, pero con
  tv-material (botón reintentar enfocable por D-pad) y `MiteveTvTypography`.
  Aún sin uso: las pantallas los adoptan en Fase 3.
- `ContentCardTv`: foco unificado vía `TvFocus`, ancho por token, título a
  2 líneas como en phone, etiqueta de tiempo con `labelSmall`.
- `ContentRowTv`: eliminado el overscan interno (título y `LazyRow`); queda
  solo el de la raíz. Separación por `TvDimens.cardSpacing`, respiro final
  para la última card con foco.
- `HeroSectionTv`: eliminado el overscan interno, alto por token (360.dp),
  metadata igual que phone (`MiteveStars` + chip de edad + año). El chip de
  edad es decorativo (sin onClick) para no atrapar el foco del D-pad; los
  botones de acción siguen siendo tv `Button` enfocables.

## Nota de alcance

La orden mencionaba `core/ui` como write scope, pero cards/rows/hero viven en
`presentation/components/*Tv.kt`. Se tocaron igual porque el propio encargo los
nombra como objetivo ("cards, rows, hero") y son componentes compartidos, no
pantallas de features. No se tocó ninguna `*Screen.kt`, navegación,
ViewModels ni strings.

## Qué verificar en Television_1080p

1. Home/Browse/Movies/Series en TV: secciones alineadas al mismo margen
   (overscan único, sin doble sangría en hero y filas).
2. D-pad por cards: borde blanco 3.dp + zoom leve, sin recortes en vecinas;
   mismo foco en botones del hero.
3. Hero con estrellas, chip de edad y año como en phone; título grande legible.
4. Títulos de card a 2 líneas igual que phone.
5. Phone sin cambios (mismos componentes de phone intactos).

## Fase 3 (propuesto)

Adoptar en cada pantalla TV: `tvSafeArea()` en raíz, `Miteve*Tv` en
loading/error/empty, ritmo vertical entre secciones (`rowSpacing`).
