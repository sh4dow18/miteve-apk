# Fase 1 — Fundación TV: inventario + tokens

Objetivo: que el TV se vea como el phone, adaptado a 10 pies (misma jerarquía,
misma paleta, tipos más grandes, foco D-pad visible). Esta fase solo pone la
fundación; no cambia navegación ni pantallas.

## 1. Inventario phone vs TV (21 features, paridad estructural OK)

Todas las features tienen gemela TV compartiendo ViewModel + UiState.
El problema no es falta de pantallas: es divergencia visual.

| Feature | Phone | TV | Divergencia visual (raíz del "se ve mal") |
|---|---|---|---|
| home | HomeScreen | HomeTvScreen | Doble overscan (pantalla 48/27 + hero/rows repiten padding); texto debug "TV • D-pad" solo en TV; títulos con escala distinta a phone |
| detail | DetailScreen | DetailTvScreen | Hero TV sin artwork de fondo ni chips de género, metadata en texto plano; comentarios y valoración con controles distintos (botones −/+ en vez de MiteveStarsInput); mezcla OutlinedTextField de phone dentro de TV |
| browse/movies/series/genre/search | Screens | TvScreens | Misma estructura de rows; cards TV con maxLines 1 vs 2 en phone, tipografía de otro theme |
| login/register/profiles/profile/profiledetail | Screens | TvScreens | Formularios phone (textfield/chips) sin equivalente D-pad sistemático |
| player | PlayerMobileScreen | PlayerTvScreen | Controles touch vs D-pad (se audita en su fase) |
| downloads/admin/faq/suggest/bugreport/appinfo/maintenance/notfound | Screens | TvScreens | Estados loading/error/empty con componentes de phone (ver §2) |

Componentes compartidos auditados: `ContentCard` vs `ContentCardTv`,
`ContentRow` vs `ContentRowTv`, `HeroSection` vs `HeroSectionTv`.

## 2. Causas raíz (verificadas en código)

1. `TvMiteveTheme` solo definía 4 colores (sin onBackground, surfaceVariant,
   secondary/tertiary) y ninguna tipografía → la TV usaba defaults de
   tv-material, no la identidad Miteve. **Corregido en esta fase.**
2. `MiteveLoading/MiteveError/MiteveEmpty` usan Material3 de phone
   (tipografía y Button phone) también en TV. Pendiente: variantes TV o
   hacerlos agnósticos al theme (fase 2).
3. Doble padding de overscan: la pantalla aplica 48/27 y `HeroSectionTv` /
   `ContentRowTv` vuelven a aplicar overscan interno. Regla desde ahora:
   **overscan una sola vez, en el contenedor raíz**.
4. Foco ad hoc: `ContentCardTv` usaba borde 2.dp + escala 1.1 (recorta cards
   vecinas); botones TV sin foco unificado. **Tokenizado en esta fase.**
5. Hero TV pierde metadata (sin `MiteveStars`, sin chips de género/edad) y usa
   altura fija distinta sin gradiente equivalente al phone.

## 3. Tokens nuevos (reutilizan el theming existente)

- `TvTheme.kt`: scheme oscuro completo en paridad con `Theme.kt`
  (background #141414, mismos roles) + `MiteveTvTypography` (jerarquía phone
  ×1.25 para 10 pies).
- `TvDimens.kt`: `safeAreaHorizontal/Vertical` (alias del overscan existente),
  `rowSpacing` 24.dp, `cardSpacing` 16.dp, `heroHeight` 360.dp,
  `focusBorderWidth` 3.dp, `focusedScale` 1.08, `minClickableSize` 48.dp.

Nada de pantallas ni navegación tocado en esta fase.

## 4. Qué verificar en el emulador Television_1080p

1. Compila e instala; abrir Home en TV: fondo #141414, títulos de sección
   grandes pero con la misma jerarquía que phone (comparar lado a lado).
2. Navegar con D-pad por cards: borde blanco 3.dp + zoom leve, sin recortes.
3. Hero legible a distancia (título 36.sp, cuerpo 18.sp).
4. Sin cambios en phone (MobileActivity intacto).

## 5. Siguientes fases propuestas

- Fase 2: aplicar tokens a componentes compartidos (cards, rows, hero,
  feedback loading/error) + regla de overscan único.
- Fase 3: Home + Detail en TV espejando phone.
- Fase 4: resto de pantallas por grupos (auth, catálogos, descargas, info).
