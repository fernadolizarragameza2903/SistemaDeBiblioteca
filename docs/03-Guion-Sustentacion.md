# Guion de sustentación — Grupo 04

Sistema de Biblioteca · Herramientas de Desarrollo (100000S61T) · 30 minutos

| Bloque | Tiempo | Responsable |
|--------|--------|-------------|
| Exposición (PPT) | 12 min | Los 3 (ver reparto) |
| Demostración | 8 min | Jairo (demo 1) y Fernando L. (demo 2) |
| Preguntas | 8 min | Quien domine el tema (ver tabla de preguntas) |
| Retroalimentación | 2 min | — |

> El docente puede pedir a **cualquiera** que explique o ejecute algo. Los tres deben leer todo este guion y practicar las dos demos al menos una vez.

---

## 1. Reparto de la exposición (12 min)

| # | Tema del balotario | Diapositivas | Expone | Min |
|---|--------------------|--------------|--------|-----|
| 1 | Problema, usuarios, objetivos y alcance | 1–3 | **Fernando Lizarraga** | 2 |
| 2 | SCRUM: gráfico, sprints y backlog | 4–7 | **Jairo Sánchez** | 2.5 |
| 3 | Git, colaboración, actividades e incidencias | 8–10 | **Jairo Sánchez** | 2 |
| 4 | DER normalizado y relaciones | 11 | **Fernando Lizarraga** | 1.5 |
| 5 | Swagger/OpenAPI, códigos HTTP, pruebas y gráfico de errores | 12–14 | **Fernando Rivadeneira** | 2 |
| 6 | CI/CD, URL pública y demostración funcional | 15–17 | **Fernando Rivadeneira** | 1.5 |
| 7 | Conclusiones y bibliografía APA | 18–20 | **Fernando Lizarraga** | 0.5 |

---

## 2. Respuestas a las 10 preguntas

### P1. ¿Qué valor aporta la solución y cómo demuestran que cumple sus objetivos?

**Valor:** la biblioteca deja de controlar préstamos en papel. El sistema impide prestar libros sin stock, evita duplicados (ISBN, email, categoría), avisa préstamos vencidos y está disponible por una URL pública 24/7.
**Cómo lo demostramos (con evidencia, no con palabras):**
- Cada objetivo tiene una prueba automatizada: sin stock → 422 (`noPermitePrestarLibroSinStock`), ISBN duplicado → 409 (`noPermiteIsbnDuplicado`), datos inválidos → 400 (`ApiRestTest`), máximo 3 préstamos (`respetaMaximoDePrestamosActivosPorUsuario`). **27 pruebas** que corren en cada PR.
- El CI levanta la app real con PostgreSQL y prueba los endpoints (smoke test).
- Demo en vivo en la URL pública.

### P2. ¿Cómo diferencian Product Backlog y Sprint Backlog?

