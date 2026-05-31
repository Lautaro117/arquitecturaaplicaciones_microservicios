# Guía: migrar `notacredito-service` de N capas a arquitectura hexagonal

Esta guía describe **paso a paso** cómo refactorizar el microservicio desde la estructura actual (presentación → servicio → repositorio → modelo) hacia **ports & adapters (hexagonal)**, **sin** cambiar el contrato HTTP exigido por el parcial: rutas, códigos de estado, JSON y seguridad (JWT) deben mantenerse mientras se reorganiza el código.

---

## 1. Objetivo y reglas

| Objetivo | Detalle |
|----------|---------|
| **Qué se busca** | Núcleo de dominio estable, dependencias hacia adentro, testear casos de uso sin levantar HTTP ni H2. |
| **Qué no cambia (salvo acuerdo explícito)** | `spring.application.name`, `server.port` (8087), `application.yml` de Eureka y JWT, endpoints bajo `/api/notas-credito/**` y pruebas en `exam-notacredito-integration-tests`. |
| **Regla de dependencias** | `infrastructure` (adaptadores) → `application` + `domain`. El `domain` **no** importa Spring Web, Spring Data JPA ni clases de adaptadores. |

---

## 2. Punto de partida (estado actual)

Paquetes bajo `com.uade.microservicios.notacredito`:

- `NotaCreditoServiceApplication` — arranque.
- `controller/NotaCreditoController` — HTTP.
- `service/NotaCreditoService` — lógica y `@Transactional` que usa el repositorio.
- `repository/NotaCreditoRepository` — `JpaRepository`.
- `model/NotaCredito`, `NotaCreditoRequest` — entidad JPA y DTO de validación.
- `config/SecurityConfig` — seguridad (resource server JWT).

Flujo: **Controller → Service → JpaRepository → entidad JPA**.

---

## 3. Estructura de destino (hexagonal, alineable al ecosistema)

Conviene alinear nombres con otros servicios del repo que ya usen hexagonal (por ejemplo `inventory-service`). Un esquema habitual:

```text
com.uade.microservicios.notacredito/
├── NotaCreditoServiceApplication.java
├── domain/                          # (opcional al inicio) núcleo sin frameworks
│   └── model/                       # entidad de dominio, excepciones de dominio
├── application/                     # capa de aplicación
│   ├── port/
│   │   ├── in/                      # puertos de entrada (driving): casos de uso
│   │   └── out/                     # puertos de salida (driven), p. ej. persistencia
│   └── usecase/                     # implementaciones de port/in que usan port/out
└── infrastructure/
    ├── config/                      # SecurityConfig, ensamblaje de beans, mapeadores
    ├── adapter/in/web/              # @RestController → llama a port/in
    └── adapter/out/persistence/     # JPA: entidad, Spring Data repo, implementación de port/out
```

El **paquete `model/` actual** se reparte: DTOs HTTP pueden quedarse cerca del controlador; la entidad JPA vive en el **adaptador de persistencia**; el dominio puro, en `domain` si se decide separar modelo de negocio y modelo de base de datos.

---

## 4. Fases (orden recomendado)

Cada fase debería terminar en un commit con **misma conducta de API** (probar a mano o con `mvn -pl exam-notacredito-integration-tests verify` con el ecosistema levantado).

### Fase 0 — Asegurar referencia

1. Documentar o ejecutar la batería de integración vía gateway para tener **baseline** verde.
2. Opcional: añadir pruebas unitarias mínimas al `NotaCreditoService` actual antes de mover clases, para no romper lógica al extraer ports.

**Criterio de hecho:** se conoce el comportamiento actual y, si aplica, hay tests de respaldo.

---

### Fase 1 — Port de salida (persistencia)

1. Crear `application/port/out/NotaCreditoPersistencePort` (nombre acorde al criterio del equipo) con operaciones que hoy delega el servicio: guardar, buscar por id, listar, borrar, y comprobar existencia si la necesitáis.
2. Mover o duplicar la entidad anotada con JPA a `infrastructure/adapter/out/persistence/` (por ejemplo `NotaCreditoJpaEntity` o mantener nombre si solo existe ahí).
3. Un `*PersistenceAdapter` **implementa** el port: internamente usa `JpaRepository` o `EntityManager` y mapea entre entidad JPA y un modelo usado por la aplicación (puede ser el mismo POJO de dominio en una primera iteración).
4. Cambiar `NotaCreditoService` para depender del **port** inyectado, no del repositorio Spring Data en la capa de aplicación.
5. Eliminar o reducir el paquete `repository/` de la raíz, dejando el repositorio Spring Data **solo** en el adaptador de persistencia.

