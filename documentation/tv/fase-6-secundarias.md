# Fase 6 — Secundarias TV + descargas en Detail

Espejos de phone con mismos textos e intents, adaptados a D-pad.
Sin cambios de lógica, ViewModels, rutas ni strings nuevos.

## Profiles (selección)

- Título `headlineSmall`, avatares (iniciales o foto 80.dp) y tarjeta de
  crear ("+"/"Agregar") como en phone; fila en vez de grid (D-pad).
- Alta de perfil: el diálogo de phone pasa a sección inline (nombre +
  Crear/Cancelar) — en TV no hay patrón de diálogo. Mismos intents.
- Error con foco inicial; raíz con `tvSafeArea()`.

## ProfileDetail

- Raíz con `tvSafeArea()` + foco inicial, error con foco.
- Nombre a `titleLarge` (jerarquía phone), "perfil actual" `bodySmall`,
  mensaje en color error, historial con `headlineSmall` y cards con
  título `titleMedium` + caption `bodySmall`.
- Edición de nombre inline (ya existía en TV): se conserva, es el patrón
  correcto frente al diálogo de phone.

## Downloads

- Estructura phone (cabecera, tarjeta de almacenamiento, lista; mismo vacío
  largo) con `tvSafeArea()` y foco inicial.
- StorageCard: ubicación `titleMedium`, usos `bodySmall`, "Cambiar cuota"
  secundario; presets como chips con "(actual)" + Cancelar (diálogo →
  expansión inline, deriva de `showQuotaDialog`, sin estado local).
- DownloadCard: título, T/E o tipo, tamaño, barra de progreso phone
  (neutra al theme) + "ESTADO %" y Pausar/Reanudar/Quitar secundarios.

## Cuenta (Profile)

- `tvSafeArea()` + foco inicial, estilos phone (título, nombre, rol
  "Administrador/Usuario" — faltaba en TV), mismos espaciados.
- Botón "Administración" para admins (faltaba en TV, misma ruta) y enlaces
  de ayuda como `OutlinedButton` (enfocables; el `TextButton` de phone no
  muestra foco en TV).

## Admin

Placeholder intencional (gestión solo en teléfono): solo `tvSafeArea()`.

## Diferido de Fase 3 resuelto: descargas en Detail TV

- `DetailTvDownloadControl` (privado del archivo): espejo de
  `DownloadButton` con botones tv, mismos estados y textos; película en el
  header y por episodio en compacto.
- `DetailTvBulkRow` (privado): temporada directa + rango por capítulos con
  campos inline (diálogo → expansión, mismo filtro de dígitos y textos).
- Mismos intents y `buildDownloadKey` que phone; sin lógica nueva.

## Qué verificar en el test final único

1. Perfiles: avatares, crear inline (nombre→Crear), seleccionar entra.
2. Detalle de perfil: editar nombre inline, guardar/cancelar, historial
   navegable, errores en rojo.
3. Descargas: tarjeta de cuota con presets y Cancelar, progreso y
   Pausar/Reanudar/Quitar por item, vacío con storage visible.
4. Cuenta: rol visible, Administración solo para admins, ayudas y
   diagnóstico con foco.
5. Detail: botón de película y por episodio cambian según estado
   (Descargar→progreso→Descargado/Reanudar), bulk por temporada y por
   rango; sin diálogos modales.
6. Phone intacto.
