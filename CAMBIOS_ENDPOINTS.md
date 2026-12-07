# Cambios de endpoints y nuevas funciones

Documento de referencia de los cambios incorporados para los roles **CLIENTE** y **CAJA**, el perfil de **Responsable de Caja** y los turnos de caja.

---

## 1. Resumen

Se agregaron dos roles al sistema:

| Rol | Descripción |
|---|---|
| `CLIENTE` | Puede ver el menú, los platos y las mesas, crear su pedido y consultar únicamente sus propios pedidos. |
| `CAJA` | Funciona como un mozo con permisos adicionales: cobra, confirma pagos y administra el turno de caja. |

Además:

- El registro público ahora crea usuarios con rol `CLIENTE` por defecto. Los roles de personal (`WAITER`, `CAJA`, `CHEF`) los asigna un `ADMIN`.
- Se agregó la entidad **`ResponsableCaja`** con datos personales y de contacto, vinculada 1:1 con un `User`.
- Se agregó la entidad **`Caja`**, que representa un turno de caja con fecha de apertura, fecha de cierre y monto calculado.
- Solo puede existir **una caja abierta a la vez** en todo el sistema.
- Un cliente no puede ver pedidos, pagos ni datos de otros clientes.

---

## 2. Matriz de permisos

| Acción | CLIENTE | WAITER | CAJA | CHEF | ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|
| Ver menús, platos y categorías | ✅ | ✅ | ✅ | ✅ | ✅ |
| Ver mesas | ✅ | ✅ | ✅ | ✅ | ✅ |
| Crear pedido | ✅ | ✅ | ✅ | ❌ | ✅ |
| Agregar platos a un pedido | ✅ | ✅ | ✅ | ❌ | ✅ |
| Ver todos los pedidos | ❌ | ✅ | ✅ | ✅ | ✅ |
| Ver sus propios pedidos | ✅ | ✅ | ✅ | ❌ | ✅ |
| Ver un pedido por ID | Solo el suyo | ✅ | ✅ | ✅ | ✅ |
| Cambiar estado de pedido | ❌ | ✅ | ✅ | ✅ | ✅ |
| Crear/confirmar/anular pagos | ❌ | ✅ | ✅ | ❌ | ✅ |
| Ver pagos y recibos | ❌ | ✅ | ✅ | ❌ | ✅ |
| Abrir/cerrar caja | ❌ | ❌ | ✅ | ❌ | ✅ |
| Gestionar responsables de caja | ❌ | ❌ | Solo lectura | ❌ | ✅ |
| Gestionar usuarios y roles | ❌ | ❌ | ❌ | ❌ | ✅ |
| Gestionar menú, platos e ingredientes | ❌ | ❌ | ❌ | ✅ | ✅ |

> `ADMIN` conserva acceso total.

---

## 3. Nuevos endpoints

### 3.1. Caja

Base: `/caja`

| Método | Ruta | Rol permitido | Descripción |
|---|---|---|---|
| `POST` | `/caja/open` | `CAJA`, `ADMIN` | Abre un turno de caja para el usuario autenticado. No recibe body. |
| `PATCH` | `/caja/close` | `CAJA`, `ADMIN` | Cierra el turno abierto, calcula y guarda el monto. No recibe body. |
| `GET` | `/caja/current` | `CAJA`, `ADMIN` | Devuelve el turno abierto con el monto parcial. Si no hay turno, responde `204 No Content`. |
| `GET` | `/caja` | `CAJA`, `ADMIN` | Historial de turnos, del más reciente al más antiguo. |
| `GET` | `/caja/{id}` | `CAJA`, `ADMIN` | Detalle de un turno. |

**Respuesta de caja:**

```json
{
  "id": "3f4c1a2e-1111-4a2b-9c3d-123456789abc",
  "responsableId": "8a7b6c5d-2222-4e3f-8a1b-987654321def",
  "responsableName": "Sofia Ramirez",
  "responsableDocument": "30111222",
  "status": "ABIERTA",
  "openedAt": "2026-12-07T10:00:00Z",
  "closedAt": null,
  "monto": 15400.50,
  "createdAt": "2026-12-07T10:00:00Z"
}
```

