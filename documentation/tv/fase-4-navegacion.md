# Fase 4 — Navegación global TV

Equivalente TV de la bottom bar de phone. Sin cambios de rutas, destinos,
ViewModels, lógica ni strings.

## Qué cambió

- `presentation/components/MiteveNavBarTv.kt` (nuevo): barra superior de
  pestañas con las mismas 6 entradas y el mismo orden que phone (Inicio,
  Películas, Series, Buscar, Descargas, Cuenta; iconos y textos reusados de
  `BOTTOM_BAR_DESTINATIONS` + `PROFILE_DESTINATION`). Chips TV enfocables
  por D-pad con seleccionado claro; misma regla que `MiteveBottomBar`
  (detalle→Inicio, género→Buscar, profile/*→Cuenta). Se usó `FilterChip`
  (API ya probada en el repo) en vez de `TabRow` porque el test visual es
  diferido y el chip da foco+seleccionado garantizados.
- `MiteveApp.kt`: slot `topBar` solo en TV y solo fuera de pantalla completa
  (mismo conjunto que phone: sin barra en player, detail, login, register,
  switch, maintenance, not-found). El `onNavigate` replica el de phone
  (`popUpTo` start con `saveState`, `singleTop`, `restoreState`): el back del
  sistema y el estado de cada pestaña se comportan igual que en phone.
- `MiteveNavGraph.kt`: `guardedComposable` recibe `isTv` y el pendiente de
  Fase 3 (`:384`) queda resuelto: loading TV en TV, phone en phone. Sin
  cambios de rutas ni guards.

## No tocado a propósito

- Pantallas de features, player, ViewModels, destinos/rutas.
- `SnackbarHost` del Scaffold (phone): solo layout + snackbar de denegados;
  su look TV queda para pulido final si el test lo pide.

## Qué verificar en el test final único

1. En TV, barra superior visible en Home, Películas, Series, Buscar,
   Descargas y Cuenta; ausente en player, detail, login y demás
   pantalla-completa (igual que phone esconde su barra).
2. D-pad arriba desde el contenido llega a las pestañas; foco visible;
   Enter cambia de pestaña; la pestaña activa se ve seleccionada
   (detalle→Inicio, género→Buscar).
3. Back del sistema: detail/player vuelven a la pantalla anterior; desde una
   pestaña raíz no debe romper la pila (mismo comportamiento que phone).
4. Guard con sesión no lista muestra loading TV, no phone.
5. Phone intacto (bottom bar sin cambios).
