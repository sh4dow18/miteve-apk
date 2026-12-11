# Fase 5 — Catálogo TV

Movies, Series, Search, Genre y Browse espejando sus gemelas phone.
Sin cambios de lógica, ViewModels, rutas, navegación ni strings nuevos
(solo se adoptan los textos ya existentes en phone para paridad).

## Movies / Series

Ya espejaban (hero + filas). Esta fase: raíz con `tvSafeArea()` en vez de
padding manual y foco inicial en el reintentar del error.

## Search

Divergencias cerradas vs phone:
- Cabecera "Buscar", campo con etiqueta "Buscar película o serie" y foco
  inicial en el campo (en TV, OK abre el IME del sistema: adaptación D-pad).
- Etiqueta de resultado (`resultLabel`) y sección de sugerencias iniciales
  (`defaultTitle` + grid) o vacío "Escribe al menos 3 letras para buscar".
- Grid de 3 columnas con `TvDimens.cardSpacing`, cards con formato
  "título • año" como en phone, vacío "No encontramos resultados" y la
  misma condición de error (`hasSubmitted`).
- Sin botón limpiar: el teclado del sistema ya trae borrado; evita un
  elemento no enfocable por D-pad.

## Genre

- Raíz con `tvSafeArea()`, subtítulo "Explora por género como en la web",
  grid con `cardSpacing`.
- Meta de cada item como en phone (año + chip de tipo decorativo, sin
  onClick para no atrapar foco).
- Paginación espejo de phone: botones ‹ › con la misma habilitación y la
  etiqueta "página / total".

## Browse

- Contenido extraído a `BrowseTvContent` con foco inicial (antes nada lo
  pedía), raíz con `tvSafeArea()` y foco en el reintentar del error.
- Backdrop con `TvDimens.heroHeight`, título con `sectionTitleVertical`,
  estrellas + texto de rating como en phone.
- Formulario espejo: etiqueta con "(mín. 10)", error en color error,
  botón con la misma habilitación (`!sending`) y etiqueta de envío.

## Qué verificar en el test final único

1. Movies/Series lado a lado con phone: mismo orden y textos, márgenes
   simples, foco en cards y hero.
2. Search TV: foco inicial en el campo, OK abre teclado, géneros navegan,
   sugerencias iniciales en grid, resultados "título • año", error solo
   tras buscar.
3. Genre TV: chips seleccionan, paginación ‹ › con límites, metas con chip.
4. Browse TV: foco inicial en contenido, estrellas visibles, envío con
   estados (habilitado/enviando) como phone.
5. Phone intacto.
