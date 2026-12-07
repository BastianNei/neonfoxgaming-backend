# Backend Neon Fox Gaming

API REST para **Neon Fox Gaming**, desarrollada con **Spring Boot 4.1.2** y **Java 21**. Maneja productos, categorías, usuarios, autenticación, pedidos y subida de imágenes `.webp` a **ImgBB**, con persistencia en PostgreSQL (como Neon) y serialización JSON configurada con Jackson 3 (`tools.jackson`).

## Requisitos previos

- **Java 21** (`JAVA_HOME` apuntando al JDK 21).
- **PostgreSQL** en local o instancia remota (por ejemplo, Neon).
- No hace falta tener Maven instalado aparte; incluye **Maven Wrapper** (`mvnw` / `mvnw.cmd`).

## Ejecución en local

Levantar el servidor desde la raíz del proyecto:

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

Por defecto corre en `http://localhost:8080`.

### Documentación de la API

Con el servidor encendido en local:

- **Swagger UI:** `http://localhost:8080/swagger-ui/index.html` (o `http://localhost:8080/swagger-ui.html`)
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

## Arquitectura y versiones de la API

El proyecto está organizado por capas (Controladores, Servicios, Repositorios y Seguridad) y expone los recursos (`productos`, `categorias`, `usuarios`, `pedidos` y `auth`) en dos versiones:

- **v1 (`/api/v1/...`):** Devuelve DTOs en JSON plano.
- **v2 (`/api/v2/...`):** Devuelve respuestas HAL / HATEOAS (`application/hal+json`) con enlaces (`_links`) usando `EntityModel` y `CollectionModel`, además del endpoint de subida de imágenes `/api/v2/productos/upload-imagen`.

## Configuración y variables de entorno

La base de configuración está en `src/main/resources/application.properties` y toma valores desde variables de entorno o un `.env` local en la raíz (sin subir secretos al repo):

| Variable | Descripción | Valor por defecto |
| :--- | :--- | :--- |
| `DB_URL` | JDBC URL de PostgreSQL (debe iniciar con `jdbc:postgresql://`) | Requerida |
| `DB_USERNAME` | Usuario de la base de datos | Requerida |
| `DB_PASSWORD` | Contraseña de la base de datos | Requerida |
| `IMGBB_API_KEY` | API key de ImgBB para subir imágenes `.webp` | Requerida para subida de imágenes |
| `PORT` | Puerto HTTP de la aplicación | `8080` |
| `CORS_ORIGINS` | Orígenes permitidos para CORS separados por coma | `http://localhost:5173,http://localhost:3000,http://localhost:4200` |

El esquema se actualiza automáticamente con `spring.jpa.hibernate.ddl-auto=update`.

## Seguridad y lógica de negocio

- **Autenticación y autorización:** Configurada en `SecurityConfig` con Spring Security *stateless* (HTTP Basic), CSRF deshabilitado y contraseñas cifradas con BCrypt.
- **Rutas públicas:** Estado del servicio (`/api/health`), Swagger/OpenAPI, autenticación (`/api/v*/auth/**`), lecturas (`GET`) de productos y categorías, creación de pedidos y consulta de pedido por código.
- **Rutas protegidas:** Operaciones de escritura y administración (`POST`, `PUT`, `PATCH`, `DELETE` y listados internos) en `/api/v1/**` y `/api/v2/**` piden rol `ADMIN`.
- **Subida de imágenes:** Recibe archivos `.webp` y los envía a ImgBB para guardar la URL resultante en el catálogo.
- **Carga inicial (Seed):** Si la tabla de productos está vacía al iniciar, `StartupDataInitializer` carga datos base desde `seed/products.json` y crea las cuentas iniciales.
- **Pedidos:** Al confirmar una compra, el backend vuelve a validar precios y stock contra la base de datos antes de registrar el pedido y descontar unidades.

## Despliegue con Docker

`Dockerfile` multi-etapa:

1. **Build (`maven:3.9-eclipse-temurin-21`):** Genera el artefacto con `mvn clean package -DskipTests`.
2. **Runtime (`eclipse-temurin:21-jre`):** Ejecuta el `.jar` con `-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0`.

```bash
docker build -t neonfoxgaming-backend .
docker run -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://host:5432/neonfox?sslmode=require \
  -e DB_USERNAME=usuario \
  -e DB_PASSWORD=secreto \
  -e IMGBB_API_KEY=tu_api_key \
  neonfoxgaming-backend
```

## Pruebas

Las pruebas corren con **H2** en memoria sin necesitar PostgreSQL levantado:

```bash
./mvnw test
```
