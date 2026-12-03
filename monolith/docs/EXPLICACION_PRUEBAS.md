# Pruebas de GamerZone: código y explicación

Este documento recorre las pruebas que existen en `frontend/src/test` y `backend/src/test`. En cada caso se muestra el fragmento que expresa la verificación principal y qué comportamiento protege.

## Cómo leer una prueba

La mayoría de las pruebas siguen el patrón **preparar, ejecutar y comprobar**:

1. Preparar datos y dependencias.
2. Ejecutar la función o interacción bajo prueba.
3. Comprobar el resultado esperado.

En el backend, **Mockito** reemplaza los repositorios para probar servicios sin conectarse a MySQL. En el frontend, **Jasmine** crea espías y **Testing Library** renderiza componentes para interactuar con ellos. Así cada prueba puede controlar su escenario sin depender del sistema completo.

## Frontend

Las pruebas del frontend verifican utilidades, comportamiento de componentes y el cliente HTTP. Aunque el proyecto las agrupa bajo “Pruebas Unitarias”, las de `Header`, `Footer`, `Carrito` y `Productos` son más precisamente **pruebas de componentes**.

### `api.spec.js` — cliente Axios, sesión y errores

#### Guarda, lee y elimina el token de sesión

```js
guardarToken('jwt-test-123');
expect(obtenerToken()).toBe('jwt-test-123');
limpiarToken();
expect(obtenerToken()).toBe('');
```

Comprueba que la sesión se maneja mediante `sessionStorage` y que cerrar sesión elimina el token.

#### Envía el JWT en una petición

```js
guardarToken('jwt-abc');
const opciones = requestSpy.calls.mostRecent().args[0];
expect(opciones.headers.Authorization).toBe('Bearer jwt-abc');
```

El espía sustituye la petición real y permite comprobar que el cliente prepara el encabezado Bearer y los filtros de catálogo correctamente.

#### Limpia un token cuando el backend responde 401

```js
guardarToken('jwt-vencido');
await apiAuth.login('usuario', 'clave');
expect(errorCapturado.status).toBe(401);
expect(obtenerToken()).toBe('');
```

Simula una respuesta HTTP 401 y verifica tanto el error propagado como el descarte del token vencido.

#### Traduce un fallo de red a un mensaje claro

```js
spyOn(apiClient, 'request').and.returnValue(Promise.reject(new Error('Network Error')));
await apiProductos.listar();
expect(errorCapturado.esErrorRed).toBeTrue();
```

Simula que no hay respuesta HTTP y comprueba que el servicio marca el error como problema de red.

### `Carrito.spec.js` — componente del carrito

#### Muestra el estado vacío

```js
render(<Carrito carrito={[]} cerrarCarrito={mockCerrarCarrito} />);
expect(screen.getByText('Tu carrito está vacío por ahora.')).toBeTruthy();
```

Verifica la interfaz cuando no hay artículos.

#### Renderiza productos, calcula el total y permite eliminar

```js
expect(screen.getByText('$144.990')).toBeTruthy();
fireEvent.click(botonesEliminar[0]);
expect(mockEliminarDelCarrito).toHaveBeenCalledWith(1);
```

Comprueba que los productos y su precio total se presentan correctamente y que el botón pide eliminar el artículo correcto.

#### Cierra el modal desde el botón y el fondo

```js
fireEvent.click(botonCerrar);
fireEvent.click(overlay);
expect(mockCerrarCarrito).toHaveBeenCalledTimes(2);
```

Comprueba las dos acciones que deben cerrar el modal.

#### No cierra el modal al hacer clic dentro

```js
fireEvent.click(contenedorModal);
expect(mockCerrarCarrito).not.toHaveBeenCalled();
```

Verifica que el clic interno no se propaga al fondo que cierra el modal.

#### Tolera precios vacíos o inusuales

```js
const productos = [{ id: 10, precio: 'Gratis', cantidad: 1 }];
render(<Carrito carrito={productos} />);
expect(screen.getByText('$0')).toBeTruthy();
```

Comprueba que un precio no numérico no rompe el cálculo del total.

### `Footer.spec.js` — enlaces y pie de página

#### Renderiza marca, enlaces y año

```js
render(<Footer navegarA={mockNavegarA} />);
expect(screen.getByText('GamerZone')).toBeTruthy();
expect(screen.getByText(new RegExp(new Date().getFullYear()))).toBeTruthy();
```

Verifica contenido de marca y que el copyright use el año actual.

#### Navega desde cada enlace rápido

```js
fireEvent.click(screen.getByText('Productos'));
expect(mockNavegarA).toHaveBeenCalledWith('productos');
```

El espía comprueba que cada enlace envía la vista esperada: inicio, productos, nosotros, contacto y equipo.

#### Renderiza enlaces sociales seguros

