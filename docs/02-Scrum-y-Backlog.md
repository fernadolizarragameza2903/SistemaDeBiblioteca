# Gestión ágil con SCRUM — Sistema de Biblioteca

Proyecto final · Herramientas de Desarrollo (100000S61T) · Grupo 04
Docente: Omar David Machuca Ñuflo

| Integrante | Código | GitHub | Rol Scrum |
|------------|--------|--------|-----------|
| Fernando Daniel Lizarraga Meza | U23250629 | `fernadolizarragameza2903` | Product Owner + DevOps (dueño del repositorio, CI/CD y nube) |
| Jairo Sánchez Morales | U23219328 | `SanchezMRL` | Scrum Master (creó el backlog y los issues, facilita el tablero) |
| Fernando Rivadeneira Medina | U23246129 | `Fernando27u` | Development Team (backend, pruebas, documentación) |

> En un equipo de 3 los roles se combinan: los tres también desarrollan. Lo importante es que cada responsabilidad (priorizar, facilitar, construir) tiene un dueño claro.

---

## 1. Visión del producto

**Problema.** Una biblioteca pequeña registra libros y préstamos en cuadernos u hojas de cálculo: no sabe cuántos ejemplares tiene disponibles, no detecta préstamos vencidos y un mismo libro puede registrarse dos veces.

**Usuarios.** Bibliotecario (registra libros, usuarios y préstamos), administrador (gestiona catálogo y roles), lector (es quien recibe el préstamo).

**Objetivo general.** Una aplicación web y API REST que centralice catálogo, usuarios y préstamos, con reglas de negocio automáticas, desplegada en la nube y construida con un flujo profesional (Git → PR → CI/CD → Docker → cloud).

**Objetivos específicos (medibles).**

| # | Objetivo | Cómo se demuestra |
|---|----------|-------------------|
| O1 | Controlar el stock: nunca prestar un libro sin ejemplares | `CHECK stock >= 0` + prueba `noPermitePrestarLibroSinStock` → 422 |
| O2 | Evitar datos duplicados (ISBN, email, categoría) | Restricciones `UNIQUE` + 409 + pruebas |
| O3 | Detectar préstamos vencidos | `GET /api/prestamos/vencidos` y panel web |
| O4 | Rechazar datos incorrectos sin romper el sistema | 400 con error por campo, 5 pruebas en `ApiRestTest` |
| O5 | Entregar de forma automatizada y reproducible | CI (27 pruebas) + CD a GHCR y Render + Release por tag |

**Alcance.** Incluye: libros, categorías, usuarios con contraseña cifrada, préstamos/devoluciones, reporte resumen, interfaz web y API documentada. **Fuera de alcance** (quedan en el Product Backlog para futuras versiones): login por roles, reservas, multas y paginación.

---

## 2. Product Backlog (priorizado, con estimación en story points)

Escala de estimación: Fibonacci (1, 2, 3, 5, 8). Prioridad MoSCoW: **M** (Must), **S** (Should), **C** (Could).

