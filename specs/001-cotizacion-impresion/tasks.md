---
description: "Task list for Cotización y Confirmación de Impresión Antes de Imprimir"
---

# Tasks: Cotización y Confirmación de Impresión Antes de Imprimir

**Input**: Design documents from `specs/001-cotizacion-impresion/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/cotizacion-impresion.yaml

**Tests**: INCLUIDOS y OBLIGATORIOS. La Constitución (Principio II — BDD no negociable)
exige pruebas Given-When-Then en tres niveles (unitarias, integración, funcionales) y
cobertura JaCoCo (clase > 80%, global ≥ 80%, Principio V).

**Organization**: Tareas agrupadas por historia de usuario para implementación y prueba
independientes. Arquitectura Limpia (Principio I): dominio → aplicación → infraestructura.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Puede correr en paralelo (archivos distintos, sin dependencias pendientes)
- **[Story]**: Historia de usuario a la que pertenece (US1, US2, US3)

## Path Conventions

- Código: `src/main/java/org/ups/bazarpapeleriaservice/`
- Pruebas: `src/test/java/org/ups/bazarpapeleriaservice/`
- Contrato OpenAPI: `src/main/resources/openapi/bazar-papeleria.yaml`
- Base de datos (esquema + seed): `src/main/resources/db/` (research.md D9)
- API/model generados (excluidos de cobertura): `build/generated/...api`, `...model`

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Contrato API-First integrado, código generado y estructura de paquetes lista.

- [X] T001 [P] Añadir la dependencia `org.apache.pdfbox:pdfbox` (conteo de PDF, decisión D3) a `build.gradle`
- [X] T002 Integrar paths y schemas de `specs/001-cotizacion-impresion/contracts/cotizacion-impresion.yaml` (recursos `tarifas`, `documentos/conteo`, `cotizaciones`, y schemas TipoImpresion/EstadoCotizacion/OrigenConteo/Tarifa/TarifaRequest/ConteoPaginas/Cotizacion/CotizacionRequest) en `src/main/resources/openapi/bazar-papeleria.yaml`
- [X] T003 Regenerar la capa de API y compilar: `./gradlew openApiGenerate compileJava`; verificar interfaces generadas (`TarifasApi`, `DocumentosApi`, `CotizacionesApi`) y modelos bajo `build/generated`
- [X] T004 [P] Crear el esqueleto de paquetes de Arquitectura Limpia bajo `src/main/java/org/ups/bazarpapeleriaservice/`: `domain/model`, `domain/exception`, `application/port/in`, `application/port/out`, `application/service`, `infrastructure/web`, `infrastructure/persistence`, `infrastructure/counting`, `infrastructure/printing`, `config`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Modelo de dominio, puertos, persistencia compartida e inicialización de la base de datos que TODAS las historias necesitan.

**⚠️ CRITICAL**: Ninguna historia puede completarse hasta terminar esta fase.

- [X] T005 [P] Crear enums `TipoImpresion`, `EstadoCotizacion`, `OrigenConteo` en `domain/model/`
- [X] T006 [P] Crear excepciones de dominio (`TarifaInvalidaException`, `TarifaNoConfiguradaException`, `PaginasInvalidasException`, `TransicionInvalidaException`, `CotizacionNoEncontradaException`) en `domain/exception/`
- [X] T007 [P] Crear modelo de dominio `Tarifa` en `domain/model/Tarifa.java` con regla `valorPorHoja > 0` (BigDecimal) — depende de T005/T006
- [X] T008 [P] Crear modelo de dominio `Cotizacion` en `domain/model/Cotizacion.java`: `numeroPaginas > 0`, `total = numeroPaginas × valorPorHojaAplicado`, instantánea de tarifa, transiciones `confirmar()`/`cancelar()` y estados terminales — depende de T005/T006
- [X] T009 [P] Prueba unitaria BDD del dominio `Tarifa` en `test/.../domain/TarifaTest.java` (valor 0/negativo rechazado)
- [X] T010 [P] Prueba unitaria BDD del dominio `Cotizacion` en `test/.../domain/CotizacionTest.java` (cálculo de total, 1 hoja color > 0, transiciones válidas, reconfirmar/recancelar falla)
- [X] T011 [P] Definir puertos de salida `TarifaRepositoryPort`, `CotizacionRepositoryPort`, `ContadorPaginasPort`, `ImpresoraPort` en `application/port/out/`
- [X] T012 [P] Crear el esquema de base de datos en `src/main/resources/db/schema.sql` (DDL de las tablas `tarifa` y `cotizacion`, research.md D9)
- [X] T013 [P] Crear los datos precargados en `src/main/resources/db/data.sql` (tarifas por defecto: `BLANCO_NEGRO=100`, `COLOR=500`)
- [X] T014 Configurar la inicialización SQL en `src/main/resources/application.yaml` (`spring.sql.init.mode=always`, `schema-locations=classpath:db/schema.sql`, `data-locations=classpath:db/data.sql`, `spring.jpa.hibernate.ddl-auto=none` y datasource H2) — depende de T012/T013
- [X] T015 Crear persistencia de `Tarifa` (compartida por US1 lectura y US2 escritura): entidad JPA `TarifaJpaEntity`, `TarifaSpringRepository`, adaptador `TarifaRepositoryAdapter` y mapper en `infrastructure/persistence/` — depende de T007/T011/T012
- [X] T016 Crear manejador global de excepciones (`@RestControllerAdvice`) que mapea excepciones de dominio al DTO `Error` generado (400/404/409) en `infrastructure/web/GlobalExceptionHandler.java` — depende de T003/T006
- [X] T017 Prueba de integración de arranque en `test/.../infrastructure/persistence/DbSeedIT.java`: al iniciar el contexto, `schema.sql`/`data.sql` cargan y existen las tarifas por defecto `BLANCO_NEGRO` y `COLOR` (verifica D9) — depende de T014/T015

**Checkpoint**: Dominio, persistencia de tarifas y base de datos precargada listos; las historias pueden comenzar.

---

## Phase 3: User Story 1 - Cotizar y confirmar/cancelar antes de imprimir (Priority: P1) 🎯 MVP

**Goal**: Calcular y mostrar el precio ANTES de imprimir y confirmar/cancelar en un solo paso, sin consumir insumo hasta confirmar.

**Independent Test**: Con las tarifas precargadas (`db/data.sql`), crear una cotización por conteo manual verifica el total mostrado sin imprimir; cancelar no imprime ni consume; confirmar imprime exactamente una vez. No requiere la API de US2.

### Tests for User Story 1 ⚠️ (escribir primero; deben FALLAR antes de implementar)

- [X] T018 [P] [US1] Prueba unitaria `CrearCotizacionService` en `test/.../application/CrearCotizacionServiceTest.java` (BDD: total = páginas × tarifa; sin tarifa → `TarifaNoConfiguradaException`; páginas ≤ 0 → `PaginasInvalidasException`; estado `COTIZADA`; `ImpresoraPort` NO invocado)
- [X] T019 [P] [US1] Prueba unitaria `ConfirmarCotizacionService` en `test/.../application/ConfirmarCotizacionServiceTest.java` (→ `CONFIRMADA`; `ImpresoraPort` invocado exactamente una vez; reconfirmar → `TransicionInvalidaException`)
- [X] T020 [P] [US1] Prueba unitaria `CancelarCotizacionService` en `test/.../application/CancelarCotizacionServiceTest.java` (→ `CANCELADA`; `ImpresoraPort` nunca invocado; recancelar → error)
- [X] T021 [P] [US1] Prueba de integración (web slice) `CotizacionesController` en `test/.../infrastructure/web/CotizacionesControllerIT.java` (POST `/cotizaciones` 201/400/409; `/confirmacion` 200/404/409; `/cancelacion` 200/404/409)
- [X] T022 [P] [US1] Prueba funcional E2E en `test/.../infrastructure/CotizacionFlujoE2ETest.java` (quickstart escenarios 2, 3, 4, 5, 8; usa tarifas precargadas)

### Implementation for User Story 1

- [X] T023 [P] [US1] Caso de uso `CrearCotizacion` (interfaz en `application/port/in/`) + `CrearCotizacionService` en `application/service/` (lee `TarifaRepositoryPort` vigente, calcula total, persiste vía `CotizacionRepositoryPort` en estado `COTIZADA`; FR-013/FR-014)
- [X] T024 [P] [US1] Caso de uso `ConfirmarCotizacion` (port/in) + `ConfirmarCotizacionService` (transición y `ImpresoraPort` una vez)
- [X] T025 [P] [US1] Caso de uso `CancelarCotizacion` (port/in) + `CancelarCotizacionService`
- [X] T026 [P] [US1] Caso de uso `ObtenerCotizacion` (port/in) + `ObtenerCotizacionService`
- [X] T027 [US1] Persistencia de `Cotizacion`: entidad JPA `CotizacionJpaEntity`, `CotizacionSpringRepository`, adaptador `CotizacionRepositoryAdapter` y mapper en `infrastructure/persistence/` — depende de T008/T011/T012
- [X] T028 [US1] Adaptador `ImpresoraPort` mínimo (registro de ejecución) en `infrastructure/printing/ImpresoraAdapter.java`
- [X] T029 [US1] `CotizacionesController` implementando la interfaz generada `CotizacionesApi` + mappers DTO↔dominio en `infrastructure/web/` — depende de T003/T023–T026

**Checkpoint**: US1 funcional y testeable de forma independiente (MVP).

---

## Phase 4: User Story 2 - Configurar tarifas por tipo de impresión (Priority: P2)

**Goal**: La Propietaria configura la tarifa por hoja de cada tipo; las cotizaciones siguientes usan el valor vigente de inmediato, sin afectar cotizaciones confirmadas.

**Independent Test**: Cambiar una tarifa precargada y verificar reflejo inmediato en la siguiente cotización y no-retroactividad en una previa.

### Tests for User Story 2 ⚠️ (escribir primero; deben FALLAR antes de implementar)

- [X] T030 [P] [US2] Prueba unitaria `ConfigurarTarifaService` en `test/.../application/ConfigurarTarifaServiceTest.java` (valor ≤ 0 → `TarifaInvalidaException`; upsert de la tarifa vigente por tipo)
- [X] T031 [P] [US2] Prueba unitaria `ConsultarTarifasService` en `test/.../application/ConsultarTarifasServiceTest.java`
- [X] T032 [P] [US2] Prueba de integración (web slice) `TarifasController` en `test/.../infrastructure/web/TarifasControllerIT.java` (PUT `/tarifas/{tipo}` 200/400; GET `/tarifas` 200 con las tarifas precargadas)
- [X] T033 [P] [US2] Prueba funcional E2E en `test/.../infrastructure/TarifaFlujoE2ETest.java` (quickstart escenarios 1 y 7: reflejo inmediato SC-004 y no-retroactividad FR-011)

### Implementation for User Story 2

- [X] T034 [P] [US2] Caso de uso `ConfigurarTarifa` (port/in) + `ConfigurarTarifaService` en `application/service/` (usa `TarifaRepositoryPort`)
- [X] T035 [P] [US2] Caso de uso `ConsultarTarifas` (port/in) + `ConsultarTarifasService`
- [X] T036 [US2] `TarifasController` implementando la interfaz generada `TarifasApi` (PUT/GET) + mappers en `infrastructure/web/` — depende de T003/T034/T035

**Checkpoint**: US1 y US2 funcionan de forma independiente.

---

## Phase 5: User Story 3 - Conteo automático de páginas sin imprimir (Priority: P3)

**Goal**: Contar páginas de documentos digitales (PDF/imagen) sin imprimir, con entrada manual siempre disponible como alternativa para formatos no soportados o documentos físicos.

**Independent Test**: Subir un PDF de páginas conocidas devuelve el conteo sin imprimir; un formato no soportado responde 422 indicando usar entrada manual.

### Tests for User Story 3 ⚠️ (escribir primero; deben FALLAR antes de implementar)

- [X] T037 [P] [US3] Añadir fixtures de prueba (PDF pequeño de N páginas e imagen) bajo `src/test/resources/documentos/`
- [X] T038 [P] [US3] Prueba unitaria `ContarPaginasService` en `test/.../application/ContarPaginasServiceTest.java` (PDF → N; imagen → 1; formato no soportado → excepción de "usar manual")
- [X] T039 [P] [US3] Prueba de integración `ContadorPaginasAdapter` en `test/.../infrastructure/counting/ContadorPaginasAdapterIT.java` (cuenta el PDF/imagen fixture sin imprimir)
- [X] T040 [P] [US3] Prueba funcional E2E en `test/.../infrastructure/ConteoPaginasE2ETest.java` (quickstart escenario 6: 200 con `origenConteo=AUTOMATICO`; 422 en no soportado)

### Implementation for User Story 3

- [X] T041 [P] [US3] Caso de uso `ContarPaginas` (port/in) + `ContarPaginasService` en `application/service/` (usa `ContadorPaginasPort`)
- [X] T042 [US3] Adaptador `ContadorPaginasPort` en `infrastructure/counting/ContadorPaginasAdapter.java` (PDFBox para PDF; imagen = 1; formato no soportado → excepción mapeada a 422)
- [X] T043 [US3] `DocumentosController` implementando la interfaz generada `DocumentosApi` (`POST /documentos/conteo` multipart) + mapper en `infrastructure/web/` — depende de T003/T041

**Checkpoint**: Las tres historias son funcionales de forma independiente.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Puertas de calidad de la Constitución y validación final.

- [X] T044 Ejecutar `./gradlew clean check` y garantizar que `jacocoTestCoverageVerification` pasa (clase > 80%, global ≥ 80%); añadir pruebas unitarias faltantes si algún umbral no se cumple
- [X] T045 [P] Ejecutar la validación de `quickstart.md` (8 escenarios) contra el servicio en ejecución (tarifas ya precargadas)
- [X] T046 [P] Revisar cumplimiento de SOLID/YAGNI/DRY y la Regla de Dependencia (sin imports de Spring/JPA en `domain/` ni `application/`)
- [X] T047 [P] Actualizar documentación (endpoints nuevos y datos precargados) en `README.md` (follow-up de la Constitución)

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Sin dependencias. T002→T003 (contrato antes de generar). T001 habilita el compilado con PDFBox.
- **Foundational (Phase 2)**: Depende de Setup. BLOQUEA todas las historias. T007/T008 tras T005/T006; T014 tras T012/T013; T015 tras T007/T011/T012; T016 tras T003/T006; T017 tras T014/T015.
- **User Stories (Phase 3–5)**: Dependen de Foundational. Pueden ir en paralelo o en orden de prioridad P1→P2→P3.
- **Polish (Phase 6)**: Depende de las historias deseadas completas.

### User Story Dependencies

- **US1 (P1)**: Tras Foundational. Usa las tarifas **precargadas** (`db/data.sql`), independiente de la API de US2.
- **US2 (P2)**: Tras Foundational. Independiente; comparte la persistencia de `Tarifa` (T015) y opera sobre las tarifas precargadas.
- **US3 (P3)**: Tras Foundational. Totalmente independiente (conteo).

### Within Each User Story

- Las pruebas (BDD) se escriben primero y deben FALLAR antes de implementar.
- Dominio → puertos → casos de uso (servicios) → adaptadores (persistencia/impresión/conteo) → controladores.

### Parallel Opportunities

- Setup: T001 y T004 en paralelo.
- Foundational: T005–T013 en paralelo (archivos distintos, incluidos `schema.sql` y `data.sql`); T014–T017 tras sus dependencias.
- Dentro de cada historia, las pruebas marcadas [P] corren juntas; los casos de uso [P] (archivos distintos) también.
- Con equipo: US1, US2 y US3 en paralelo tras Foundational.

---

## Parallel Example: User Story 1

```bash
# Pruebas de US1 juntas (deben fallar antes de implementar):
Task: "Prueba unitaria CrearCotizacionService en test/.../application/CrearCotizacionServiceTest.java"
Task: "Prueba unitaria ConfirmarCotizacionService en test/.../application/ConfirmarCotizacionServiceTest.java"
Task: "Prueba unitaria CancelarCotizacionService en test/.../application/CancelarCotizacionServiceTest.java"
Task: "Prueba de integración CotizacionesController en test/.../infrastructure/web/CotizacionesControllerIT.java"

