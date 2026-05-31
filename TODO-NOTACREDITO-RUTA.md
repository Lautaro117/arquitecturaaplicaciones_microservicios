# Hoja de ruta — notacredito-service (sin tocar código aún)

## Objetivo del proceso
1) Verificar que el microservicio **nota de crédito** cumple el contrato del parcial (rutas, códigos HTTP, JSON, JWT y headers de trazabilidad) **vía `api-gateway`**.
2) Luego refactorizar hacia **arquitectura hexagonal** en fases, manteniendo el contrato y haciendo que los tests oficiales sigan pasando.

> Supuesto: vos te encargás de levantar los servicios sin Docker y de ejecutar comandos puntuales en tu terminal. Yo solo prepararé el plan y los puntos de verificación.

---

## Lista de chequeo base (antes de probar)
**A. Servicios a levantar** (según enunciado):
- eureka-server (8761)
- config-server (8888) *si hace falta* para alinearse con el resto (opcional si `notacredito-service` no lo usa)
- auth-service (8083)
- notacredito-service (8087)
- api-gateway (8080)

**B. Variables / credenciales**:
- Login JWT:
  - `admin` / `admin123`
- Variables anti-copia:
  - `EXAM_STUDENT_ID` (si no existe, tests usan marcador por defecto)

**C. Contrato HTTP** (vía gateway):
- Base: `/api/notas-credito/**`
- JSON: `{ id, numero, motivo }`
- POST: 201 y devuelve `id` generado por H2
- GET/list/obtener/PUT/DELETE: códigos y comportamiento exactos según enunciado

---

## Fase 1 — Prueba funcional “negocio” (prioridad alta)
### 1.1 Levantar ecosistema + confirmar conectividad básica
**Vos ejecutás** en tu terminal la secuencia de levantamiento automática (sin Docker) y confirmás:
- `api-gateway` responde en `http://localhost:8080`
- `eureka-server` responde en `http://localhost:8761`
- `auth-service` responde en `http://localhost:8083`
- `notacredito-service` responde indirectamente por gateway

**Punto de verificación:** que el gateway enrute `Path=/api/notas-credito/**` hacia `lb://notacredito-service`.

### 1.2 Obtener JWT desde el gateway (requisito de tests)
**Vos corrés** en tu terminal (o con `requests.http` si existe en el repo) un login:
- `POST http://localhost:8080/auth/login`
- Body según el contrato del `auth-service` (normalmente `{"username":"admin","password":"admin123"}`)

**Punto de verificación:** recibir un JSON con el token.

### 1.3 Smoke test CRUD vía gateway (sin tests del parcial todavía)
**Vos corrés** llamadas HTTP autenticadas al gateway usando el `Authorization: Bearer <token>`.

Secuencia mínima:
1. `POST /api/notas-credito`
   - Body: `{ "numero": "NC-1", "motivo": "test" }`
   - Esperado: `201` + JSON con `id`, `numero`, `motivo`.
2. `GET /api/notas-credito`
   - Esperado: `200` + array (contiene al menos 1).
3. `GET /api/notas-credito/{id}`
   - Esperado: `200`.
4. `PUT /api/notas-credito/{id}`
   - Esperado: `200` + actualización.
5. `DELETE /api/notas-credito/{id}`
   - Esperado: `204`.
6. `GET /api/notas-credito/{id}`
   - Esperado: `404`.

**Punto de verificación:** codes HTTP y estructura JSON coinciden estrictamente con enunciado.

### 1.4 Ejecutar tests oficiales (solo para confirmar baseline)
En este punto, todavía no tocamos código.

**Vos corrés**:
- `mvn -pl exam-notacredito-integration-tests verify`

**Resultado esperado:** baseline verde. Si falla, se documenta el/los fallos (sin refactorizar todavía).

---

## Fase 2 — Refactor hexagonal (manteniendo contrato)
> Después del baseline. Cada subfase debe terminar con tests pasando.

### 2.1 Revisión de arquitectura actual vs hexagonal objetivo
Yo preparo una lista de:
- dependencias actuales de `controller/service/repository/model`
- puntos donde se mezclan reglas de negocio y adaptadores
- mapeos DTO ↔ entidad
- manejo de excepciones (404) y validaciones (400)

**Punto de verificación:** identificar exactamente qué hay que mover sin cambiar API.

### 2.2 Plan de refactor incremental (sin cambios funcionales)
- Subfase A: **Port de salida (persistencia)**
  - Crear `application/port/out/*`.
  - Adaptador persistencia mueve el `JpaRepository`.
  - `NotaCreditoService`/usecase depende del port.

- Subfase B: **Port de entrada (casos de uso)**
  - Crear `application/port/in/*`.
  - Mover lógica de negocio a `application/usecase/*`.
  - Controller solo mappea request/response y llama al port.

- Subfase C: **Limpieza**
  - Ajustar paquetes y nombres a estilo del repo (`inventory-service`).
  - Asegurar que el contrato HTTP no cambia.

**En cada subfase:**
- `mvn -pl exam-notacredito-integration-tests verify`

### 2.3 Criterio de “hecho” para cada commit
- No se rompe contrato: rutas/códigos/JSON/JWT.
- Tests del módulo pasan.

---

## Fase 3 — Checklist final
Al terminar refactor:
- estructura hexagonal existe (domain opcional si lo decidís más adelante)
- no quedan reglas en controller
- persistencia vive en infraestructura
- baseline e2e pasa

---

## Entregables de mi lado (antes de tocar código)
1) Este plan (ya generado).
2) Una breve matriz “fallas de baseline → dónde mirar” si los tests fallan.
3) Un plan hexagonal más detallado (nombres de ports/clases concretas) cuando tengamos el baseline.

