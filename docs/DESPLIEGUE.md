# Guía de despliegue

Todavía no hay proveedor elegido. La opción más directa es un servidor Linux (VPS) con Docker Compose, porque la configuración del repositorio ya está hecha para eso.

## VPS

1. Instale Docker con Compose y clone el repositorio.
2. Edite `.env` en el servidor y cambie usuario y contraseña de la base. No suba ese cambio.
3. Cree `docker-compose.override.yml` con una clave propia para las sesiones:

   ```yaml
   services:
     backend:
       environment:
         JWT_SECRET: "cadena larga y aleatoria, de 32 caracteres o más"
   ```

4. Ejecute:

   ```bash
   docker compose -f docker-compose.prod.yml -f docker-compose.override.yml up -d --build
   ```

5. Abra solo los puertos 80 y 443. El archivo de producción también publica el 8080: bloquéelo en el firewall del proveedor.
6. Configure un dominio y HTTPS con un proxy o con el proveedor.

Respaldo de datos:

```bash
docker compose -f docker-compose.prod.yml exec -T db sh -c 'pg_dump -U "$POSTGRES_USER" "$POSTGRES_DB"' > respaldo.sql
```

## Render o Railway

Esta opción no se ha probado. Cree PostgreSQL, un servicio desde `backend/` y otro desde `frontend/`. Configure `SPRING_PROFILES_ACTIVE=prod`, `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` y `JWT_SECRET`. Además, cambie `backend:8080` en `frontend/nginx.conf` por la dirección del backend.

## Revise antes de publicar

- Las cuentas demo vuelven a la contraseña `123456` en cada arranque (`DataInitializer`). Quítelo si usará datos reales.
- `.env` está guardado en Git. No ponga allí una clave real.
- CORS permite cualquier origen.
- La gestión de usuarios no separa el acceso por tienda.
- El servidor no revisa si un producto está activo al registrar una compra.