- **Product Backlog**: lista completa y priorizada de lo que el producto necesita (HU-01 a HU-23, 103 puntos). La prioriza el Product Owner (Fernando L.). Es "vivo": HU-20 Paginación (#17) sigue ahí para el futuro.
- **Sprint Backlog**: el subconjunto que el equipo se compromete a terminar en un sprint, partido en tareas. En GitHub = issues con el **milestone** del sprint. Ejemplo: Sprint 3 = #19 CI, #20 Docker, #21 credenciales, #22 CD, #16 pruebas, + bugs #23, #25, #29.
- Diferencia clave: el Product Backlog responde "**qué** queremos", el Sprint Backlog "**qué haremos ahora y cómo**".

### P3. ¿Cómo realizaron el seguimiento del progreso y pendientes?

- **GitHub Projects** con columnas Backlog → Pendiente → En progreso → En revisión → Bloqueada → Finalizada (reglas en `CONTRIBUTING.md`).
- **Milestones**: APF1-APF2 (11/11 cerrados), APF3 (14 cerrados, 4 abiertos).
- **Etiquetas** de tipo y prioridad; cada issue con **responsable**.
- **Burndown** y **velocidad** (diapositiva 6).
- Pendientes visibles: #12, #14, #15 (documentación) y #17 (paginación, fuera de alcance).

### P4. ¿Qué convenciones utilizaron en ramas y commits?

- **GitHub Flow**: `main` protegido, nadie hace commit directo; todo entra por PR con CI verde y 1 aprobación.
- **Ramas**: `tipo/numeroIssue-descripcion` → `feature/19-pipeline-ci`, `fix/25-permiso-mvnw`, `test/16-pruebas-libro`, `chore/23-release-v0.4.0`. Prefijos: feature, fix, docs, refactor, test, chore, hotfix.
- **Commits**: Conventional Commits `tipo(alcance): descripción en imperativo` → `fix(build): dar permiso de ejecucion a mvnw para Linux y CI`. Tipos: feat, fix, docs, style, refactor, test, chore, ci, perf.
- **Versiones**: SemVer con tags anotados `v0.1.0` … `v0.5.0` y CHANGELOG (Keep a Changelog).
- Lección aprendida: los primeros commits ("controller", "union de carpeta") no seguían la convención; por eso escribimos `CONTRIBUTING.md` en el Sprint 2.

### P5. ¿Cómo gestionaron una incidencia desde su identificación hasta el cierre?

Ejemplo real **#25 – el build falla en Linux/CI porque `mvnw` no tiene permiso de ejecución**:
1. **Identificación**: el primer run del CI falló con `Permission denied` en `./mvnw`.
2. **Registro**: issue con plantilla `error.md` (pasos, esperado vs. obtenido), etiquetas `bug`, `prioridad: alta`, `ci-cd`, milestone APF3, responsable.
3. **Tablero**: Pendiente → En progreso al crear la rama `fix/25-permiso-mvnw`.
4. **Corrección**: `git update-index --chmod=+x mvnw` → commit `fix(build): dar permiso de ejecucion a mvnw para Linux y CI`.
5. **PR #26** con `Closes #25` → CI en verde → revisión → merge.
6. **Cierre automático** del issue y tarjeta en Finalizada; registrado en el CHANGELOG 0.4.0.
Otro ejemplo: **#29** (CD fallaba sin plataforma conectada) → PR #30.

### P6. ¿Qué decisiones tomaron al elaborar el modelo de datos?

- **5 tablas en 3FN**: roles, usuarios, categorias, libros, prestamos. Rol y categoría se referencian por FK (no se repite texto).
- **prestamos** resuelve la relación N:M entre usuarios y libros y guarda historia (fechas y estado).
- **Integridad en la BD, no solo en Java**: `UNIQUE` (email, ISBN, nombre de categoría), `CHECK stock >= 0`, `CHECK estado IN ('ACTIVO','DEVUELTO')`, `CHECK` fecha esperada ≥ fecha préstamo.
- **Baja lógica** (`activo`) para no perder el historial de préstamos.
- **Índices** en FK y en `LOWER(titulo)` para la búsqueda.
- **IDs `BIGINT IDENTITY`**, contraseña como `password_hash` (BCrypt), triggers para `fecha_actualizacion`.
- **El esquema manda**: Hibernate solo valida (`ddl-auto=validate`); los cambios se hacen en `database/01_schema.sql` y se revisan en el PR.

### P7. ¿Cómo mantienen actualizada la documentación Swagger/OpenAPI?

- No se escribe a mano: **springdoc-openapi** la **genera en cada arranque** desde los controladores, DTOs y anotaciones de validación (`@NotBlank`, `@Min`, `@Max`). Si alguien agrega un endpoint, aparece solo.
- `@Tag` agrupa por módulo y `OpenApiConfig` toma la **versión del `pom.xml`** (se ve `0.5.0` en Swagger).
- **Está protegida por pruebas**: `ApiRestTest` verifica que `/v3/api-docs` contenga los 4 módulos y que Swagger UI responda; el smoke test del CI hace lo mismo contra el contenedor. Si la documentación se rompe, el PR no se puede mergear.
- URL: `/swagger-ui.html` y `/v3/api-docs`.

### P8. ¿Qué pruebas unitarias realizaron?

27 pruebas (JUnit 5 + Spring Boot Test + MockMvc, BD H2 en memoria):

| Clase | # | Qué valida |
|-------|---|-----------|
| `LibroServiceTest` | 8 | crear con/sin categoría, ISBN duplicado (crear y actualizar), categoría inexistente, baja lógica, libro inexistente |
| `PrestamoServiceTest` | 5 | descuenta y repone stock, sin stock, devolver dos veces, máximo de préstamos |
| `CategoriaServiceTest` | 3 | crear/listar, nombre duplicado sin importar mayúsculas, no borrar con libros activos |
| `ApiRestTest` | 7 | OpenAPI, Swagger UI, 400 por campo, JSON mal formado, id inválido, 404, préstamo inválido |
| `VistasWebTest` | 3 | todas las vistas renderizan, flujo web de préstamo, errores de formulario |
| `ApplicationTests` | 1 | el contexto levanta |

Se ejecutan en cada PR (job "2. Build y pruebas") y los reportes quedan como artefacto.

### P9. ¿Qué eventos desencadenan el pipeline CI/CD?

| Workflow | Evento | Detalle |
|----------|--------|---------|
| `ci.yml` | `pull_request` hacia `main` | Valida cada PR antes del merge (check obligatorio) |
| `ci.yml` | `push` a `main` | Después del merge (ignora cambios solo en `*.md` y `docs/**`) |
| `ci.yml` | `workflow_dispatch` | Ejecución manual |
| `cd.yml` | `workflow_run` del CI **completado con éxito** en `main` | Publica imagen en GHCR → la verifica → despliega en Render |
| `cd.yml` | `workflow_dispatch` | Redesplegar manualmente |
| `release.yml` | `push` de un tag `v*.*.*` | Compila, prueba y crea el GitHub Release con el JAR |

`concurrency` cancela corridas viejas de CI en la misma rama y evita dos despliegues simultáneos.

### P10. ¿Cómo abordarían un despliegue fallido o error en producción?

1. **Prevenir**: no llega a producción nada que no pase CI + verificación de la imagen en el CD. Render usa health check (`/actuator/health`): si la versión nueva no responde UP, **mantiene viva la anterior**.
2. **Detectar**: el job "Verificar que el nuevo commit está en producción" falla si `/actuator/info` no muestra el SHA nuevo en 15 min; logs en Actions y en Render.
3. **Contener (rollback)**: Render → Events → deploy anterior → **Rollback**; o desplegar la imagen anterior de GHCR (cada imagen tiene el tag del SHA).
4. **Corregir**: issue `bug` con prioridad alta → rama `hotfix/...` → PR → CI → merge → CD.
5. **Aprender**: registrar en el CHANGELOG y en la retrospectiva (ej. #29 nos llevó a separar el CD en etapas).

---

## 3. Demostraciones prácticas (8 min)

### Demo 1 — Ciclo completo de una incidencia (Jairo, ~4 min)

Preparado: el ISBN acepta cualquier texto (por ejemplo `"abc"`). Es una incidencia real y pequeña.

1. **Issue** → New issue → plantilla *Error*: "fix: el ISBN acepta texto con formato invalido". Etiquetas `bug`, `prioridad: media`; milestone actual; asignarse. Moverlo a **En progreso** en el tablero.
2. **Rama**:
   ```powershell
   git switch main; git pull
   git switch -c fix/NN-validar-formato-isbn
   ```
3. **Cambio** en `LibroRequestDTO.java` (sobre `isbn`):
   ```java
   @Pattern(regexp = "^[0-9-]{10,17}X?$", message = "El ISBN solo admite digitos y guiones (10 a 13 digitos)")
   ```
   (agregar `import jakarta.validation.constraints.Pattern;`). Verificar que los ISBN de `02_data.sql` y de las pruebas cumplan el patrón antes de la sustentación.
4. **Commit y push**:
   ```powershell
   git add src/main/java/com/sistemadebiblioteca/dto/LibroRequestDTO.java
   git commit -m "fix(libros): validar formato de ISBN" -m "Closes #NN"
   git push -u origin fix/NN-validar-formato-isbn
   ```
5. **PR** con la plantilla → revisor: otro integrante → mostrar el **CI corriendo**.
6. **Review** (Approve) → **Merge** → mostrar que el issue se **cerró solo** y la tarjeta pasó a Finalizada → mostrar el **CD** desplegando.

> Si no hay tiempo para esperar el CI (~5 min), mostrar el ciclo ya cerrado de **#25 → PR #26** o **#29 → PR #30**.

### Demo 2 — Funcionalidad en la nube con datos incorrectos (Fernando L., ~4 min)

1. Abrir `https://APP/swagger-ui.html` (despertar el servicio 15 min antes).
2. **Caso correcto**: `POST /api/libros` → *Try it out*:
   ```json
   {"titulo": "Building Microservices", "autor": "Sam Newman", "isbn": "9781491950357", "categoriaId": 1, "stock": 3}
   ```
   → **201 Created**.
3. **Datos incorrectos**:
   ```json
   {"titulo": "", "autor": "", "isbn": "", "stock": -5}
   ```
   → **400** con un mensaje por campo (`"stock": "El stock no puede ser negativo"`…).
4. **Duplicado**: repetir el paso 2 → **409** "Ya existe un libro con el ISBN 9781491950357". (Si ya se usó en un ensayo, cambiar el ISBN para el paso 2.)
5. **Regla de negocio**: `POST /api/prestamos` con `{"usuarioId": 3, "libroId": 9999}` → **404**; con un libro sin stock → **422**.
6. (Opcional) En la interfaz web `https://APP/libros/nuevo` enviar el formulario vacío → errores debajo de cada campo.
7. Cerrar mostrando `https://APP/actuator/info` → versión y commit desplegado = el último merge.

---

## 4. Evidencias a tener abiertas

- Repositorio: Code, **Issues** (filtro `is:closed label:bug`), **Pull requests** (cerrados con revisión), **Projects** (tablero), **Milestones**, **Actions** (CI/CD/Release en verde), **Releases** (v0.1.0 … v0.5.0), **Packages** (imagen GHCR).
- Render: servicio Live, Events (historial de deploys), Logs.
- `git log --oneline --graph --all` en la terminal (ramas y merges).
