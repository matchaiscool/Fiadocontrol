# FiadoControl

Aplicación web para que pequeñas tiendas administren ventas al fiado, cuotas, estados de cuenta y pagos. Trabajo final del curso SI642.

## Arquitectura

| Parte | Tecnología |
|---|---|
| Frontend | Angular, servido por nginx en el puerto 80 |
| Backend | Java 21, Spring Boot y JWT en el puerto 8080 |
| Base de datos | PostgreSQL 19 |

El navegador entra por nginx, que envía `/api` al backend. El backend guarda los datos en PostgreSQL.

## Ejecutar con Docker

Se necesita Docker con Compose.

```bash
docker compose up --build
```

Abra `http://localhost`. Los puertos 80, 8080 y 5432 deben estar libres.

## Ejecutar sin Docker completo

Se necesitan Java 21, Node 22 y PostgreSQL.

```bash
# Base de datos
docker compose up -d db

# Backend, usando el usuario y la contraseña de .env
cd backend
SPRING_DATASOURCE_USERNAME=usuario SPRING_DATASOURCE_PASSWORD=clave sh ./mvnw spring-boot:run

# Frontend, en otra terminal
cd frontend
npm ci
npm start
```

## Cuentas demo

Contraseña de todas: `123456`. Son solo para pruebas.

| Rol | Correo |
|---|---|
| Administrador del sistema | admin@fiadocontrol.com |
| Administrador de tienda | tienda@fiadocontrol.com |
| Cliente | juan.perez@correo.com |
| Cliente | maria.lopez@correo.com |
| Cliente | carlos.ramirez@correo.com |

## Pruebas

Las pruebas del backend necesitan PostgreSQL encendido y las variables indicadas arriba.

```bash
cd backend && sh ./mvnw test
cd frontend && npm run build && npx ng test --watch=false
```

## Documentos

- [Casos de prueba](docs/CASOS_DE_PRUEBA.md)
- [Guía de despliegue y límites conocidos](docs/DESPLIEGUE.md)
- [Plantilla del informe](docs/PLANTILLA_INFORME.md)
- [Guion del video y la sustentación](docs/GUION_DEMO.md)
- [Script SQL](database/fiadocontrol.sql)
