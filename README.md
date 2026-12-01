# GamerZone Backend — Spring Boot 3 + MySQL (DSY1104)

API REST oficial del proyecto **GamerZone**, desarrollada de forma independiente al Frontend React + Vite.

## Requisitos
- **Java 17+**
- **Maven 3.9+**
- **MySQL 8+** corriendo en `localhost:3306`

## Configuración de Base de Datos (MySQL)
Por defecto (`src/main/resources/application.properties`), el backend se conecta a:
- URL: `jdbc:mysql://localhost:3306/gamerzone_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=America/Santiago&allowPublicKeyRetrieval=true`
- Usuario: `root`
- Contraseña: *(vacía por defecto; ajústala en `application.properties` si tu MySQL tiene clave)*

El esquema SQL de referencia también se incluye en [`database/gamerzone_schema.sql`](database/gamerzone_schema.sql). Al iniciar, `DataInitializer` crea automáticamente los 15 videojuegos iniciales y las cuentas semilla:
- **Cliente:** `carlos.mendoza@gmail.com` / `Cliente123!`
- **Admin Principal:** `admin@gamerzone.cl` / `admin123`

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
