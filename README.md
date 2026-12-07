# Sistema de Biblioteca

Aplicación web y API REST para la gestión de una biblioteca: catálogo de libros y categorías, usuarios y préstamos. Construida con Spring Boot, Thymeleaf + Bootstrap 5 y PostgreSQL.

**Versión actual:** `v0.5.0` — ver [CHANGELOG](CHANGELOG.md) · **Guía del equipo:** [CONTRIBUTING](CONTRIBUTING.md) · **Documentos de la entrega final:** [docs/](docs/README.md)

## Stack tecnológico

- **Java 21**
- **Spring Boot 4.1.1**
- **Spring Web MVC** para la capa web
- **Spring Data JPA / Hibernate** para persistencia
- **Spring Security** (BCrypt para contraseñas)
- **Bean Validation** para validar datos de entrada
- **PostgreSQL 16** como base de datos relacional
- **H2** para las pruebas automatizadas
- **Thymeleaf + Bootstrap 5** para las vistas web (layout con fragmentos reutilizables)
- **springdoc-openapi** para la documentación OpenAPI 3 / Swagger UI
- **Maven Wrapper** para compilar y ejecutar sin instalar Maven

## Avance del proyecto

| Módulo                 | Estado        | Endpoints base      |
|------------------------|---------------|---------------------|
| Libros                 | Completado    | `/api/libros`       |
| Usuarios               | Completado    | `/api/usuarios`     |
| Categorías             | Completado    | `/api/categorias`   |
| Préstamos y devoluciones | Completado    | `/api/prestamos`  |
| Base de datos (scripts)| Completado    | `database/`         |
| Autenticación / login por roles | Pendiente | — |
| Reservas               | Pendiente     | —                   |
| Multas por retraso     | Pendiente     | —                   |
| Vistas web (Thymeleaf + Bootstrap) | Completado    | `/`, `/libros`, `/categorias`, `/usuarios`, `/prestamos` |
| Reportes               | Completado    | `/api/reportes/resumen` |
| Documentación OpenAPI / Swagger | Completado | `/swagger-ui.html`, `/v3/api-docs` |


## Estructura del proyecto

```text
SistemaDeBiblioteca/
├── database/
│   ├── 01_schema.sql                 # Tablas, relaciones, restricciones e índices
│   └── 02_data.sql                   # Datos de prueba
├── docker-compose.yml                # PostgreSQL 16 listo para usar (opcional)
├── src/
│   ├── main/
│   │   ├── java/com/sistemadebiblioteca/
│   │   │   ├── SistemaDeBibliotecaApplication.java
│   │   │   ├── config/               # CORS y seguridad
│   │   │   ├── controller/           # Controladores REST (/api/**)
│   │   │   │   └── web/              # Controladores de las vistas Thymeleaf
│   │   │   ├── dto/                  # Objetos de transferencia de datos
│   │   │   ├── exception/            # Excepciones y manejo global de errores
│   │   │   ├── model/                # Entidades JPA
│   │   │   ├── repository/           # Repositorios Spring Data
│   │   │   └── service/              # Interfaces e implementaciones (impl/)
│   │   └── resources/
│   │       ├── templates/                    # Vistas Thymeleaf
│   │       │   ├── fragments/layout.html     # Layout: head, navbar, alertas, footer
│   │       │   ├── index.html                # Panel principal
│   │       │   └── libros/ categorias/ usuarios/ prestamos/
│   │       ├── static/css/app.css            # Estilos propios
│   │       ├── application.properties        # Configuración común
│   │       ├── application-dev.properties    # PostgreSQL local
│   │       └── application-prod.properties   # Producción (variables de entorno)
│   └── test/                          # Pruebas con H2 en memoria
├── CONTRIBUTING.md                    # Reglas de ramas, commits, PR y versiones
├── CHANGELOG.md                       # Historial de versiones
└── pom.xml
```

## Base de datos

### Modelo

```text
roles 1 ──< usuarios 1 ──< prestamos >── 1 libros >── 1 categorias
```