- `status` es `ABIERTA` mientras `closedAt` sea `null`, y `CERRADA` después del cierre.
- En un turno abierto, `monto` es el acumulado parcial en tiempo real.
- En un turno cerrado, `monto` es el valor guardado al momento del cierre.
- `POST /caja/open` responde `409 Conflict` si ya hay una caja abierta o si el usuario no tiene un perfil de responsable activo.

**Regla de cálculo del monto:**

```
monto = suma de Payment.amount
        con paymentStatus = CONFIRMED
        y paymentDate entre openedAt y closedAt
```

Como solo se puede pagar un pedido en estado `SERVED`, el monto equivale a los pedidos servidos y pagados dentro del turno.

---

### 3.2. Responsables de caja

Base: `/responsables-caja`

| Método | Ruta | Rol permitido | Descripción |
|---|---|---|---|
| `POST` | `/responsables-caja` | `ADMIN` | Crea el perfil de responsable para un usuario existente. |
| `PUT` | `/responsables-caja/{id}` | `ADMIN` | Actualiza los datos del responsable. |
| `GET` | `/responsables-caja` | `CAJA`, `ADMIN` | Lista todos los responsables. |
| `GET` | `/responsables-caja/{id}` | `CAJA`, `ADMIN` | Detalle de un responsable. |
| `GET` | `/responsables-caja/me` | `CAJA`, `ADMIN` | Perfil del usuario autenticado. |

**Crear responsable:**

```json
{
  "userId": "8a7b6c5d-2222-4e3f-8a1b-987654321def",
  "documentType": "DNI",
  "documentNumber": "30111222",
  "phone": "+54 11 5555-1001",
  "address": "Av. Siempre Viva 742",
  "position": "Cajera",
  "emergencyContactName": "Marta Ramirez",
  "emergencyContactPhone": "+54 11 5555-2001"
}
```

`userId` es obligatorio. El resto de los campos es opcional.

**Actualizar responsable:** se envían solo los campos a modificar, incluido `active`:

```json
{
  "phone": "+54 11 5555-9999",
  "active": false
}
```

**Respuesta:**

```json
{
  "id": "8a7b6c5d-2222-4e3f-8a1b-987654321def",
  "userId": "0b1c2d3e-3333-4f4a-8b5c-abcdef123456",
  "firstName": "Sofia",
  "lastName": "Ramirez",
  "email": "sofia.ramirez@tetra.com",
  "documentType": "DNI",
  "documentNumber": "30111222",
  "phone": "+54 11 5555-1001",
  "address": "Av. Siempre Viva 742",
  "position": "Cajera",
  "emergencyContactName": "Marta Ramirez",
  "emergencyContactPhone": "+54 11 5555-2001",
  "active": true,
  "createdAt": "2026-12-07T09:30:00Z"
}
```

Un usuario `CAJA` necesita un perfil de responsable activo para poder abrir caja. Un `ADMIN` también puede abrir caja si tiene perfil.

---

### 3.3. Asignación de roles

| Método | Ruta | Rol permitido | Descripción |
|---|---|---|---|
| `PATCH` | `/users/{id}/role` | `ADMIN` | Cambia el rol de un usuario. |

**Body:**

```json
{
  "role": "CAJA"
}
```

Valores permitidos: `CLIENTE`, `CAJA`, `WAITER`, `ADMIN`, `CHEF`.

---

## 4. Endpoints modificados

### 4.1. Pedidos — `/orders`

| Método | Ruta | Antes | Ahora |
|---|---|---|---|
| `POST` | `/orders` | `WAITER`, `ADMIN` | `CLIENTE`, `CAJA`, `WAITER`, `ADMIN` |
| `POST` | `/orders/{orderId}/details` | `WAITER`, `ADMIN` | `CLIENTE`, `CAJA`, `WAITER`, `ADMIN` |
| `GET` | `/orders` | Cualquier autenticado | `CAJA`, `WAITER`, `CHEF`, `ADMIN` |
| `GET` | `/orders/my` | `WAITER`, `ADMIN` | `CLIENTE`, `CAJA`, `WAITER`, `ADMIN` |
| `GET` | `/orders/{id}` | Cualquier autenticado | `CLIENTE`, `CAJA`, `WAITER`, `CHEF`, `ADMIN` + validación de dueño |
| `GET` | `/orders/{orderId}/details` | Cualquier autenticado | `CLIENTE`, `CAJA`, `WAITER`, `CHEF`, `ADMIN` + validación de dueño |
| `PATCH` | `/orders/{id}/status` | `WAITER`, `CHEF`, `ADMIN` | `CAJA`, `WAITER`, `CHEF`, `ADMIN` |
| `GET` | `/orders/status-stream` | Cualquier autenticado | `CAJA`, `WAITER`, `CHEF`, `ADMIN` |
| `DELETE` | `/orders/{id}` | `ADMIN` | Sin cambios |