# Casos de uso de US1 juntos (archivos distintos):
Task: "CrearCotizacion (port/in) + CrearCotizacionService"
Task: "ConfirmarCotizacion (port/in) + ConfirmarCotizacionService"
Task: "CancelarCotizacion (port/in) + CancelarCotizacionService"
Task: "ObtenerCotizacion (port/in) + ObtenerCotizacionService"
```

---

## Implementation Strategy

### MVP First (User Story 1)

1. Completar Phase 1 (Setup) y Phase 2 (Foundational), incluida la base de datos precargada.
2. Completar Phase 3 (US1): cotizar, mostrar precio, confirmar/cancelar sin consumo previo.
3. **DETENERSE y VALIDAR**: probar US1 de forma independiente (tarifas ya precargadas por `db/data.sql`).
4. Demostrar el MVP: se muestra el precio antes de imprimir y se evita el gasto en cancelaciones.

### Incremental Delivery

1. Setup + Foundational → base lista (con esquema y tarifas precargadas).
2. US1 → probar → demo (MVP).
3. US2 → configurar tarifas reales → probar → demo.
4. US3 → conteo automático → probar → demo.
5. Cada historia agrega valor sin romper las anteriores.

---

## Notes

- [P] = archivos distintos, sin dependencias pendientes.
- Todas las tareas siguen el formato de checklist con ID, etiqueta de historia (en fases de historia) y ruta de archivo.
- Verificar que las pruebas fallan antes de implementar (Red-Green-Refactor, Principio II).
- La puerta de cobertura JaCoCo (Principio V) es obligatoria antes de integrar (T044).
- No introducir dependencias de framework en `domain/` ni `application/` (Principio I).
- Datos precargados (research.md D9): solo tarifas por defecto; no se precargan cotizaciones.
