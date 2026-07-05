# Implementation Plan: Cotización y Confirmación de Impresión Antes de Imprimir

**Branch**: `001-cotizacion-impresion` | **Date**: 2026-07-05 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `specs/001-cotizacion-impresion/spec.md`

## Summary

La feature permite a la Propietaria calcular y **mostrar el precio de un trabajo de
impresión antes de ejecutarlo**, y confirmar o cancelar en un solo paso, evitando gastar
papel y tinta en trabajos que el cliente no paga. Enfoque técnico: servicio Spring Boot
en Arquitectura Limpia, API-First (contrato OpenAPI → openapi-generator), con casos de
uso para configurar tarifas, contar páginas sin imprimir (PDF/imagen automático, manual
como alternativa siempre disponible), cotizar (estado COTIZADA sin consumo) y
confirmar/cancelar. El precio se congela en la cotización para no ser retroactivo a
cambios de tarifa. La impresión real se aísla tras un puerto de salida invocado **solo**
al confirmar.

## Technical Context

**Language/Version**: Java 21 (toolchain Gradle)

**Primary Dependencies**: Spring Boot 4.1.0 (webmvc, data-jpa), openapi-generator 7.12
(generador `spring`, interfaceOnly), Jakarta Validation, Lombok, Apache PDFBox (conteo de
páginas de PDF — dependencia nueva)

**Storage**: H2 (desarrollo y pruebas) vía Spring Data JPA. Esquema y datos precargados
declarativos bajo `src/main/resources/db/` (`schema.sql` + `data.sql` con las tarifas por
defecto), inicializados por Spring Boot SQL init (ver research.md D9)

**Testing**: JUnit 5 + AssertJ (Given-When-Then), slices de Spring Boot Test (web y JPA)
sobre H2, pruebas funcionales de extremo a extremo sobre la API; JaCoCo para cobertura

**Target Platform**: Servicio JVM (API REST), un solo backend

**Project Type**: web-service (proyecto único)

**Performance Goals**: Cotización interactiva; obtener el precio en < 30 s por trabajo
(SC-003). Sin cargas de alto rendimiento (papelería de bajo volumen)

**Constraints**: NO consumir papel/tinta antes de confirmar (FR-006); confirmar/cancelar
en un solo paso (FR-007); precio de cotización confirmada inmutable (FR-011)

**Scale/Scope**: Un punto de venta (una papelería), volumen bajo; 2 tipos de impresión;
~6 endpoints; 2 entidades persistidas (Tarifa, Cotizacion)

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principio | Cumplimiento en este plan | Estado |
|-----------|---------------------------|--------|
| I. Arquitectura Limpia | Capas `domain` / `application` (puertos in/out) / `infrastructure` / `config`; dominio sin Spring/JPA; entidades JPA y DTOs no cruzan al dominio (mappers en frontera) | ✅ |
| II. BDD (unit/integración/funcional) | Pruebas Given-When-Then en 3 niveles; cada FR con al menos un escenario; Red-Green-Refactor | ✅ |
| III. SOLID / YAGNI / DRY | Un caso de uso por acción (SRP); conteo tras puerto extensible (OCP); ofimática automática diferida por YAGNI; cálculo de precio en única fuente (DRY) | ✅ |
| IV. API-First OpenAPI | Contrato en `contracts/` → se integra en `src/main/resources/openapi/bazar-papeleria.yaml`; interfaces/DTOs generados por openapi-generator; controladores implementan interfaces generadas | ✅ |
| V. Cobertura JaCoCo (clase > 80%, global ≥ 80%) | Config JaCoCo ya presente; código generado (api/model) excluido; dominio y casos de uso altamente testeables | ✅ |

**Resultado**: PASS. Sin violaciones → *Complexity Tracking* vacío.

## Project Structure

### Documentation (this feature)

```text
specs/001-cotizacion-impresion/
├── plan.md              # Este archivo (/speckit-plan)
├── research.md          # Fase 0 — decisiones técnicas
├── data-model.md        # Fase 1 — entidades y reglas
├── quickstart.md        # Fase 1 — guía de validación E2E
├── contracts/
│   └── cotizacion-impresion.yaml   # Fase 1 — contrato OpenAPI de la feature
├── checklists/
│   └── requirements.md  # Checklist de calidad de la spec
└── tasks.md             # Fase 2 (/speckit-tasks — NO creado por /speckit-plan)
```

### Source Code (repository root)

