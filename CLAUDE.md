# serpau-server

API de serpau., app privada de pareja: álbumes de fotos, reseñas de restaurantes y cafeterías, mapa de ciudades visitadas y sitios reseñados, y lista de deseos.
El frontend está en https://github.com/sergiorodriguezgarcia/serpau-client.

- Spring Boot 3.5, Java 21. Se despliega en Render (plan gratuito) con Docker (`render.yaml`).
- Base de datos y fotos en Supabase: Postgres en el esquema `serpau` (migraciones Flyway), Storage en el bucket privado `fotos`.
- Sin autenticación, por decisión expresa.
- Paquetes por módulo (`lugares`, `albumes`, `deseos`, `personas`), cada uno con `api`, `servicio`, `repositorio` y `dominio`. Lo transversal en `compartido`.
- Contrato de la API: `docs/api.md`. Cualquier cambio se refleja ahí y en el frontend.
- Se compila y ejecuta solo en Linux.
