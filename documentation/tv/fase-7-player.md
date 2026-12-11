# Fase 7 — Player TV

Espejo de `PlayerMobileScreen` adaptado a TV. Sin cambios de ViewModel,
rutas, lógica de reproducción ni strings.

## Qué cambió

- Loading con `MiteveLoadingTv` (antes texto plano "Cargando") y error con
  `MiteveErrorTv` (antes `PlayerError` de phone con botón no-TV) y foco
  inicial en reintentar.
- Video a pantalla completa como en phone: se quitó el padding de overscan
  del contenedor del `PlayerView` (lo encogía). Los overlays (título,
  calidad, saltar intro/créditos, fin) viven en un contenedor interior con
  `tvSafeArea()` y conservan sus offsets.
- Sin cambios: transporte (controlador de `PlayerView`, igual que phone;
  en TV el OK/pausa y flechas/seek los gestiona ese controlador),
  panel de calidad inline, overlay de fin con autoplay/siguiente/rever/
  volver, foco inicial en la raíz.

## No tocado a propósito

- `PlayerMobileScreen.kt` (incluido `PlayerError` compartido), ViewModel,
  rutas, `PlayerView` (`useController = true` en ambos).

## Qué verificar en el test final único

1. Loading muestra spinner rojo TV; error muestra pantalla TV con
   reintentar enfocado.
2. Reproducción a pantalla completa sin marcos (igual que phone),
   overlays dentro del área segura (título arriba-izq, ⚙ arriba-der).
3. D-pad: OK pausa/reanuda vía controlador, flechas seek, botones
   "Saltar intro/créditos" enfocables cuando aparecen.
4. Panel ⚙: calidades con ✓ actual + subtítulos, navegable y cerrable.
5. Fin: título, cuenta atrás de autoplay, siguiente/ver de nuevo/volver.
6. Sin barra de navegación en player (Fase 4) y back del sistema correcto.
