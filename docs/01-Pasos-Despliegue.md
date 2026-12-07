# Guía de ejecución y despliegue — Sistema de Biblioteca

**Estado: desplegado.** URL pública: https://sistema-biblioteca-no8k.onrender.com · Swagger: https://sistema-biblioteca-no8k.onrender.com/swagger-ui.html

Proyecto final · Herramientas de Desarrollo (100000S61T) · Grupo 04

Este documento lista **todo lo que se necesita** y **todos los pasos**, en orden, para pasar de "código en GitHub" a "aplicación funcionando con URL pública", que es lo que pide la sustentación (punto 6 y desafío práctico 2).

---

## 0. Resumen rápido (checklist)

| # | Paso | Quién | Tiempo | Hecho |
|---|------|-------|--------|-------|
| 1 | Tener instalado Git, JDK 21 y Docker Desktop | los 3 | 20 min | [ ] |
| 2 | Clonar y levantar en local con Docker (`docker compose up -d --build`) | los 3 | 10 min | [ ] |
| 3 | Mergear el PR `feature/swagger-openapi-despliegue` (CI en verde + 1 aprobación) | revisor | 10 min | [ ] |
| 4 | Crear la cuenta de Render con GitHub y aplicar el Blueprint `render.yaml` | Fernando L. | 15 min | [ ] |
| 5 | Cargar el esquema y los datos en la BD de Render (una sola vez) | Fernando L. | 5 min | [ ] |
| 6 | (Opcional, no usado) Deploy Hook para despliegue automático desde GitHub | — | 5 min | — |
| 7 | Probar el CD: `workflow_dispatch` de CD o un merge a `main` | Fernando R. | 15 min | [ ] |
| 8 | Crear el tag `v0.5.0` → Release automático | Jairo | 5 min | [ ] |
| 9 | Ensayar las 2 demostraciones en la URL pública | los 3 | 20 min | [ ] |

---

## 1. Lo que hay que tener

### 1.1 Cuentas