| ID | Historia de usuario | Criterios de aceptación | Pts | Prior. | Issue(s) | Sprint | Estado |
|----|---------------------|-------------------------|-----|--------|----------|--------|--------|
| HU-01 | Como bibliotecario quiero registrar, editar, listar y dar de baja libros para mantener el catálogo | CRUD en `/api/libros`; ISBN obligatorio; stock ≥ 0; baja lógica | 8 | M | #3 #4 #5 #6 · PR #1 | 1 | Hecho |
| HU-02 | Como administrador quiero registrar usuarios con contraseña cifrada para proteger sus datos | BCrypt; el hash nunca se devuelve (DTO); email único → 409 | 5 | M | #9 · PR #2 | 1 | Hecho |
| HU-03 | Como consumidor de la API quiero errores uniformes para saber qué falló | `GlobalExceptionHandler`: 400/404/409/422 con mensaje | 3 | M | #7 | 1 | Hecho |
| HU-04 | Como equipo queremos configurar seguridad y CORS para consumir la API desde el front | `SecurityConfig`, `CorsConfig` por perfil | 3 | S | #8 | 1 | Hecho |
| HU-05 | Como bibliotecario quiero clasificar libros por categoría | CRUD `/api/categorias`; nombre único; no borrar si tiene libros activos | 5 | M | #10 | 2 | Hecho |
| HU-06 | Como bibliotecario quiero registrar préstamos y devoluciones para controlar el stock | Descuenta/repone stock; máx. 3 activos; plazo 14 días; vencidos | 8 | M | #18 | 2 | Hecho |
| HU-07 | (Bug) Como bibliotecario no quiero que se registre dos veces el mismo ISBN | 409 al crear o actualizar con ISBN existente | 2 | M | #13 | 2 | Hecho |
| HU-08 | Como equipo queremos un modelo de datos normalizado en PostgreSQL | Scripts `01_schema.sql` y `02_data.sql`; FK, UNIQUE, CHECK, índices | 5 | M | — (rama `feature/base-de-datos`) | 2 | Hecho |
| HU-09 | Como bibliotecario quiero pantallas web para no usar la API a mano | Thymeleaf + Bootstrap: libros, categorías, usuarios, préstamos, panel | 8 | S | — (ramas `feature/frontend-*`) | 2 | Hecho |
| HU-10 | Como administrador quiero ver un resumen de indicadores | `GET /api/reportes/resumen` | 2 | C | — (rama `feature/reporte-resumen`) | 2 | Hecho |
| HU-11 | Como equipo queremos integración continua para no romper `main` | `ci.yml`: Gitleaks → build + pruebas → Docker + smoke test; check obligatorio | 5 | M | #19 · PR #24 | 3 | Hecho |
| HU-12 | Como equipo queremos contenerizar la app para ejecutarla igual en cualquier lugar | Dockerfile multi-stage, usuario no root, HEALTHCHECK, compose | 5 | M | #20 · PR #24 | 3 | Hecho |
| HU-13 | (Bug de seguridad) No exponer credenciales en el repositorio | `.env` ignorado, `.env.example`, Gitleaks | 2 | M | #21 · PR #24 | 3 | Hecho |
| HU-14 | Como equipo queremos entrega continua a la nube | `cd.yml`: GHCR → verificación → Render; `render.yaml`; `release.yml` | 5 | M | #22 · PR #27 #30 | 3 | Hecho |
| HU-15 | Como equipo queremos pruebas unitarias del módulo libro | 8 pruebas en `LibroServiceTest` | 3 | S | #16 · PR #28 | 3 | Hecho |
| HU-16 | Como integrador quiero documentación OpenAPI/Swagger siempre actualizada | `/swagger-ui.html`, `/v3/api-docs`, verificado en CI | 3 | M | PR #32 | 4 | Hecho |
| HU-17 | Como usuario quiero que los datos incorrectos se rechacen con 400 y no con error 500 | JSON mal formado e id inválido → 400; 7 pruebas REST | 2 | M | PR #32 | 4 | Hecho |
| HU-18 | Como docente quiero acceder a la app por una URL pública | Render Live, `/actuator/health` UP, imagen verificada por el CD | 5 | M | PR #32 · Render | 4 | Hecho |
| HU-19 | Como equipo queremos la documentación técnica final | Informe técnico, guía de despliegue, Scrum y PPT | 3 | M | #12 #14 #15 | 4 | Hecho |
| HU-20 | Como lector quiero ver el catálogo paginado | `?page=&size=` en `/api/libros` | 3 | C | #17 | Futuro | Backlog |
| HU-21 | Como usuario quiero iniciar sesión según mi rol | Login, ADMIN/BIBLIOTECARIO/LECTOR | 8 | C | — | Futuro | Backlog |
| HU-22 | Como lector quiero reservar un libro sin stock | Cola de reservas | 5 | C | — | Futuro | Backlog |
| HU-23 | Como bibliotecario quiero calcular multas por retraso | Monto por día de atraso | 5 | C | — | Futuro | Backlog |