| Tabla        | Descripción                                                        |
|--------------|--------------------------------------------------------------------|
| `roles`      | ADMIN, BIBLIOTECARIO, LECTOR                                       |
| `usuarios`   | Datos personales, email único, contraseña cifrada, rol, baja lógica |
| `categorias` | Clasificación de libros, nombre único                              |
| `libros`     | Catálogo con ISBN único y stock (`CHECK stock >= 0`)               |
| `prestamos`  | Usuario + libro, fechas de préstamo/devolución y estado (ACTIVO/DEVUELTO) |

### Opción A: PostgreSQL instalado

```bash
psql -U postgres -c "CREATE DATABASE sistema_biblioteca;"
psql -U postgres -d sistema_biblioteca -f database/01_schema.sql
psql -U postgres -d sistema_biblioteca -f database/02_data.sql
```

También puedes abrir los scripts en pgAdmin y ejecutarlos en orden.

### Opción B: Docker

```bash
docker compose up -d
```

Crea la base `sistema_biblioteca` y ejecuta los scripts de `database/` automáticamente.

### Credenciales

La aplicación lee la conexión desde variables de entorno (valores por defecto entre paréntesis):

| Variable        | Por defecto (perfil dev)                                |
|-----------------|---------------------------------------------------------|
| `DB_URL`        | `jdbc:postgresql://localhost:5432/sistema_biblioteca`   |
| `DB_USERNAME`   | `postgres`                                              |
| `DB_PASSWORD`   | `postgres`                                              |

Si tu contraseña local es distinta, defínela antes de ejecutar (PowerShell):

```powershell
$env:DB_PASSWORD = "tu_contrasena"
```

No guardes contraseñas reales en el repositorio.

Usuarios de prueba (contraseña `Biblioteca123`): `admin@biblioteca.com`, `maria.quispe@biblioteca.com`, `carlos.ramirez@correo.com`, `lucia.fernandez@correo.com`.

## Cómo levantar el proyecto

```powershell
# Windows
.\mvnw.cmd spring-boot:run
```

```bash
# Linux/macOS
./mvnw spring-boot:run
```

Abre `http://localhost:8080` para usar la aplicación web. La API REST está disponible bajo `http://localhost:8080/api/...`.

## Interfaz web

Las vistas usan **Bootstrap 5.3** e **iconos de Bootstrap** (cargados desde CDN) sobre un layout común en `templates/fragments/layout.html`. Cada página incluye los fragmentos `head`, `navbar`, `alertas`, `footer` y `scripts`, por lo que el diseño se cambia en un solo lugar.

| Ruta                          | Pantalla                                                        |
|-------------------------------|-----------------------------------------------------------------|
| `/`                           | Panel con totales de libros, categorías, usuarios y vencidos    |
| `/libros`                     | Listado con búsqueda por título, autor o ISBN; alta, edición y baja |
| `/categorias`                 | Tarjetas de categorías, detalle con sus libros, alta, edición y baja |
| `/usuarios`                   | Listado por rol, registro de usuarios, baja e historial de préstamos |
| `/prestamos`                  | Préstamos activos y vencidos, registro y devolución             |

Los formularios validan los datos en el servidor y muestran los errores debajo de cada campo; las reglas de negocio (sin stock, límite de préstamos, ISBN o email duplicado) se muestran como alertas.

## Ejecutar las pruebas

Las pruebas usan H2 en memoria y no requieren PostgreSQL:

```bash
.\mvnw.cmd test      # Windows
./mvnw test          # Linux/macOS
```

## Documentación de la API (Swagger / OpenAPI)

| URL | Contenido |
|-----|-----------|
| `/swagger-ui.html` | Swagger UI: probar cada endpoint con *Try it out* |
| `/v3/api-docs` | Especificación OpenAPI 3 en JSON (importable en Postman) |

La especificación la genera **springdoc-openapi** en cada arranque a partir de los controladores, DTOs y anotaciones de validación (`@NotBlank`, `@Min`…), así que siempre coincide con el código desplegado. La prueba `ApiRestTest` y el smoke test del CI fallan si la documentación deja de publicarse.

## Módulos y endpoints

### Libros — `/api/libros`

| Método | Ruta              | Descripción                    |
|--------|-------------------|--------------------------------|
| POST   | `/api/libros`     | Registrar libro                |
| GET    | `/api/libros`     | Listar libros activos          |
| GET    | `/api/libros/{id}`| Obtener libro                  |
| PUT    | `/api/libros/{id}`| Actualizar libro               |
| DELETE | `/api/libros/{id}`| Baja lógica                    |