| Cuenta | Para qué | Costo |
|--------|----------|-------|
| GitHub (las 3 ya existen: `fernadolizarragameza2903`, `Fernando27u`, `SanchezMRL`) | Repositorio, Issues, Projects, PR, Actions, GHCR | Gratis |
| Render (https://render.com, entrar con **Sign in with GitHub** con la cuenta dueña del repo) | Hosting del contenedor + PostgreSQL gestionado | Plan Free (no pide tarjeta para el web service free) |

### 1.2 Software en la PC (cada integrante)

| Software | Versión | Comprobar con |
|----------|---------|---------------|
| Git | 2.40+ | `git --version` |
| JDK | 21 (Temurin recomendado; 21+ funciona) | `java -version` |
| Docker Desktop | 4.x con WSL2 | `docker --version` y `docker compose version` |
| Navegador | cualquiera | — |
| (Opcional) IntelliJ / VS Code | — | — |
| (Opcional) Postman o `curl` | — | `curl --version` |

> Maven **no** hace falta: el proyecto trae Maven Wrapper (`mvnw` / `mvnw.cmd`). PostgreSQL **no** hace falta instalarlo: lo levanta Docker.

### 1.3 Archivos del repositorio que intervienen

| Archivo | Función |
|---------|---------|
| `Dockerfile` | Imagen multi-stage (JDK 21 compila → JRE 21 ejecuta), usuario sin privilegios, `HEALTHCHECK` |
| `docker-compose.yml` | App + PostgreSQL 16; carga `database/*.sql` en el primer arranque |
| `.env.example` → `.env` | Contraseñas locales (el `.env` está en `.gitignore`) |
| `render.yaml` | Infraestructura como código: web service Docker + PostgreSQL en Render |
| `.github/workflows/ci.yml` | CI: secretos → build + 27 pruebas → Docker + smoke test (incluye Swagger y validación 400) |
| `.github/workflows/cd.yml` | CD: imagen a GHCR → verificación → despliegue a Render |
| `.github/workflows/release.yml` | Release con el JAR al crear un tag `vX.Y.Z` |
| `src/main/resources/application-prod.properties` | Perfil de producción (todo por variables de entorno) |

---

## 2. Ejecutar en local

### Opción A — Todo con Docker (recomendada, igual a producción)

```powershell
git clone https://github.com/fernadolizarragameza2903/SistemaDeBiblioteca.git
cd SistemaDeBiblioteca
copy .env.example .env            # Linux/macOS: cp .env.example .env
# editar .env y poner una contraseña en POSTGRES_PASSWORD
docker compose up -d --build
docker compose logs -f app        # esperar "Started SistemaDeBibliotecaApplication"
```

Abrir:

| URL | Qué es |
|-----|--------|
| http://localhost:8080 | Interfaz web |
| http://localhost:8080/swagger-ui.html | Swagger UI (documentación interactiva) |
| http://localhost:8080/v3/api-docs | Especificación OpenAPI en JSON |
| http://localhost:8080/actuator/health | Salud (`{"status":"UP"}`) |
| http://localhost:8080/actuator/info | Versión y commit desplegado |

Apagar: `docker compose down` (agregar `-v` para borrar también los datos).

### Opción B — Solo la BD en Docker y la app con Maven Wrapper

```powershell
docker compose up -d postgres
$env:DB_PASSWORD = "la-misma-de-POSTGRES_PASSWORD"
.\mvnw.cmd spring-boot:run
```

### Ejecutar las pruebas

```powershell
.\mvnw.cmd test        # 27 pruebas con H2 en memoria, no necesita PostgreSQL
```

---

## 3. Desplegar en la nube (Render)

> Requisito previo: el PR `feature/swagger-openapi-despliegue` ya está mergeado en `main` y el CI está en verde.

### 3.1 Crear la infraestructura con el Blueprint

1. Entrar a https://dashboard.render.com con **Sign in with GitHub** (cuenta dueña del repo).
2. **New + → Blueprint**.
3. Conectar GitHub y dar acceso al repositorio `SistemaDeBiblioteca`.
4. Render lee `render.yaml` y muestra lo que va a crear:
   - Web service `sistema-biblioteca` (Docker, plan Free, región Oregon, health check `/actuator/health`).
   - Base de datos `biblioteca-db` (PostgreSQL, plan Free).
5. Le pedirá el valor de `CORS_ALLOWED_ORIGINS`: poner por ahora `https://sistema-biblioteca.onrender.com` (se corrige en el paso 3.3 si la URL real es otra).
6. **Apply**. Esperar a que la BD quede *Available* y el servicio termine el primer build (5–10 min).

> El primer arranque del servicio **puede fallar** con `Schema-validation: missing table`, porque la BD está vacía (`ddl-auto=validate`). Es esperado: se corrige en el paso 3.2.

### 3.2 Cargar el esquema y los datos (una sola vez)

1. En Render → `biblioteca-db` → **Connect** → copiar la **External Database URL** (empieza con `postgresql://`).
2. Desde la raíz del proyecto, en PowerShell:

```powershell
docker run --rm -v "${PWD}/database:/db" postgres:16-alpine `
  psql "PEGAR_EXTERNAL_DATABASE_URL?sslmode=require" -f /db/01_schema.sql -f /db/02_data.sql
```

   En Git Bash / Linux / macOS:

```bash
docker run --rm -v "$PWD/database:/db" postgres:16-alpine \
  psql "PEGAR_EXTERNAL_DATABASE_URL?sslmode=require" -f /db/01_schema.sql -f /db/02_data.sql
```

3. En Render → `sistema-biblioteca` → **Manual Deploy → Deploy latest commit**.
4. Cuando el estado sea **Live**, abrir `https://<tu-servicio>.onrender.com/actuator/health` → debe responder `{"status":"UP"}`.

> ⚠ `01_schema.sql` **borra y recrea** las tablas. No volver a ejecutarlo sobre la BD de producción después de la sustentación, o se pierden los datos.

### 3.3 Ajustar CORS con la URL real

Render → `sistema-biblioteca` → **Environment** → `CORS_ALLOWED_ORIGINS` = la URL pública exacta (sin `/` al final) → **Save** (redeploy automático).

### 3.4 (Opcional — no lo usamos) Conectar el pipeline de CD con Render

> Estado actual: **no está configurado**. El CD publica y verifica la imagen en cada merge; el despliegue en Render se hace con **Manual Deploy → Deploy latest commit**. Lo siguiente queda documentado por si se quiere automatizar.


1. Render → `sistema-biblioteca` → **Settings → Deploy Hook** → copiar la URL (es secreta).
2. GitHub → repositorio → **Settings → Environments → New environment** → nombre `production`.
3. Dentro de `production` → **Environment secrets → Add secret**: `RENDER_DEPLOY_HOOK_URL` = URL del Deploy Hook.
4. GitHub → **Settings → Secrets and variables → Actions → pestaña Variables → New repository variable** (variables **del repositorio**, no del environment):
   - `RENDER_ENABLED` = `true`
   - `APP_URL` = `https://<tu-servicio>.onrender.com` (sin `/` final)

   > Importante: `RENDER_ENABLED` se evalúa en el `if:` del job, **antes** de entrar al environment; por eso tiene que ser variable de repositorio. Si se crea dentro del environment, el job de despliegue nunca se ejecuta.
5. (Recomendado) En `production` → **Required reviewers**: agregar a otro integrante. Así cada despliegue a producción pide una aprobación manual (evidencia de control).

### 3.5 Probar el despliegue continuo

- GitHub → **Actions → CD → Run workflow** (rama `main`), o hacer un merge a `main`.
- El job **3. Desplegar en Render** llama al Deploy Hook y espera hasta que `/actuator/info` muestre el SHA del commit nuevo. Si en 15 min no aparece, el job falla (ver sección 6).
- Captura de pantalla del run en verde = evidencia para el criterio **CD**.

### 3.6 Publicar la versión

```powershell
git switch main
git pull origin main
git tag -a v0.5.0 -m "v0.5.0: Swagger/OpenAPI, validaciones y despliegue en Render"
git push origin v0.5.0
```

El workflow **Release** compila, prueba y crea el GitHub Release con el JAR adjunto.

---

## 4. Verificación en la nube (antes de la sustentación)

Reemplazar `APP` por la URL pública.

```bash
curl https://APP/actuator/health                       # {"status":"UP"}
curl https://APP/actuator/info                         # version 0.5.0 y commit
curl https://APP/api/libros                            # lista de libros (200)

# Validación de datos incorrectos (desafío práctico 2) -> 400 con error por campo
curl -i -X POST https://APP/api/libros -H "Content-Type: application/json" \
  -d '{"titulo":"","autor":"","isbn":"","stock":-5}'

# Regla de negocio -> 404 / 422
curl -i -X POST https://APP/api/prestamos -H "Content-Type: application/json" \
  -d '{"usuarioId":3,"libroId":9999}'
```

En PowerShell usar `curl.exe` en lugar de `curl`, o hacerlo desde **Swagger UI** (`https://APP/swagger-ui.html` → *Try it out*), que es lo más visual para el jurado.

---

## 5. Día de la sustentación

1. **15 minutos antes** abrir `https://APP/actuator/health`: en el plan Free el servicio se "duerme" tras 15 min sin tráfico y el primer acceso tarda ~1 min en despertar.
2. Tener abiertas estas pestañas: URL pública · Swagger UI · GitHub (Issues, Projects, Pull requests, Actions, Releases, Packages) · Render (Events/Logs).
3. Tener el PPT `docs/Presentacion-Sustentacion-Grupo04.pptx` y el guion de sustentación (en Documentos de la PC).
4. Plan B si Render no responde: `docker compose up -d` en local con la misma imagen (`docker pull ghcr.io/fernadolizarragameza2903/sistemadebiblioteca:latest`).

---

## 6. Si algo falla (despliegue fallido o error en producción)

| Síntoma | Dónde mirar | Solución |
|---------|-------------|----------|
| CI rojo en el PR | Actions → run → job en rojo; artefacto `reportes-pruebas` | Corregir en la misma rama; el PR no se puede mergear hasta que pase |
| Render: `missing table` al arrancar | Render → Logs | No se cargó el esquema: repetir 3.2 |
| Render: `Connection refused` / timeout BD | Render → Logs y estado de `biblioteca-db` | Verificar que la BD esté *Available* y que las variables `DB_*` vengan de `fromDatabase` |
| CD: "El commit no apareció en /actuator/info" | Actions → CD → job 3 y Render → Events | Ver logs del build en Render; si la versión nueva no arranca, Render **mantiene la anterior viva** (zero-downtime) |
| Error en producción después de desplegar | Render → Logs, `/actuator/health` | **Rollback inmediato**: Render → Events → deploy anterior → *Rollback*. Luego issue `bug` + rama `hotfix/` → PR → CI → merge → CD |
| Puerto ocupado en local (8080 o 5432) | `docker compose ps` | Detener el otro proceso o cambiar el puerto en `docker-compose.yml` |

---

## 7. Costos y límites del plan gratuito (decírselo al jurado si pregunta)

- Web service Free: se suspende tras 15 min sin tráfico; 750 h/mes.
- PostgreSQL Free: 1 GB; Render le pone fecha de expiración (revisar en el panel de la BD). Para un sistema real se pasaría a un plan pago o a otra nube (la imagen está en GHCR y corre en cualquier proveedor con Docker).
