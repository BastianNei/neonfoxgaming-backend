# Backend Neon Fox Gaming

API REST para la plataforma de comercio electronico **Neon Fox Gaming**, construida con **Spring Boot 4** y **Java 21**. Gestiona el catálogo de productos, categorías, cuentas de usuario, autenticación y el flujo de procesamiento de pedidos con persistencia en PostgreSQL.

## Requisitos previos

* **Java 21** (configurado en la variable de entorno `JAVA_HOME`).
* **PostgreSQL** (en local o instancia remota).
* No requiere tener Maven instalado previamente, ya que el proyecto incluye **Maven Wrapper** (`mvnw` / `mvnw.cmd`).

## Ejecución en local

Clonar el repositorio y levantar el servidor utilizando el wrapper incluido:

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

Por defecto, la aplicación queda disponible en `http://localhost:8080`.

### Documentación de la API

Al iniciar el servidor en entorno local, se habilita la especificación OpenAPI generada automáticamente con Springdoc:

* **Swagger UI:** `http://localhost:8080/swagger-ui.html`
* **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

## Arquitectura y versiones de la API

El backend sigue una arquitectura en capas (Controladores, Servicios, Repositorios y Seguridad) y expone dos versiones de sus recursos (`productos`, `categorias`, `usuarios`, `pedidos` y `auth`):

* **Versión 1 (`/api/v1/...`):** Retorna objetos JSON planos mediante DTOs directos.
* **Versión 2 (`/api/v2/...`):** Retorna representaciones bajo el estándar HAL / HATEOAS (`application/hal+json`), incluyendo enlaces navegables (`_links`) mediante `EntityModel` y `CollectionModel`.

## Configuración y variables de entorno

La configuración base se encuentra en `src/main/resources/application.properties`. Las propiedades se leen desde variables de entorno del sistema o desde un archivo `.env` opcional en la raíz del proyecto:

| Variable | Descripción | Valor por defecto |
| :--- | :--- | :--- |
| `DB_URL` | URL JDBC de conexión a PostgreSQL | Requerida |
| `DB_USERNAME` | Usuario de la base de datos | Requerida |
| `DB_PASSWORD` | Contraseña de la base de datos | Requerida |
| `PORT` | Puerto HTTP en el que escucha el servidor | `8080` |
| `CORS_ORIGINS` | Orígenes permitidos por CORS separados por coma | `http://localhost:5173,http://localhost:3000,http://localhost:4200` |

El esquema de tablas se actualiza automáticamente a partir de las entidades JPA mediante `spring.jpa.hibernate.ddl-auto=update`.

## Seguridad y lógica de negocio

* **Autenticación y autorización:** Implementada en `SecurityConfig` con Spring Security de forma *stateless* mediante HTTP Basic, protección CSRF deshabilitada y contraseñas encriptadas con BCrypt.
* **Rutas públicas:** Estado del servicio (`/api/health`), documentación Swagger/OpenAPI, endpoints de registro e inicio de sesión (`/api/v*/auth/**`), consultas de lectura (`GET`) de productos y categorías, creación de pedidos y consulta de orden por código.
* **Rutas protegidas:** El resto de operaciones administrativas (`POST`, `PUT`, `PATCH`, `DELETE` y listados internos) bajo `/api/v1/**` y `/api/v2/**` requieren rol `ADMIN`.
* **Carga inicial (Seed):** Al arrancar, `StartupDataInitializer` verifica si la tabla de productos está vacía para poblar el catálogo inicial desde `seed/products.json` y registrar las cuentas base del sistema.
* **Procesamiento de pedidos:** El frontend simula la pasarela de pago; al recibir la solicitud, el servicio de pedidos revalida precios y disponibilidad de stock directamente contra la base de datos antes de confirmar la orden y descontar inventario.

## Despliegue con Docker

El repositorio cuenta con un `Dockerfile` multi-etapa optimizado para contenedores:

1. **Etapa de compilación (`maven:3.9-eclipse-temurin-21`):** Empaqueta la aplicación ejecutando `mvn clean package -DskipTests`.
2. **Etapa de ejecución (`eclipse-temurin:21-jre`):** Ejecuta el archivo `.jar` resultante ajustando el uso de memoria con `-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0`.

```bash
docker build -t neonfoxgaming-backend .
docker run -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://host:5432/neonfox \
  -e DB_USERNAME=usuario \
  -e DB_PASSWORD=secreto \
  neonfoxgaming-backend
```

## Pruebas

Las pruebas de integración se ejecutan contra una base de datos **H2** embebida en memoria (sin requerir conexión a PostgreSQL):

```bash
./mvnw test
```
