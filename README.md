# Backend GamerZone: microservicios

La arquitectura está compuesta por `api-gateway`, `ms-usuarios`, `ms-catalogo`, `ms-ventas` y `ms-resenas`. El archivo `compose.yaml` levanta estos servicios, MySQL y la tienda del directorio `../GamerZoneFrontend`.

Copia `.env.example` a `.env`, configura sus valores y ejecuta desde esta carpeta:

```powershell
docker compose up --build -d
docker compose ps
```

La tienda se publica en `http://localhost:5174`, el API Gateway en `http://localhost:8085`, Eureka en `http://localhost:8761` y MySQL en el puerto `3308`. Los microservicios se registran en Eureka; el gateway y las llamadas entre servicios resuelven sus destinos mediante descubrimiento. El backend monolítico anterior se conserva en `monolith` y usa su propio `compose.yaml`.