**Aislamiento del cliente:**

- `GET /orders/{id}` y `GET /orders/{orderId}/details` devuelven `403 Forbidden` si el pedido pertenece a otro cliente.
- `POST /orders/{orderId}/details` también valida que el pedido sea del cliente autenticado.
- El cliente no accede al listado global `GET /orders`; usa `GET /orders/my`.

Los endpoints de pedidos ahora reciben el usuario autenticado desde el JWT y aplican la validación de propiedad en el servicio, no solo en el controlador.

---

### 4.2. Pagos — `/payments`

| Método | Ruta | Antes | Ahora |
|---|---|---|---|
| `POST` | `/payments` | `WAITER`, `ADMIN` | `CAJA`, `WAITER`, `ADMIN` |
| `POST` | `/payments/split/{orderId}` | `WAITER`, `ADMIN` | `CAJA`, `WAITER`, `ADMIN` |
| `GET` | `/payments` | Cualquier autenticado | `CAJA`, `WAITER`, `ADMIN` |
| `GET` | `/payments/{id}` | Cualquier autenticado | `CAJA`, `WAITER`, `ADMIN` |
| `GET` | `/payments/order/{orderId}` | Cualquier autenticado | `CAJA`, `WAITER`, `ADMIN` |
| `PATCH` | `/payments/{id}/confirm` | `WAITER`, `ADMIN` | `CAJA`, `WAITER`, `ADMIN` |
| `PATCH` | `/payments/{id}/fail` | `WAITER`, `ADMIN` | `CAJA`, `WAITER`, `ADMIN` |
| `GET` | `/payments/{id}/receipt` | `WAITER`, `ADMIN` | `CAJA`, `WAITER`, `ADMIN` |
| `DELETE` | `/payments/{id}` | `ADMIN` | Sin cambios |

La confirmación manual de transferencias sigue reservada a `ADMIN`. `CAJA` y `WAITER` confirman efectivo y QR estático.

---

### 4.3. Detalles de pedido — `/order-details`

| Método | Ruta | Antes | Ahora |
|---|---|---|---|
| `PUT` | `/order-details/{id}` | `WAITER`, `ADMIN` | `CAJA`, `WAITER`, `ADMIN` |
| `DELETE` | `/order-details/{id}` | `WAITER`, `ADMIN` | `CAJA`, `WAITER`, `ADMIN` |
| `PATCH` | `/order-details/{id}/increase` | `WAITER`, `ADMIN` | `CAJA`, `WAITER`, `ADMIN` |
| `PATCH` | `/order-details/{id}/decrease` | `WAITER`, `ADMIN` | `CAJA`, `WAITER`, `ADMIN` |

---

### 4.4. Mesas — `/restaurantTable`

| Método | Ruta | Antes | Ahora |
|---|---|---|---|
| `PUT` | `/restaurantTable/{id}/status` | `ADMIN`, `WAITER` | `ADMIN`, `CAJA`, `WAITER` |
| `GET` | `/restaurantTable` | Cualquier autenticado | Sin cambios (el `CLIENTE` puede ver mesas) |
| `GET` | `/restaurantTable/{id}` | Cualquier autenticado | Sin cambios |
| `POST`, `PUT`, `DELETE` | `/restaurantTable` | `ADMIN` | Sin cambios |

---

### 4.5. Usuarios — `/users`

| Método | Ruta | Antes | Ahora |
|---|---|---|---|
| `GET` | `/users` | Cualquier autenticado | `ADMIN` |
| `GET` | `/users/{id}` | Cualquier autenticado | `ADMIN` |
| `DELETE` | `/users/{id}` | Cualquier autenticado | `ADMIN` |
| `GET` | `/users/me` | Cualquier autenticado | Sin cambios |
| `PUT` | `/users/me` | Cualquier autenticado | Sin cambios |
| `PATCH` | `/users/{id}/role` | No existía | `ADMIN` |