```js
const facebook = screen.getByRole('link', { name: /facebook/i });
expect(facebook.getAttribute('href')).toBe('https://facebook.com');
expect(facebook.getAttribute('target')).toBe('_blank');
```

Comprueba el destino y que los enlaces sociales se abran en otra pestaña.

#### Funciona sin recibir una función de navegación

```js
render(<Footer />);
expect(() => fireEvent.click(screen.getByText('Home'))).not.toThrow();
```

Verifica que el componente no falle si se usa sin la propiedad opcional `navegarA`.

### `Header.spec.js` — navegación, carrito y usuario

#### Muestra el contador y abre el carrito

```js
const boton = screen.getByRole('button', { name: /Cart \( 3 \)/i });
fireEvent.click(boton);
expect(mockAbrirCarrito).toHaveBeenCalled();
```

Comprueba la cantidad mostrada y que el botón invoque la acción de abrir.

#### Ejecuta las rutas de navegación y el logo

```js
fireEvent.click(screen.getByText('Productos'));
expect(mockNavegarA).toHaveBeenCalledWith('productos');
```

Comprueba las acciones de inicio, productos, categorías, nosotros, contacto y logo.

#### Abre y usa el submenú de “Nosotros”

```js
fireEvent.mouseEnter(contenedorNosotros);
fireEvent.click(screen.getByText('Equipo GZ'));
expect(mockNavegarA).toHaveBeenCalledWith('nosotros', 'equipo-gz');
```

Verifica la apertura por interacción y que los enlaces secundarios naveguen al destino correcto.

#### Saluda al usuario autenticado y cierra sesión

```js
fireEvent.click(screen.getByRole('button', { name: /Hola, GamerRoot/i }));
fireEvent.click(screen.getByRole('button', { name: /Salir/i }));
expect(mockCerrarSesion).toHaveBeenCalled();
```

Comprueba el menú de usuario y que “Salir” invoque el cierre de sesión.

#### Ofrece login y registro cuando no hay usuario

```js
fireEvent.click(screen.getByText('Iniciar sesión'));
expect(mockNavegarA).toHaveBeenCalledWith('login');
```

Comprueba las acciones de inicio de sesión y registro para visitantes.

#### Funciona sin la propiedad de navegación

```js
render(<Header />);
expect(() => fireEvent.click(screen.getByText('Home'))).not.toThrow();
```

Verifica que la propiedad `navegarA` sea opcional sin provocar un error.

#### Destaca la sección activa

```js
render(<Header seccionActiva="home" />);
expect(screen.getByText('Home').style.color).toBe('rgb(56, 189, 248)');
```

Comprueba que la vista actual se refleje visualmente en el encabezado.

### `Productos.spec.js` — búsqueda y catálogo

#### Muestra, filtra y agrega un producto

```js
fireEvent.change(inputBuscar, { target: { value: 'Elden' } });
expect(screen.queryByText('Tekken 7')).toBeNull();
fireEvent.click(screen.getByText('Añadir al carrito'));
expect(mockAgregar).toHaveBeenCalledWith(catalogoMock[0]);
```

Usa un catálogo de prueba controlado: busca por nombre, comprueba que el otro producto desaparezca y valida que se agregue el juego esperado.

#### Muestra vacío y permite limpiar filtros

```js
fireEvent.change(inputBuscar, { target: { value: 'JuegoInexistenteXYZ' } });
expect(screen.getByText('No encontramos juegos con esos filtros')).toBeTruthy();
fireEvent.click(screen.getByText('Ver todos los juegos'));
```

Comprueba el mensaje sin coincidencias y que la acción de limpiar restablezca el catálogo.

### `validaRut.spec.js` — utilidad de R.U.T.

#### Acepta R.U.T. válidos

```js
expect(validarRut('18.765.432-7')).toBeTrue();
expect(validarRut('11.111.111-1')).toBeTrue();
```

Verifica varios R.U.T. válidos, con formatos distintos.

#### Rechaza entradas inválidas o incompletas

```js
expect(validarRut(null)).toBeFalse();
expect(validarRut('18.765.432-9')).toBeFalse();
```

Comprueba valores ausentes, incompletos y dígitos verificadores incorrectos.

#### Da formato a la entrada

```js
expect(formatearRut('187654321')).toBe('18.765.432-1');
expect(formatearRut('12345678k')).toBe('12.345.678-K');
```

Comprueba separadores y normalización del dígito verificador “K”.

## Backend

Las pruebas unitarias del backend son JUnit 5. Mockito simula los repositorios; por eso prueban reglas de servicio sin iniciar Spring ni abrir una conexión a MySQL.

### `ProductoServiceTest.java` — reglas de productos

#### Filtra por categoría y texto

