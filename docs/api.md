# API de serpau.

Base: `/api`. JSON en camelCase. Fechas `yyyy-MM-dd`, instantes ISO-8601 con zona.
Errores en `application/problem+json` (ProblemDetail): 400 validación, 404 no encontrado.
Sin autenticación.

## Tipos

```ts
type Categoria = 'RESTAURANTE' | 'CAFETERIA' | 'OTRO' | 'CIUDAD';   // CIUDAD: viajes, sin reseñas

interface Persona       { id: number; nombre: string }

interface LugarResumen  { id: string; nombre: string; categoria: Categoria; direccion: string | null;
                          latitud: number; longitud: number; visitas: number;
                          ultimaVisita: string | null; puntuacionMedia: number | null;
                          deseoPendiente: boolean }
interface LugarDetalle  { id: string; nombre: string; categoria: Categoria; direccion: string | null;
                          latitud: number; longitud: number; visitas: Visita[] }   // fecha desc
interface Visita        { id: string; lugarId: string; fecha: string; nota: string | null;
                          resenas: Resena[] }                                      // por personaId
interface Resena        { personaId: number; personaNombre: string; puntuacion: number;  // 1..5
                          precio: number | null;                                   // 1..4
                          texto: string | null; actualizadoEn: string }

interface AlbumResumen  { id: string; titulo: string; descripcion: string | null; fecha: string | null;
                          totalFotos: number; portadaUrl: string | null }          // miniatura firmada
interface AlbumDetalle  { id: string; titulo: string; descripcion: string | null; fecha: string | null;
                          portadaFotoId: string | null; fotos: Foto[] }            // tomadaEn asc, nulls last
interface Foto          { id: string; url: string; miniaturaUrl: string; ancho: number; alto: number;
                          tomadaEn: string | null; latitud: number | null; longitud: number | null;
                          lugarId: string | null }
interface Subida        { fotoId: string; ruta: string; rutaMiniatura: string;
                          urlSubida: string; urlSubidaMiniatura: string }

interface Deseo         { id: string; titulo: string; notas: string | null;
                          lugar: { id: string; nombre: string; categoria: Categoria;
                                   latitud: number; longitud: number } | null;
                          cumplidoEn: string | null; creadoEn: string }
```

## Endpoints

| Método | Ruta | Cuerpo | Respuesta |
|---|---|---|---|
| GET | `/salud` | | `{ "estado": "ok" }` (hace una consulta a la BD) |
| GET | `/personas` | | `Persona[]` |
| GET | `/lugares?categoria=` | | `LugarResumen[]`, por `ultimaVisita` desc (nulls last) y `nombre` |
| POST | `/lugares` | `{ nombre, categoria, direccion?, latitud, longitud }` | 201 `LugarResumen` |
| GET | `/lugares/{id}` | | `LugarDetalle` |
| PUT | `/lugares/{id}` | igual que POST | `LugarResumen` |
| DELETE | `/lugares/{id}` | | 204 |
| POST | `/lugares/{id}/visitas` | `{ fecha, nota? }` | 201 `Visita` |
| PUT | `/visitas/{id}` | `{ fecha, nota? }` | `Visita` |
| DELETE | `/visitas/{id}` | | 204 |
| PUT | `/visitas/{id}/resenas/{personaId}` | `{ puntuacion, precio?, texto? }` | `Resena` (crea o actualiza; 400 si el lugar es una ciudad) |
| DELETE | `/visitas/{id}/resenas/{personaId}` | | 204 |
| GET | `/albumes` | | `AlbumResumen[]`, por `fecha` desc (nulls last) y `creadoEn` desc |
| POST | `/albumes` | `{ titulo, descripcion?, fecha? }` | 201 `AlbumResumen` |
| GET | `/albumes/{id}` | | `AlbumDetalle` |
| PUT | `/albumes/{id}` | igual que POST | `AlbumResumen` |
| DELETE | `/albumes/{id}` | | 204 (borra también sus ficheros) |
| PUT | `/albumes/{id}/portada` | `{ fotoId }` | 204 |
| POST | `/albumes/{id}/fotos/subidas` | | 201 `Subida` |
| POST | `/albumes/{id}/fotos` | `{ fotoId, ruta, rutaMiniatura, ancho, alto, tomadaEn?, latitud?, longitud?, lugarId? }` | 201 `Foto` |
| DELETE | `/fotos/{id}` | | 204 (borra también sus ficheros) |
| GET | `/deseos?estado=PENDIENTE\|CUMPLIDO` | | `Deseo[]` (pendientes por `creadoEn` desc, cumplidos por `cumplidoEn` desc) |
| POST | `/deseos` | `{ titulo, notas?, lugarId? }` | 201 `Deseo` |
| PUT | `/deseos/{id}` | igual que POST | `Deseo` |
| DELETE | `/deseos/{id}` | | 204 |
| POST | `/deseos/{id}/cumplir` | `{ fecha }` | `Deseo`; si tiene lugar, crea una visita con esa fecha |
| POST | `/deseos/{id}/reabrir` | | `Deseo` (`cumplidoEn` a null; no borra la visita) |

## Subida de fotos

1. El cliente comprime la foto (JPEG, lado largo 2048 px) y genera la miniatura (lado largo 480 px). Antes lee del EXIF la fecha y el GPS.
2. `POST /albumes/{id}/fotos/subidas` devuelve dos URLs firmadas de Supabase Storage.
3. El cliente hace `PUT` de cada fichero a su URL con `Content-Type: image/jpeg`.
4. `POST /albumes/{id}/fotos` registra la foto. El backend comprueba que las rutas son `albumes/{albumId}/{fotoId}.jpg` y `albumes/{albumId}/{fotoId}_min.jpg`.

Las URLs de lectura (`url`, `miniaturaUrl`, `portadaUrl`) son URLs firmadas válidas 24 h.