**Criterio de hecho:** compila, CRUD y códigos HTTP iguales; el servicio ya no conoce `JpaRepository` directamente.

---

### Fase 2 — Puertos de entrada (casos de uso)

1. Definir interfaces en `application/port/in/`, por ejemplo `CrearNotaCreditoUseCase`, `ListarNotasCreditoUseCase`, etc., o un único `NotaCreditoInputPort` con varios métodos, según convenio del proyecto.
2. Mover la lógica de `NotaCreditoService` a clases `*UseCase` o `*Service` bajo `application/usecase/` que **implementen** `port/in` e inyecten solo `port/out`.
3. El controlador pasa a depender de `port/in`, no del antiguo servicio de capa “service/” al nivel raíz.
4. Renombrar o eliminar el paquete `service/` antiguo una vez reemplazado.

**Criterio de hecho:** el `RestController` no contiene reglas de negocio; solo mapea HTTP ↔ DTO y llama a un caso de uso.

---

### Fase 3 — Dominio explícito (opcional pero recomendable)

1. Introducir en `domain/model` una `NotaCredito` (u objeto equivalente) **sin** anotaciones JPA, que represente el agregado en el lenguaje del negocio.
2. El adaptador de persistencia mapea `NotaCreditoJpaEntity` ↔ `NotaCredito` de dominio.
3. Mover o definir excepciones (por ejemplo “no encontrado”) en dominio o aplicación, y traducirlas a `404` en el adaptador web.

**Criterio de hecho:** las reglas y el modelo conceptual no dependen de la tabla ni de JPA.

---

### Fase 4 — Limpieza y consistencia

1. Ubicar `NotaCreditoRequest` (validación) en el adaptador web o en un subpaquete de `in/web` / DTOs; evitar que el dominio dependa de anotaciones de validación de API si se busca un núcleo delgado.
2. Revisar `@Transactional`: conviene un solo criterio (p. ej. en los casos de uso o en el adaptador de persistencia).
3. Ajustar el escaneo de componentes: `@SpringBootApplication` con `scanBasePackages = "com.uade.microservicios.notacredito"` y componentes bajo `infrastructure` y `application`.
4. Actualizar nombres de clases y paquetes para que coincidan con el estilo de `inventory-service` u otros módulos hexagonales del monorepo.

**Criterio de hecho:** estructura de carpetas alineada y sin paquetes huérfanos de la N capas antigua.

---

### Fase 5 — Pruebas

1. **Unit tests** de casos de uso con `port/out` mockeado (Mockito, etc.).
2. **@DataJpaTest** o prueba de integración del adaptador de persistencia contra H2 in-memory, si el equipo lo estandariza.
3. Mantener **verificación e2e** vía `exam-notacredito-integration-tests` con gateway y JWT.

**Criterio de hecho:** regresión cubierta en los niveles acordados por el equipo.

---

## 5. Checklist rápida

- [ ] `domain` (si existe) sin imports de `org.springframework.web`, `jakarta.persistence` ni repositorios concretos.
- [ ] `application` depende de interfaces de `port/in` y `port/out`, no de implementaciones.
- [ ] Toda implementación de base de datos está bajo `infrastructure/.../persistence` e implementa un `port/out`.
- [ ] Los `@RestController` solo hablan con `port/in` o fachadas equivalentes.
- [ ] Misma API externa y misma configuración de seguridad que antes del refactor.
- [ ] `README` o documentación de equipo actualizada con el mapa de paquetes final.

---

## 6. Riesgos a vigilar

- **Duplicar DTOs demasiado pronto:** en la Fase 1 basta con port de persistencia; el modelo de dominio puro puede esperar a la Fase 3.
- **Mappers en todos lados:** fijar convención (mapeo en el adaptador de salida y en el de entrada web).
- **Doble entidad con el mismo nombre:** al extraer JPA, renombrar la entidad de persistencia si convive con un modelo de dominio con el mismo concepto, para no confundir en revisiones de código.

---

## 7. Referencias breves

- **Alistair Cockburn** — *Hexagonal architecture (ports and adapters)*: el dominio en el centro; los lados conectan mediante puertos.
- **Monorepo:** comparar con `inventory-service` (`domain/`, `application/`, `infrastructure/`) como referencia de estilo de carpetas y nombres.

Con estas fases el cambio se puede abordar **incrementalmente** y con commits revisables, sin congelar el desarrollo de nuevas reglas de negocio en paralelo, siempre que se mantenga el contrato hacia el gateway y las pruebas oficiales.