```text
src/main/java/org/ups/bazarpapeleriaservice/
├── domain/                         # Entidades y reglas de negocio (sin frameworks)
│   ├── model/                      # TipoImpresion, EstadoCotizacion, OrigenConteo,
│   │                               #   Tarifa, Cotizacion, Dinero (BigDecimal)
│   └── exception/                  # TarifaInvalidaException, TarifaNoConfiguradaException,
│                                   #   PaginasInvalidasException, TransicionInvalidaException
├── application/
│   ├── port/in/                    # Casos de uso (interfaces): ConfigurarTarifa,
│   │                               #   ConsultarTarifas, ContarPaginas, CrearCotizacion,
│   │                               #   ConfirmarCotizacion, CancelarCotizacion, ObtenerCotizacion
│   ├── port/out/                   # TarifaRepositoryPort, CotizacionRepositoryPort,
│   │                               #   ContadorPaginasPort, ImpresoraPort
│   └── service/                    # Implementaciones de los casos de uso
├── infrastructure/
│   ├── web/                        # Controladores (implementan interfaces generadas) + mappers DTO↔dominio
│   ├── persistence/                # Entidades JPA, repositorios Spring Data, adaptadores de puertos
│   ├── counting/                   # Adaptador ContadorPaginasPort (PDFBox + imagen)
│   └── printing/                   # Adaptador ImpresoraPort (mínimo v1)
└── config/                         # Configuración de beans/wiring

src/main/resources/
├── openapi/bazar-papeleria.yaml    # Contrato (se le integran paths/schemas de la feature)
├── db/                             # Inicialización de base de datos (research.md D9)
│   ├── schema.sql                  #   DDL de las tablas tarifa y cotizacion
│   └── data.sql                    #   Datos precargados: tarifas por defecto (b/n y color)
└── application.yaml                # Cablea spring.sql.init.* y ddl-auto para cargar db/

src/test/java/org/ups/bazarpapeleriaservice/
├── domain/                         # Unitarias del dominio (reglas de negocio)
├── application/                    # Unitarias de casos de uso (con dobles de puertos)
└── infrastructure/                 # Integración (web slice, JPA slice) y funcionales E2E
```

**Structure Decision**: Proyecto único web-service en Arquitectura Limpia (Principio I).
Se reutiliza la estructura y el pipeline de generación/JaCoCo ya presentes en
`build.gradle`. Los paquetes `api`/`model` generados por openapi-generator permanecen
excluidos de la medición de cobertura, como ya está configurado. La base de datos se
inicializa de forma declarativa con `src/main/resources/db/schema.sql` (DDL) y
`db/data.sql` (tarifas por defecto precargadas), lo que además permite probar US1 sin
depender de la API de configuración de tarifas de US2 (research.md D9).

## Complexity Tracking

> No aplica. La verificación de la Constitución no arrojó violaciones; no se introducen
> desviaciones que requieran justificación.

## Phase 0: Outline & Research

Completada. Ver [research.md](./research.md). Decisiones clave: estructura por capas (D1),
diseño de endpoints y separación cálculo/ejecución (D2), conteo PDF+imagen automático con
fallback manual y PDFBox como dependencia nueva (D3), dinero con `BigDecimal` (D4),
instantánea de tarifa para no-retroactividad (D5), puerto de impresora invocado solo al
confirmar (D6), persistencia JPA/H2 (D7), estrategia BDD + JaCoCo (D8) y base de datos
con esquema y datos precargados en `resources/db` (D9). Sin `NEEDS CLARIFICATION` pendientes.

## Phase 1: Design & Contracts

Completada:
- [data-model.md](./data-model.md): entidades `Tarifa` y `Cotizacion`, enums, reglas de
  validación y transiciones de estado (COTIZADA → CONFIRMADA/CANCELADA).
- [contracts/cotizacion-impresion.yaml](./contracts/cotizacion-impresion.yaml): contrato
  OpenAPI 3.0.3 con recursos `tarifas`, `documentos/conteo` y `cotizaciones`
  (`/confirmacion`, `/cancelacion`).
- [quickstart.md](./quickstart.md): 8 escenarios de validación E2E mapeados a FR/SC.
- Contexto del agente: `CLAUDE.md` referencia este plan (marcadores SPECKIT).

## Phase 2: Next Step

`/speckit-tasks` generará `tasks.md` con tareas ordenadas por dependencia siguiendo las
puertas de calidad de la Constitución: (1) integrar el contrato y regenerar la API,
(2) pruebas BDD unitarias/integración/funcionales, (3) implementación por capas de adentro
hacia afuera (dominio → casos de uso → adaptadores), (4) verificación de cobertura JaCoCo.