### Usuarios — `/api/usuarios`

Administra a usuarios y bibliotecarios. Las contraseñas se cifran con `BCryptPasswordEncoder` antes de guardarse, se usa el patrón DTO para no exponer el hash de la contraseña y los usuarios se dan de baja de forma lógica (`activo = false`).

| Método | Ruta                 | Descripción                    |
|--------|----------------------|--------------------------------|
| POST   | `/api/usuarios`      | Crear usuario                  |
| GET    | `/api/usuarios`      | Listar usuarios activos        |
| GET    | `/api/usuarios/{id}` | Obtener usuario                |
| DELETE | `/api/usuarios/{id}` | Baja lógica                    |

### Categorías — `/api/categorias`

| Método | Ruta                          | Descripción                                   |
|--------|-------------------------------|-----------------------------------------------|
| POST   | `/api/categorias`             | Crear categoría (nombre único)                |
| GET    | `/api/categorias`             | Listar categorías activas                     |
| GET    | `/api/categorias/{id}`        | Obtener categoría                             |
| GET    | `/api/categorias/{id}/libros` | Libros activos de la categoría                |
| PUT    | `/api/categorias/{id}`        | Actualizar categoría                          |
| DELETE | `/api/categorias/{id}`        | Baja lógica (no permitida si tiene libros activos) |

### Préstamos — `/api/prestamos`

| Método | Ruta                               | Descripción                        |
|--------|------------------------------------|------------------------------------|
| POST   | `/api/prestamos`                   | Registrar préstamo                 |
| PATCH  | `/api/prestamos/{id}/devolucion`   | Registrar devolución               |
| GET    | `/api/prestamos`                   | Préstamos activos                  |
| GET    | `/api/prestamos/vencidos`          | Préstamos activos fuera de fecha   |
| GET    | `/api/prestamos/{id}`              | Obtener préstamo                   |
| GET    | `/api/prestamos/usuario/{id}`      | Historial de un usuario            |

Reglas de negocio:

- El usuario y el libro deben estar activos y el libro debe tener stock.
- Al prestar se descuenta 1 del stock; al devolver se repone.
- Máximo **3** préstamos activos por usuario y plazo por defecto de **14** días (configurable en `application.properties`).
- Un usuario no puede tener dos préstamos activos del mismo libro.

Ejemplo:

```bash
curl -X POST http://localhost:8080/api/prestamos \
  -H "Content-Type: application/json" \
  -d '{"usuarioId": 3, "libroId": 2, "dias": 7}'
```

### Respuestas de error

| Código | Cuándo                                                         |
|--------|----------------------------------------------------------------|
| 400    | Datos inválidos (validación) — devuelve el error por campo; JSON mal formado o id con formato incorrecto |
| 404    | Recurso no encontrado                                          |
| 409    | Duplicado (ISBN, email o nombre de categoría)                  |
| 422    | Regla de negocio incumplida (sin stock, límite de préstamos…)  |

## Flujo de trabajo del equipo

Ramas por funcionalidad, commits con Conventional Commits (`feat:`, `fix:`, `docs:`…), Pull Request con revisión de otro integrante y versiones con tags SemVer. Detalle completo en [CONTRIBUTING.md](CONTRIBUTING.md).

## Contenedores (Docker)

La aplicación se empaqueta con un `Dockerfile` multi-stage (JDK 21 para compilar, JRE 21 para ejecutar, usuario sin privilegios y `HEALTHCHECK` en `/actuator/health`). `docker-compose.yml` levanta la app y PostgreSQL 16; los scripts de `database/` se cargan solos en el primer arranque.

```bash
cp .env.example .env          # completar contraseñas (.env NO se sube al repo)
docker compose up -d --build  # app en http://localhost:8080
docker compose logs -f app
docker compose down           # agregar -v para borrar los datos
```

