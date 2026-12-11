# Fase 3 — Home + Detail TV espejando phone

Mismo orden y jerarquía que las gemelas phone, adaptado a 10 pies.
Sin cambios de lógica, ViewModels, navegación ni strings.

## HomeTvScreen

Ya traía el mismo orden de secciones que phone (hero, continuar viendo,
recomendaciones, novedades, próximos, favoritos, volver a ver, tendencias);
faltaba rematar:

- Feedback TV (`MiteveLoadingTv` / `MiteveErrorTv` con foco inicial en
  reintentar / `MiteveEmptyTv`) en vez de phone.
- Raíz con `tvSafeArea()` (overscan único) en vez de padding manual.
- Fuera el item debug "TV • D-pad: flechas + Enter" (divergencia con phone).
- Ritmo vertical: se deja el de los componentes Fase 2 (títulos 12.dp,
  cards 16.dp, hero 360.dp, tipos ×1.25); sin `spacedBy` extra para no
  sobreairear sin verificación visual.

## DetailTvScreen

Reescritura de la cabecera y secciones espejo de `DetailScreen`:

- Backdrop con `TvDimens.heroHeight`, título `displaySmall`, metadata igual
  que phone (`MiteveStars` + chip edad + año), tagline, sinopsis `bodyLarge`.
- Géneros como chips decorativos (sin onClick: no atrapan foco D-pad) y
  "Nota de Miteve", como en phone.
- Acciones con la misma jerarquía que phone: play primario (deshabilitado si
  `comingSoon`, como phone), favorito y quitar-de-continuar-viendo en
  `OutlinedButton`, mismos textos.
- Episodios: cover 180.dp, título `titleMedium` 2 líneas, descripción
  `bodyMedium` 3 líneas, botón "Ver E{n}".
- Similar con `ContentRowTv`; comentarios con nombre `titleSmall` + estrellas
  + mensaje; entrada de comentario con stepper −/+ (nativo D-pad), mismo
  criterio de habilitado que phone y mismo campo de texto.
- Mensaje de estado como texto (equivalente TV del snackbar de phone).

## Feedback TV adoptado en todas las pantallas TV

Swap mecánico phone → TV (misma firma y textos) en Browse, Detail, Downloads,
Genre, Home, Movies, ProfileDetail, Profiles, Search, Series y Suggest.
Solo Home y Detail pasan foco inicial al reintentar; el resto usa autofoco.
`MiteveNavGraph` (línea 384) sigue con phone a propósito: es navegación
(Fase 4).

## Diferido a propósito (anotar para el test final)

1. **Descargas en Detail TV** (botón de película, por episodio, bulk por
   temporada/rango con diálogo y campos numéricos): necesitan patrón de
   entrada y diálogos TV; `DownloadButton` es táctil sin foco D-pad.
2. **Botón atrás explícito en Detail TV**: manda el back del sistema; evita
   strings nuevos.
3. **Campo de comentario en TV**: funciona vía IME del sistema; si en el
   test final resulta incómodo con D-pad, pedirá patrón propio en Fase 6.

## Qué verificar al final (test único)

1. Home TV lado a lado con phone: mismo orden de secciones, mismos textos,
   tipos grandes, foco blanco en cards y botones del hero.
2. Detail TV: backdrop, metadata con estrellas, géneros, nota, acciones
   (play deshabilitado en próximos), episodios, similar, comentarios y envío
   con el mismo criterio que phone.
3. Forzar error sin red en Home/Detail: pantalla de error TV con reintentar
   enfocado; loading spinner rojo; vacíos con tipografía TV.
4. Recorrer el resto de pantallas TV: feedback con look TV, sin cambios de
   lógica ni textos.
5. Phone intacto (ningún componente phone tocado).
