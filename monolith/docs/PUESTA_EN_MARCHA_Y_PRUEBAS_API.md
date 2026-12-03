# Puesta en marcha y pruebas de la API GamerZone

Guia local para iniciar MySQL, la API Spring Boot y el frontend con Docker Compose, y probar los endpoints mediante Swagger UI.

## Requisitos

- Windows 10/11 con Docker Desktop iniciado y modo Linux containers activo.
- Git (opcional, solo para clonar el repositorio).
- Puertos locales disponibles: `3307`, `8080` y `5173`.

## Preparar la configuracion

Abre PowerShell en la carpeta `backend` del proyecto:

```powershell
cd "C:\Users\dylan\OneDrive\Escritorio\GamerZone\GamerZoneBackend"
```

Si aun no existe `backend/.env`, crea una copia de la plantilla. No sobrescribas un `.env` existente:

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
```

Edita `backend/.env` y reemplaza las claves de ejemplo por contrasenas propias. `APP_JWT_SECRET` debe ser aleatoria y tener al menos 32 caracteres. No compartas ni subas `.env` al repositorio.

Opcionalmente, define `SEED_ADMIN_PASSWORD` y/o `SEED_CUSTOMER_PASSWORD` para crear las cuentas locales al iniciar el backend si todavia no existen:

| Cuenta | Identificador |
|---|---|
| Administrador | `admin@gamerzone.cl` |
| Cliente de prueba | `carlos.mendoza@gmail.com` |

Usa las contrasenas que configuraste en `.env`. No hay contrasenas predeterminadas publicadas. Tambin puedes crear un cliente desde la aplicacin o con `POST /api/auth/register`.

## Iniciar el sistema

Desde `backend`:

```powershell
docker compose up --build -d
docker compose ps
```

Espera a que MySQL y backend aparezcan como `healthy` y el frontend como `running` o `healthy`. La primera ejecucion descarga imgenes y compila los servicios, por lo que puede demorar.

Direcciones locales:

- Tienda: <http://localhost:5173>
- Swagger UI: <http://localhost:8080/swagger-ui.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>
- API de productos: <http://localhost:8080/api/productos>

Tambin puedes comprobar disponibilidad desde PowerShell:

```powershell
Invoke-RestMethod http://localhost:8080/api/productos
Invoke-WebRequest http://localhost:5173 -UseBasicParsing
```

La base de datos usa un volumen Docker y conserva sus datos al reiniciar o ejecutar `docker compose down`. Para detener los servicios sin borrar datos:

```powershell
docker compose down
```

`docker compose down -v` tambien elimina el volumen y todos los datos de la base; usalo solo si quieres reiniciar la base desde cero.

## Probar Swagger

1. Abre <http://localhost:8080/swagger-ui.html>.
2. Expande **Productos** y ejecuta `GET /api/productos`. Debe responder `200` con el catalogo. Este endpoint pblico sirve para comprobar API y base de datos.
3. Expande **Autenticacion** y ejecuta `POST /api/auth/login` con las credenciales configuradas. Ejemplo:

   ```json
   {
     "identificador": "admin@gamerzone.cl",
     "password": "LA_CLAVE_CONFIGURADA_EN_ENV"
   }
   ```

   La respuesta incluye `token`, `tipo` y `usuario`. Si no configuraste la cuenta, crea primero un usuario con `POST /api/auth/register` o define una contrasea de semilla y reinicia el backend.

4. Pulsa **Authorize** en Swagger UI e ingresa el JWT recibido, sin escribir `Bearer ` delante. Swagger aade el esquema Bearer automticamente. Confirma la autorizacion y cierra el dilogo.
5. Ejecuta `GET /api/auth/me` para comprobar el perfil autenticado.
6. Prueba rutas protegidas segun el rol: con un cliente, usa `GET /api/boletas/mis-boletas`; con un administrador, usa `GET /api/usuarios` o `GET /api/reportes/resumen`.
7. Para comprobar la autorizacion, cierra la sesion de Swagger con **Authorize -> Logout** e intenta una ruta protegida. Sin token (o con rol insuficiente), el servidor debe rechazar la solicitud con `401` o `403`.

El token tiene vigencia configurada en el backend. Si expira, vuelve a iniciar sesion y autoriza el nuevo token en Swagger.

## Endpoints principales y acceso

| Metodo | Endpoint | Acceso |
|---|---|---|
| `POST` | `/api/auth/login` | Publico |
| `POST` | `/api/auth/register` | Publico; registra clientes |
| `GET` | `/api/auth/me` | Usuario autenticado |
| `GET` | `/api/productos`, `/api/productos/{id}` | Publico |
| `POST`, `PUT`, `DELETE` | `/api/productos` y `/api/productos/{id}` | Administrador |
| `GET`, `POST`, `PUT`, `PATCH`, `DELETE` | `/api/usuarios/**` | Administrador, excepto `PUT /api/usuarios/perfil` (usuario autenticado) |
| `POST` | `/api/boletas` | Usuario autenticado |
| `GET` | `/api/boletas/mis-boletas` | Usuario autenticado |
| `GET` | `/api/boletas`, `/api/boletas/usuario/{id}` | Administrador |
| `PATCH`, `DELETE` | `/api/boletas/{id}` y `/api/boletas/{id}/devolver` | Administrador |
| `GET` | `/api/reportes/resumen` | Administrador |

Los permisos se verifican en Spring Security en el backend. Ocultar controles en la interfaz no reemplaza esos permisos.

## Ejemplos de solicitudes

### Registrar un cliente

En `POST /api/auth/register`:

```json
{
  "nombre": "Cliente Prueba",
  "rut": "12.345.678-5",
  "email": "cliente.prueba@example.com",
  "direccion": "Av. Prueba 123",
  "region": "Region Metropolitana de Santiago",
  "provincia": "Santiago",
  "comuna": "Santiago",
  "password": "ClavePrueba123!"
}
```

El registro retorna un token, pero para usarlo en otras llamadas de Swagger aun debes pulsar **Authorize**.

### Crear un producto como administrador

En `POST /api/productos`, tras autorizar un usuario administrador:

```json
{
  "codigo": "GZ-PRUEBA-01",
  "titulo": "Juego de prueba",
  "categoria": "RPG y Mundo Abierto",
  "plataforma": "PC",
  "precio": 19990,
  "stock": 5,
  "imagen": "https://example.com/juego.jpg",
  "descripcion": "Producto temporal para probar el alta desde Swagger."
}
```

La API devuelve el identificador creado; usalo para probar `GET`, `PUT` o `DELETE /api/productos/{id}`. Eliminar o modificar registros afecta la base persistente.

### Crear una compra

En `POST /api/boletas`, autoriza un usuario y usa un `productoId` existente con stock disponible:

```json
{
  "items": [
    { "productoId": 1, "cantidad": 1 }
  ],
  "datosEntrega": {
    "direccion": "Av. Prueba 123",
    "region": "Region Metropolitana de Santiago",
    "provincia": "Santiago",
    "comuna": "Santiago",
    "email": "cliente.prueba@example.com",
    "rut": "12.345.678-5"
  }
}
```

La compra genera una boleta y descuenta stock. Puedes consultarla con `GET /api/boletas/mis-boletas` usando el mismo usuario.

## Pruebas automatizadas

Desde `backend`:

```powershell
mvn test
```

Desde `frontend`:

```powershell
npm install
npm test
npm run lint
npm run build
```

Karma ejecuta las pruebas del frontend en Chrome o Edge; si no encuentra navegador, define `CHROME_BIN` con la ruta al ejecutable antes de `npm test`.

## Diagnostico rapido

- **Swagger abre, pero la tienda queda conectando:** revisa `docker compose ps` y `docker compose logs --tail 100 backend frontend`. Comprueba `http://localhost:5173/api/productos`.
- **Backend no inicia:** valida que `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD` y `APP_JWT_SECRET` estan configuradas en `.env`; consulta `docker compose logs --tail 100 backend mysql`.
- **Puerto ocupado:** revisa que `3307`, `8080` y `5173` estan libres. Si cambias los puertos publicados en `compose.yaml`, actualiza tambien las URLs de esta gua.
- **Login no autorizado:** confirma el identificador, la contrasea y el rol de la cuenta. Para rutas administrativas se requiere el rol `ADMIN`.
- **Cambiaste credenciales de semilla y no puedes entrar:** reinicia backend con `docker compose up -d --force-recreate backend`. Las cuentas seed solo se crean si el correo aun no existe; cambiar la variable no cambia la contrasea de una cuenta existente.
- **Revisar logs:** `docker compose logs -f backend` muestra los logs en vivo; salir con `Ctrl+C` no detiene los contenedores.