| Elemento   | Valor                                                             |
|------------|-------------------------------------------------------------------|
| Puertos    | `8080` (app, o la variable `PORT`) y `5432` (PostgreSQL)          |
| Volumen    | `biblioteca-data` → `/var/lib/postgresql/data`                    |
| Variables  | `SPRING_PROFILES_ACTIVE`, `DB_URL` o `DB_HOST`/`DB_PORT`/`DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, `CORS_ALLOWED_ORIGINS` |
| Salud      | `GET /actuator/health` · versión y commit: `GET /actuator/info`   |

## Integración y entrega continua (GitHub Actions)

```text
Issue → rama → commits → Pull Request → CI (secretos → build/pruebas → Docker + smoke test)
      → review + merge a main → CD (imagen en GHCR → verificación de la imagen → listo para despliegue)
```

| Workflow | Trigger | Qué hace |
|----------|---------|----------|
| [`ci.yml`](.github/workflows/ci.yml) | push a cualquier rama, PR a `main` | 1) Gitleaks busca secretos · 2) compila, prueba (H2) y empaqueta, publica reportes y JAR · 3) construye la imagen, la levanta con PostgreSQL y prueba `/actuator/health`, `/api/libros`, `/api/categorias` y `/`. Si algo falla, muestra los logs de los contenedores y bloquea el PR. |
| [`cd.yml`](.github/workflows/cd.yml) | CI exitoso sobre `main` | 1) Publica la imagen en `ghcr.io` (tags `latest` y SHA) · 2) descarga esa imagen, la ejecuta con PostgreSQL y comprueba `/actuator/health` → la versión queda **lista para despliegue** · 3) *(opcional, si `RENDER_ENABLED=true`)* llama al Deploy Hook de Render y verifica en `/actuator/info` el commit desplegado. |
| [`release.yml`](.github/workflows/release.yml) | tag `vX.Y.Z` | Compila, prueba y crea el GitHub Release con el JAR adjunto. |

## Despliegue en la nube

**En producción:** https://sistema-biblioteca-no8k.onrender.com · Swagger: https://sistema-biblioteca-no8k.onrender.com/swagger-ui.html

### Cómo se desplegó

Cada versión de `main` queda publicada y probada como imagen en **GitHub Container Registry**:

```bash
docker pull ghcr.io/fernadolizarragameza2903/sistemadebiblioteca:latest
```

`render.yaml` deja definida la plataforma (Blueprint de Render): un web service Docker y una base PostgreSQL, ambos del plan gratuito. Las credenciales de la BD las genera Render y llegan como variables de entorno. Pasos (el despliegue se hace con *Manual Deploy* en Render; el Deploy Hook de los pasos 3–5 es opcional):

1. Render → **New → Blueprint** → elegir este repositorio → **Apply**.
2. Crear el esquema una sola vez con la *External Database URL* de Render:
   ```bash
   docker run --rm -v "$PWD/database:/db" postgres:16-alpine \
     psql "<EXTERNAL_DATABASE_URL>" -f /db/01_schema.sql -f /db/02_data.sql
   ```
3. En el servicio: **Settings → Deploy Hook** → copiar la URL. En `CORS_ALLOWED_ORIGINS` poner la URL pública.
4. En GitHub → **Settings → Environments → production**: secreto `RENDER_DEPLOY_HOOK_URL`.
5. En GitHub → **Settings → Secrets and variables → Actions → Variables** (de repositorio): `RENDER_ENABLED=true` y `APP_URL` (URL pública, sin `/` final). `RENDER_ENABLED` debe ser de repositorio porque se evalúa en el `if:` del job antes de entrar al environment. Desde ese momento cada merge a `main` con CI en verde se despliega automáticamente.

Guía completa paso a paso: [docs/01-Pasos-Despliegue.md](docs/01-Pasos-Despliegue.md).

## Seguridad y configuración

- Ninguna credencial está en el código: `application-prod.properties` y `docker-compose.yml` solo leen variables de entorno; `.env` está en `.gitignore` y `.env.example` es la plantilla.
- Los secretos del pipeline (`RENDER_DEPLOY_HOOK_URL`) viven en GitHub Secrets; el login a GHCR usa el `GITHUB_TOKEN` temporal del workflow.
- El pipeline ejecuta **Gitleaks** en cada push para detectar secretos subidos por error.
- El contenedor corre con un usuario sin privilegios y en producción no se muestran trazas de error ni detalles de salud.
