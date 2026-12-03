# serpau-server

API de serpau. con Spring Boot 3.5 y Java 21. Contrato en `docs/api.md`.
El frontend está en [serpau-client](https://github.com/sergiorodriguezgarcia/serpau-client).

## Variables de entorno

Copia `.env.example` a `.env` y rellénalo.

| Variable | Dónde se obtiene |
|---|---|
| `DATABASE_URL` | Supabase > Connect > **Session pooler**. Pásala a formato JDBC: `jdbc:postgresql://<host>:5432/postgres?sslmode=require` |
| `DATABASE_USER` | El usuario del pooler, con la forma `postgres.<referencia-del-proyecto>` |
| `DATABASE_PASSWORD` | La contraseña de la base de datos del proyecto |
| `SUPABASE_URL` | Project Settings > API > Project URL |
| `SUPABASE_SERVICE_KEY` | Project Settings > API Keys > clave secreta (`service_role` o `sb_secret_...`) |
| `FRONTEND_URL` | Orígenes permitidos para CORS, separados por comas (por ejemplo `https://serpau.vercel.app`) |
| `STORAGE_BUCKET` | Por defecto `fotos`. El bucket privado se crea solo al arrancar |

Se usa el *session pooler* porque la conexión directa de Supabase solo funciona por IPv6 y Render no lo admite.

Las tablas se crean con Flyway en el esquema `serpau`, que Supabase no expone por su API pública.

## Compilar y arrancar (Linux)

Con Docker:

```bash
docker build -t serpau-api .
docker run --env-file .env -p 8080:8080 serpau-api
```

Con Maven (Java 21):

```bash
set -a && . ./.env && set +a
mvn spring-boot:run
```

Tests unitarios (no necesitan base de datos):

```bash
mvn test
```

Documentación OpenAPI en `http://localhost:8080/api/docs/ui`.

## Despliegue en Render

1. En Render: New > Blueprint y elige este repositorio. Render lee `render.yaml`.
2. Rellena las variables de entorno de la tabla anterior.
3. Comprueba `https://<tu-servicio>.onrender.com/api/salud`.

El plan gratuito de Render apaga el servicio tras 15 minutos sin uso, y Supabase pausa el proyecto tras 7 días sin actividad.
En [cron-job.org](https://cron-job.org) crea una tarea que haga `GET https://<tu-servicio>.onrender.com/api/salud` cada 10 minutos.
Esa llamada consulta la base de datos, así que evita las dos cosas.