Se restringió el listado y la consulta de usuarios para que un `CLIENTE` no pueda enumerar cuentas del sistema.

---

### 4.6. Platos — `/dishes`

Los endpoints de lectura siguen disponibles para cualquier autenticado, pero la respuesta cambia según el rol:

- `CLIENTE`: ve nombre, descripción, categoría, precio de venta, disponibilidad e imagen. **No** ve costo de producción, precio sugerido ni estado de análisis.
- `CAJA`: misma respuesta que `WAITER`.
- `WAITER`: no ve categoría ni datos de costos.
- `CHEF`: ve categoría, no ve precio de venta.
- `ADMIN`: ve todos los datos, incluido costo de producción.

`GET /dishes?analysis=true` sigue siendo exclusivo de `ADMIN`.

---

## 5. Nuevas reglas de negocio

### Caja única

- Solo puede haber un turno de caja abierto en todo el sistema.
- Si se intenta abrir otro, la API responde `409 Conflict`.
- La restricción se refuerza a nivel de base con un marcador único que solo existe mientras el turno está abierto.

### Apertura de caja

- Requiere rol `CAJA` o `ADMIN`.
- El usuario autenticado debe tener un `ResponsableCaja` vinculado y con `active = true`.
- Si no tiene perfil, responde `409 Conflict` con el mensaje correspondiente.

### Cierre de caja

- Requiere rol `CAJA` o `ADMIN`.
- Cierra el turno abierto actual.
- Guarda como snapshot el monto calculado y la fecha de cierre.
- Cualquier usuario `CAJA` o `ADMIN` puede cerrar el turno abierto, no necesariamente quien lo abrió.

### Registro de clientes

- `POST /auth/register` crea usuarios con rol `CLIENTE`.
- Para crear un mozo, cajero o cocinero, un `ADMIN` debe cambiar el rol después del registro mediante `PATCH /users/{id}/role`.

### Aislamiento de datos del cliente

- Un `CLIENTE` solo puede consultar y modificar sus propios pedidos.
- No puede acceder a pagos, caja, responsables, listado de usuarios, ingredientes, unidades de medida ni alertas de stock.
- El intento de acceder a un pedido ajeno devuelve `403 Forbidden`.

---

## 6. Flujo de uso típico

### Cliente

1. `POST /auth/register` y `POST /auth/verify-otp`.
2. `POST /auth/login`.
3. `GET /menus` y `GET /dishes` para ver la oferta.
4. `GET /restaurantTable` para elegir mesa.
5. `POST /orders` con la mesa y los platos.
6. `GET /orders/my` o `GET /orders/{id}` para ver el estado.
7. `POST /orders/{id}/details` si necesita agregar platos.

### Personal de salón y caja

1. El `ADMIN` registra o promueve al usuario con `PATCH /users/{id}/role`.
2. El `ADMIN` crea el perfil de caja con `POST /responsables-caja` si el rol es `CAJA`.
3. El usuario `CAJA` inicia sesión y abre turno con `POST /caja/open`.
4. `WAITER` o `CAJA` crean y confirman pagos con `/payments`.
5. El `CAJA` consulta el acumulado con `GET /caja/current`.
6. El `CAJA` cierra el turno con `PATCH /caja/close`.
7. El monto queda guardado en `GET /caja` y `GET /caja/{id}`.

---

## 7. Códigos de error relevantes

| Código | Situación |
|---|---|
| `400 Bad Request` | Body inválido, campo obligatorio faltante o rol inexistente. |
| `401 Unauthorized` | Falta el token JWT o es inválido. |
| `403 Forbidden` | El rol no tiene permiso o el cliente intenta acceder a un pedido ajeno. |
| `404 Not Found` | No existe el pedido, pago, caja, responsable o usuario solicitado. |
| `409 Conflict` | Ya hay una caja abierta, no hay caja abierta para cerrar, el usuario no tiene perfil de responsable o el responsable está inactivo. |
| `204 No Content` | `GET /caja/current` sin turno abierto. |

---

## 8. Notas

- Los endpoints mantienen la convención existente sin prefijo `/api` (`/orders`, `/payments`, `/caja`, etc.).
- Los DTOs de respuesta no exponen entidades JPA ni hashes de contraseña.
- Los usuarios de prueba creados para desarrollo están documentados en `credenciales.txt`, archivo local ignorado por git.