**Totales:** 103 puntos · 82 completados en el alcance del curso · 21 en backlog futuro.

---

## 3. Product Backlog vs. Sprint Backlog (pregunta 2)

| | Product Backlog | Sprint Backlog |
|---|-----------------|----------------|
| Qué contiene | **Todo** lo que el producto podría necesitar (HU-01 a HU-23) | Solo las HU que el equipo se compromete a terminar **en ese sprint**, partidas en tareas |
| Quién lo decide | Product Owner (prioriza) | Development Team (elige cuánto cabe) en la Sprint Planning |
| Vida | Vive todo el proyecto, cambia siempre | Se cierra al terminar el sprint |
| Dónde está en GitHub | Columna **Backlog** del tablero + issues sin milestone o con milestone futuro | Issues con el **milestone del sprint** (`APF1-APF2 - Desarrollo base`, `APF3 - Automatizacion y Cloud`) en columnas Pendiente → En progreso → En revisión → Finalizada |
| Ejemplo real | HU-20 Paginación (#17) sigue en el Product Backlog | Sprint 3: #19, #20, #21, #22, #16, #23, #25, #29 |

---

## 4. Sprints

| Sprint | Fechas | Avance | Objetivo (Sprint Goal) | HU comprometidas | Pts comp. / hechos | Versión |
|--------|--------|--------|------------------------|------------------|--------------------|---------|
| Sprint 1 | 23-ago → 15-sep | APF1 | "Tener el núcleo de libros y usuarios funcionando con errores controlados" | HU-01, 02, 03, 04 (+HU-20 que no entró) | 22 / 19 | v0.1.0 |
| Sprint 2 | 13-oct → 22-oct | APF2 | "Cubrir el negocio completo (categorías, préstamos) sobre PostgreSQL con interfaz web" | HU-05 a HU-10 | 30 / 30 | v0.2.0, v0.3.0 (+parches 0.3.1, 0.3.2) |
| Sprint 3 | 18-nov → 19-nov | APF3 | "Automatizar: CI, Docker, CD y entrega lista para desplegar" | HU-11 a HU-15 (+bugs #23 #25 #29) | 20 / 20 | v0.4.0 |
| Sprint 4 | 20-nov → 10-dic | Final | "Sistema en la nube con API documentada y sustentación preparada" | HU-16 a HU-19 | 13 / 13 (al cerrar) | v0.5.0 |

Gráficos (en `docs/img/`): `burndown.png` (burndown del Product Backlog) y `velocidad.png` (comprometido vs. completado por sprint).

![Burndown](img/burndown.png)
![Velocidad](img/velocidad.png)

### Sprint Backlog detallado — Sprint 4 (actual)

| Tarea | HU | Responsable | Estado |
|-------|----|-------------|--------|
| Agregar springdoc-openapi y `OpenApiConfig` | HU-16 | Fernando R. | Hecho |
| Etiquetar controladores por módulo (`@Tag`) | HU-16 | Fernando R. | Hecho |
| Manejar JSON mal formado e id inválido (400) | HU-17 | Jairo | Hecho |
| `ApiRestTest` (7 pruebas) y smoke test del CI | HU-16/17 | Jairo | Hecho |
| Aplicar Blueprint en Render y cargar el esquema | HU-18 | Fernando L. | Hecho |
| Verificar CD (imagen en GHCR) tras el merge del PR #32 | HU-18 | Fernando L. | Hecho |
| Informe técnico, guía de despliegue, PPT | HU-19 | Los 3 | Hecho |
| Tag `v0.5.0` y Release | HU-18 | Jairo | Pendiente |

---

## 5. Eventos Scrum (cómo los aplicamos)

| Evento | Cuándo | Qué hicimos | Evidencia |
|--------|--------|-------------|-----------|
| Sprint Planning | Inicio de cada avance | Elegir HU del Product Backlog, crear issues con milestone, responsable, prioridad y etiqueta | Milestones e issues #3–#18 (Sprint 1-2), #19–#29 (Sprint 3) |
| Daily Scrum | 15 min, por WhatsApp/Discord | ¿Qué hice? ¿Qué haré? ¿Qué me bloquea? | Columna **Bloqueada** del tablero |
| Sprint Review | Al cierre (APF1, APF2, APF3) | Demo al docente, tag y Release | Tags `v0.1.0` … `v0.4.0`, Releases |
| Sprint Retrospective | Después de la review | Qué mejorar | Ver tabla siguiente |

**Retrospectivas (acciones de mejora).**

| Sprint | Problema detectado | Acción |
|--------|--------------------|--------|
| 1 | Commits sin convención ("controller", "union de carpeta") y conflictos en README | Se creó `CONTRIBUTING.md` con Conventional Commits y nombres de rama |
| 2 | Merges directos a `main` sin revisión | Protección de `main`: PR obligatorio con checks del CI |
| 3 | El CD fallaba si no había plataforma conectada (#29) | CD en etapas y despliegue condicionado a `RENDER_ENABLED` |

---

## 6. Seguimiento del progreso y pendientes (pregunta 3)

1. **Tablero GitHub Projects** con columnas Backlog → Pendiente → En progreso → En revisión → Bloqueada → Finalizada (reglas en `CONTRIBUTING.md` §7).
2. **Milestones** por avance: `APF1-APF2 - Desarrollo base` (11/11 cerrados) y `APF3 - Automatizacion y Cloud` (14 cerrados, 4 abiertos: #12, #14, #15, #17). El % de avance del milestone es el indicador de progreso.
3. **Etiquetas**: tipo (`enhancement`, `bug`, `documentation`, `test`, `ci-cd`, `docker`, `cloud`, `seguridad`) y prioridad (`prioridad: alta/media/baja`).
4. **Trazabilidad**: issue → rama con su número (`fix/25-permiso-mvnw`) → commit → PR con `Closes #25` → el issue se cierra solo al mergear.
5. **Burndown** y **velocidad** (gráficos de la sección 4) para ver si el ritmo alcanza.
6. **CHANGELOG** y **Releases**: lo terminado en cada versión.

---

## 7. Definition of Done

Una HU está **Hecha** cuando:

- [ ] El código está en `main` mediante un PR aprobado por otro integrante.
- [ ] El CI pasó (secretos, build, pruebas, Docker + smoke test).
- [ ] Tiene pruebas si cambia reglas de negocio.
- [ ] Si toca la BD, se actualizó `database/01_schema.sql`.
- [ ] Si toca la API, aparece correctamente en Swagger.
- [ ] README/CHANGELOG actualizados.
- [ ] El issue está cerrado y la tarjeta en **Finalizada**.

---

## 8. Enlaces del proyecto

| Recurso | Enlace |
|---------|--------|
| Aplicación en la nube | https://sistema-biblioteca-no8k.onrender.com |
| Swagger UI | https://sistema-biblioteca-no8k.onrender.com/swagger-ui.html |
| Especificación OpenAPI | https://sistema-biblioteca-no8k.onrender.com/v3/api-docs |
| Salud / versión desplegada | https://sistema-biblioteca-no8k.onrender.com/actuator/health · https://sistema-biblioteca-no8k.onrender.com/actuator/info |
| Repositorio | https://github.com/fernadolizarragameza2903/SistemaDeBiblioteca |
| Issues | https://github.com/fernadolizarragameza2903/SistemaDeBiblioteca/issues?q=is%3Aissue |
| Pull Requests | https://github.com/fernadolizarragameza2903/SistemaDeBiblioteca/pulls?q=is%3Apr |
| Milestones | https://github.com/fernadolizarragameza2903/SistemaDeBiblioteca/milestones?state=closed |
| Actions (CI/CD) | https://github.com/fernadolizarragameza2903/SistemaDeBiblioteca/actions |
| Releases y tags | https://github.com/fernadolizarragameza2903/SistemaDeBiblioteca/tags |
