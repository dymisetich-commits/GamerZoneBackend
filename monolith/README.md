# GamerZone

El proyecto está organizado en dos carpetas: `frontend` (React + Vite) y `backend` (Spring Boot, MySQL y configuración de Docker Compose).

## Levantar el proyecto con Docker

Desde PowerShell, ejecuta:

```powershell
cd "C:\Users\dylan\OneDrive\Escritorio\GamerZone\backend"
docker compose up --build -d
docker compose ps
```

Abre la tienda en `http://localhost:5173` y Swagger en `http://localhost:8080/swagger-ui.html`. Para detener los servicios sin borrar los datos, ejecuta `docker compose down` desde la carpeta `backend`.

La contraseña del administrador local está en `backend/.env`, en `SEED_ADMIN_PASSWORD`; el correo es `admin@gamerzone.cl`.

## Backend — Spring Boot 3 + MySQL (DSY1104)

API REST oficial del proyecto **GamerZone**. El catálogo, la autenticación, los usuarios, las compras y los reportes funcionan como módulos de esta API.

Guías: [puesta en marcha y pruebas de Swagger](docs/PUESTA_EN_MARCHA_Y_PRUEBAS_API.md) y [explicación de las pruebas unitarias](docs/EXPLICACION_PRUEBAS.md).

## Requisitos
- **Java 17+**
- **Maven 3.9+**
- **MySQL 8+** corriendo en `localhost:3306`

## Configuración de Base de Datos (MySQL)
Por defecto (`src/main/resources/application.properties`), el backend se conecta a:
- URL: `jdbc:mysql://localhost:3306/gamerzone_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=America/Santiago&allowPublicKeyRetrieval=true`
- Usuario: `root`
- Contraseña: *(vacía por defecto; ajústa en `application.properties` si MySQL tiene clave)*

El esquema SQL de referencia se incluye en database/gamerzone_schema.sql. Al iniciar, el backend crea los 15 videojuegos iniciales. No crea cuentas con claves conocidas. Para cuentas de demostracion locales, define SEED_CUSTOMER_PASSWORD y SEED_ADMIN_PASSWORD con claves unicas.

Configura `APP_JWT_SECRET` con un secreto aleatorio de al menos 32 bytes y `DB_USERNAME` / `DB_PASSWORD` para MySQL.

## Ejecución y Pruebas
```bash
# Ejecutar en puerto 8080 (MySQL)
mvn spring-boot:run

# Ejecutar pruebas unitarias y de integración (H2 en memoria)
mvn test

# Compilar JAR ejecutable
mvn clean package
```

## Endpoints Principales y Swagger
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`
- **Auth:** `POST /api/auth/login`, `POST /api/auth/register`, `GET /api/auth/me`
- **Productos:** `GET /api/productos`, `GET /api/productos/{id}`, `POST /api/productos`, `PUT /api/productos/{id}`, `DELETE /api/productos/{id}`
- **Usuarios:** `GET /api/usuarios`, `POST /api/usuarios`, `PUT /api/usuarios/{id}`, `PUT /api/usuarios/perfil`, `PATCH /api/usuarios/{id}/bloqueo`, `PATCH /api/usuarios/{id}/rol`, `DELETE /api/usuarios/{id}`
- **Boletas:** `POST /api/boletas`, `GET /api/boletas/mis-boletas`, `GET /api/boletas`, `GET /api/boletas/usuario/{id}`, `PATCH /api/boletas/{id}/devolver`, `DELETE /api/boletas/{id}`
- **Reportes:** `GET /api/reportes/resumen`