```java
when(productoRepository.findAll()).thenReturn(List.of(eldenRing, tekken));
List<ProductoDTO> resultado = productoService.listar("RPG y Mundo Abierto", "elden");
assertEquals(1, resultado.size());
```

El repositorio simulado entrega dos productos y se verifica que la combinación de filtros conserve solo el que coincide.

#### Rechaza un código duplicado

```java
when(productoRepository.existsByCodigoIgnoreCase("GZ-0001")).thenReturn(true);
assertThrows(BusinessException.class, () -> productoService.crear(request));
verify(productoRepository, never()).save(any());
```

Comprueba que el servicio falla ante un código ya usado y no persiste el nuevo producto.

#### Actualiza un producto existente

```java
when(productoRepository.findById(1L)).thenReturn(Optional.of(existente));
ProductoDTO actualizado = productoService.actualizar(1L, request);
assertEquals("Elden Ring Shadow", actualizado.titulo());
```

El repositorio devuelve un producto preparado y se verifican los cambios en el DTO resultante.

### `BoletaServiceTest.java` — compra, stock y devoluciones

#### Crea una boleta y calcula montos

```java
BoletaDTO dto = boletaService.crearBoleta(email, request);
assertEquals(8, producto.getStock());
assertEquals(80000, dto.total());
assertEquals(dto.total(), dto.montoNeto() + dto.montoIva());
```

Con un producto de precio 40.000 y cantidad 2, comprueba descuento de stock, total y suma de neto más IVA.

#### Rechaza una compra sin stock suficiente

```java
assertThrows(BusinessException.class, () -> boletaService.crearBoleta(email, request));
assertEquals(1, producto.getStock());
verify(boletaRepository, never()).save(any(Boleta.class));
```

Comprueba que una compra rechazada no altere el stock ni cree una boleta.

#### Devuelve una compra una sola vez

```java
BoletaDTO devuelta = boletaService.devolverBoleta(100L);
assertEquals(10, producto.getStock());
assertThrows(BusinessException.class, () -> boletaService.devolverBoleta(100L));
assertEquals(10, producto.getStock());
```

Comprueba que la primera devolución restituye unidades y que repetirla falla sin volver a modificar el inventario.

### `RutValidatorTest.java` — utilidad de validación del backend

#### Acepta R.U.T. válidos

```java
assertTrue(RutValidator.esValido("18.765.432-7"));
assertTrue(RutValidator.esValido("12345678-5"));
```

Comprueba que la validación del backend acepta ejemplos conocidos como válidos.

#### Rechaza R.U.T. inválidos

```java
assertFalse(RutValidator.esValido(null));
assertFalse(RutValidator.esValido("18.765.432-9"));
```

Comprueba entradas ausentes, incompletas e inválidas.

#### Normaliza y formatea

```java
assertEquals("18.765.432-1", RutValidator.formatear("187654321"));
assertEquals("187654321", RutValidator.normalizar("18.765.432-1"));
```

Comprueba que el backend pueda presentar el R.U.T. con formato y quitar separadores al normalizarlo.

## Prueba de integración del backend

`GamerZoneApiIntegrationTest.java` **no es una prueba unitaria**. Usa `@SpringBootTest`, `MockMvc` y una base H2 para recorrer varias capas juntas.

#### `flujoCompletoTiendaYAdmin`

El único método de esta clase verifica el siguiente flujo:

1. Consulta el catálogo sin autenticación y espera 15 productos.
2. Intenta consultar usuarios sin token y espera `403 Forbidden`.
3. Inicia sesión como cliente y recibe un JWT.
4. Compra dos unidades, recibe una boleta `Emitida` y descuenta stock.
5. Inicia sesión como administrador y devuelve la boleta.
6. Consulta el resumen administrativo con el token de administrador.

Ejemplo del patrón usado en la petición:

```java
mockMvc.perform(get("/api/productos"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(15));
```

Aquí no se simula el repositorio: Spring y H2 atienden las peticiones de prueba, por eso sirve para comprobar que controller, servicios, seguridad y persistencia se integran.

## Ejecutar las pruebas

Desde la carpeta `backend`:

```powershell
mvn test
```

Desde `frontend`:

```powershell
npm test
```

Karma ejecuta las pruebas del navegador en Chrome o Edge. El frontend prueba el componente o servicio aislado; no levanta el backend real.

## Estado y alcance

En la última ejecución de este conjunto se reportaron **25 pruebas de frontend** y **10 de backend**: nueve unitarias y una de integración. Las pruebas protegen reglas y flujos concretos, pero no demuestran que cada pantalla, endpoint o combinación de datos esté cubierta. La cobertura informada por Karma fue cercana al 40% de sentencias; faltan, por ejemplo, pruebas de inicialización de `App`, login/registro de punta a punta desde el navegador y varios casos de error administrativo.
