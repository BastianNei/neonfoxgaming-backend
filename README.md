# Backend Neon Fox Gaming

API REST para la tienda **Neon Fox Gaming**: gestión de catálogo de productos, categorías, usuarios y pedidos. Construida con **Spring Boot 4** sobre **Java 21**, con persistencia en **PostgreSQL** (H2 en tests) y documentación automática con **Springdoc OpenAPI**.

## Entornos y Documentación

* **API en Producción (Render):** `https://neonfoxgaming-backend.onrender.com`
* **Health Check:** `https://neonfoxgaming-backend.onrender.com/api/health`
* **Swagger UI (Producción):** `https://neonfoxgaming-backend.onrender.com/swagger-ui/index.html`
* **Swagger UI (Local):** `http://localhost:8080/swagger-ui.html`
* **OpenAPI JSON (Local):** `http://localhost:8080/v3/api-docs`

## Ejecución Local

**Requisito:** **Java 21** (`JAVA_HOME` configurado).

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

## Arquitectura

* **Controladores v1 (`/api/v1/...`):** Devuelven JSON plano (DTOs directos).
* **Controladores v2 (`/api/v2/...`):** Devuelven representaciones HAL / HATEOAS (`application/hal+json`) usando `EntityModel`, `CollectionModel` y *model assemblers* de Spring HATEOAS.
* **Servicios:** Lógica de negocio (validación de stock, precios y reglas de pedidos).
* **Repositorios:** Spring Data JPA sobre PostgreSQL.
* **Seguridad:** Spring Security con HTTP Basic, sesiones `STATELESS` y contraseñas hasheadas con BCrypt.

**Recursos expuestos:** `productos`, `categorias`, `usuarios`, `pedidos`, `auth` y `health`.

## Endpoints

### v1 — JSON plano (`/api/v1`)

| Recurso | Endpoints |
| :--- | :--- |
| **auth** | `POST /api/v1/auth/login`, `POST /api/v1/auth/registro` |
| **productos** | `GET /`, `GET /{id}`, `GET /stock-critico?umbral=`, `POST /`, `PUT /{id}`, `DELETE /{id}` |
| **categorias** | `GET /`, `GET /{id}`, `POST /`, `PUT /{id}`, `DELETE /{id}` |
| **usuarios** | `GET /`, `GET /{id}`, `GET /email/{email}`, `POST /`, `PUT /{id}`, `DELETE /{id}` |
| **pedidos** | `GET /` (filtro `?correo=`), `GET /{codigo}`, `POST /`, `PATCH /{codigo}/estado` |
| **salud** | `GET /api/health` (monitoreo de disponibilidad) |

### v2 — HAL / HATEOAS (`/api/v2`)

Mismas rutas que `v1` bajo el prefijo `/api/v2`, pero las respuestas se envuelven en `EntityModel` / `CollectionModel` con enlaces `_links` generados con `WebMvcLinkBuilder`. Las creaciones responden `201 Created` con la cabecera `Location` apuntando al recurso creado.

## Seguridad

* Autenticación **HTTP Basic**; sesiones `STATELESS`; CSRF deshabilitado.
* **Acceso público:** `OPTIONS /**`, `/api/health`, Swagger/OpenAPI, `/api/v*/auth/**`, `GET` de productos y categorías, `POST` y `GET /{codigo}` de pedidos.
* Todo lo demás bajo `/api/v1/**` y `/api/v2/**` requiere rol **`ADMIN`**.
* Los usuarios se cargan desde la base de datos por email; cuentas con estado `"Inactivo"` quedan deshabilitadas.

### Credenciales de demostración (sembradas al arrancar)

| Rol | Email | Contraseña |
| :--- | :--- | :--- |
| **Administrador** | `admin@neonfox.com` | `admin123` |
| **Cliente** | `cliente@neonfox.com` | `cliente123` |

> **Nota sobre pagos:** El pago del frontend es una simulación; el endpoint de pedidos registra una compra confirmada y re-valida stock y precios en la base de datos antes de descontar inventario.

## Variables de Entorno

Definidas en `application.properties`; también se puede usar un archivo `.env` local (`spring.config.import=optional:file:.env[.properties]`).

| Variable | Descripción | Valor por defecto |
| :--- | :--- | :--- |
| `DB_URL` | URL JDBC de PostgreSQL | — *(requerida)* |
| `DB_USERNAME` | Usuario de la base de datos | — *(requerida)* |
| `DB_PASSWORD` | Contraseña de la base de datos | — *(requerida)* |
| `PORT` | Puerto HTTP del servidor | `8080` |
| `CORS_ORIGINS` | Orígenes permitidos por CORS | `http://localhost:5173,http://localhost:3000,http://localhost:4200` |

*Otras propiedades relevantes:* `spring.jpa.hibernate.ddl-auto=update`, `spring.jpa.open-in-view=false`, pool Hikari máximo de 5 conexiones.

## Despliegue con Docker

El `Dockerfile` utiliza una construcción multi-etapa:
1. **Build:** `maven:3.9-eclipse-temurin-21` ejecuta `mvn clean package -DskipTests`.
2. **Runtime:** `eclipse-temurin:21-jre` copia el `.jar`, expone el puerto `8080` y arranca con `java -jar app.jar`.
3. **JVM:** Configurada con `JAVA_TOOL_OPTIONS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"` para entornos contenedorizados.

```bash
docker build -t neonfoxgaming-backend .
docker run -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://host:5432/neonfox \
  -e DB_USERNAME=usuario \
  -e DB_PASSWORD=secreto \
  neonfoxgaming-backend
```

## Testing

* `spring-boot-starter-test` + base de datos **H2** embebida (perfil `test`).
* Tests de integración con `TestRestTemplate` que verifican: catálogo sembrado (12 productos), respuestas HAL en `v2`, Swagger, rechazo `401` sin credenciales, escrituras con `ADMIN`, y flujo completo de registro $\rightarrow$ login $\rightarrow$ pedido con descuento de stock.

```bash
./mvnw test
```