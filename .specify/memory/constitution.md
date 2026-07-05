<!--
Sync Impact Report
==================
Version change: (template inicial) → 1.0.0
Bump rationale: Ratificación inicial. Se reemplazan todos los placeholders del
template por principios concretos. Al ser la primera versión con contenido, se
adopta 1.0.0 (MAJOR de partida) en lugar de un incremento sobre una versión previa.

Principios definidos (5):
  - I. Arquitectura Limpia (Clean Architecture)
  - II. Desarrollo Guiado por Comportamiento (BDD) — Pruebas Unitarias, de Integración y Funcionales
  - III. Buenas Prácticas de Ingeniería (SOLID, YAGNI, DRY)
  - IV. API First con Contrato OpenAPI
  - V. Cobertura Verificable con JaCoCo (Clase > 80%, Global >= 80%)

Secciones añadidas:
  - Restricciones Tecnológicas y de Arquitectura (SECTION_2)
  - Flujo de Trabajo y Puertas de Calidad (SECTION_3)
  - Governance

Plantillas revisadas:
  ✅ .specify/templates/plan-template.md — el "Constitution Check" referencia estos principios de forma genérica; sin edición obligatoria.
  ✅ .specify/templates/spec-template.md — compatible; los criterios de éxito soportan métricas de cobertura.
  ✅ .specify/templates/tasks-template.md — compatible; las fases soportan tareas de contrato/integración/BDD y JaCoCo.
  ⚠ README.md — no existe aún; documentar principios al crearlo (follow-up).

TODOs diferidos: ninguno. RATIFICATION_DATE fijada a la fecha de creación del repositorio.
-->

# Bazar Papelería Service Constitution

## Core Principles

### I. Arquitectura Limpia (Clean Architecture)

El proyecto DEBE estructurarse según la Arquitectura Limpia de Robert C. Martin,
organizada en capas concéntricas: **Entities (Dominio)**, **Use Cases (Aplicación)**,
**Interface Adapters (Adaptadores)** e **Infrastructure/Frameworks**.

Reglas no negociables:

- La **Regla de Dependencia** DEBE respetarse siempre: las dependencias del código
  fuente apuntan únicamente hacia adentro. El dominio NO conoce a la aplicación, la
  aplicación NO conoce a los adaptadores, y ninguna capa interna importa Spring, JPA,
  Jackson u otro framework de la capa externa.
- Las **entidades y reglas de negocio** DEBEN ser independientes de frameworks, de la
  base de datos, de la UI y de mecanismos de entrega (HTTP). Han de poder probarse sin
  levantar el contenedor de Spring ni la base de datos.
- La comunicación entre capas DEBE cruzarse mediante **interfaces (puertos)** definidas
  por la capa interna e implementadas por la externa (inversión de dependencias). El
  acceso a datos externos se expresa como puertos de salida; los controladores web son
  adaptadores de entrada.
- Los objetos de framework (entidades JPA, DTOs de request/response) NO DEBEN filtrarse
  al dominio; se traducen en la frontera mediante mappers.

**Rationale**: Aislar la lógica de negocio de los detalles hace el sistema testeable,
mantenible y resistente a cambios de tecnología, que es el objetivo académico y de
ingeniería de este servicio.

### II. Desarrollo Guiado por Comportamiento (BDD) — NO NEGOCIABLE

Todo comportamiento DEBE especificarse y verificarse con pruebas escritas en estilo
**BDD (Given-When-Then)**, cubriendo tres niveles:

- **Pruebas unitarias**: reglas de negocio y casos de uso de forma aislada, con dobles
  de prueba (mocks/stubs) para los puertos. NO acceden a base de datos ni a red.
- **Pruebas de integración**: colaboración entre componentes y adaptadores reales
  (repositorios JPA, capa web) usando el contexto de Spring y una base de datos de
  prueba (H2).
- **Pruebas funcionales**: escenarios de extremo a extremo sobre la API pública que
  validan flujos completos de usuario contra el contrato.

Reglas:

- Cada escenario DEBE expresar explícitamente **Given / When / Then** (en el nombre del
  test, comentarios o mediante un framework BDD como JUnit 5 + AssertJ o Cucumber).
- Toda funcionalidad nueva o corrección de defecto DEBE incluir al menos una prueba que
  falle antes del cambio y pase después (Red-Green-Refactor).
- La suite completa DEBE ejecutarse en verde antes de integrar (merge). Un build con
  pruebas rojas NO se integra.

**Rationale**: BDD expresa los requisitos como comportamiento observable y verificable,
alineando código, pruebas y expectativas del negocio, y previene regresiones.

### III. Buenas Prácticas de Ingeniería (SOLID, YAGNI, DRY)

El código DEBE adherirse a los siguientes principios:

- **SOLID**: responsabilidad única por clase; abierto/cerrado para extensión; sustitución
  de Liskov en jerarquías; interfaces segregadas y cohesivas; e inversión de dependencias
  (coherente con el Principio I).
- **YAGNI**: NO se implementa funcionalidad, abstracción o configuración que no responda a
  un requisito actual y demostrable. La complejidad especulativa se rechaza.
- **DRY**: el conocimiento y las reglas NO se duplican; la lógica repetida se factoriza en
  una única fuente de verdad (respetando siempre las fronteras de capa del Principio I).

Reglas:

- Toda violación deliberada de estos principios DEBE justificarse por escrito (en el PR o
  en la sección *Complexity Tracking* del plan).
- Las revisiones de código DEBEN verificar explícitamente el cumplimiento de SOLID, YAGNI
  y DRY antes de aprobar.

**Rationale**: Estas prácticas mantienen el código simple, cohesionado y con bajo
acoplamiento, reduciendo el costo de cambio y el riesgo de defectos.

### IV. API First con Contrato OpenAPI

Toda API DEBE diseñarse **contrato primero (API First)**:

- Antes de implementar un endpoint DEBE existir y aprobarse su especificación **OpenAPI
  3.x** versionada en el repositorio (por ejemplo, `src/main/resources/openapi/*.yaml`),
  que actúa como fuente única de verdad del contrato.
- El código de la capa de API (interfaces de controladores, modelos/DTOs) DEBE generarse a
  partir del contrato usando **openapi-generator**; NO se escriben a mano las firmas que la
  herramienta puede generar. La generación DEBE estar integrada en el build de Gradle.
- Cualquier cambio de comportamiento de la API DEBE reflejarse primero en el contrato
  OpenAPI y luego regenerarse el código; el contrato y la implementación NO pueden divergir.
- Los cambios incompatibles del contrato DEBEN versionarse siguiendo SemVer de la API.

**Rationale**: El diseño contrato-primero garantiza APIs consistentes, documentadas y
verificables, habilita el desarrollo paralelo cliente/servidor y evita la deriva entre
documentación e implementación.

### V. Cobertura Verificable con JaCoCo

La calidad de las pruebas DEBE medirse y hacerse cumplir automáticamente con **JaCoCo**:

- **Cobertura por clase DEBE ser > 80%** (estrictamente mayor que 80%).
- **Cobertura global DEBE ser >= 80%**.
- El reporte de cobertura DEBE generarse con JaCoCo en cada build (`jacocoTestReport`) y las
  reglas de verificación (`jacocoTestCoverageVerification`) DEBEN estar configuradas para
  **fallar el build** si no se cumplen los umbrales anteriores.
- Los umbrales NO se relajan para aprobar código. Las exclusiones (p. ej., DTOs generados,
  clases de configuración triviales) DEBEN ser explícitas, mínimas y justificadas.

**Rationale**: Umbrales de cobertura verificados de forma automática convierten la
disciplina de pruebas en una puerta objetiva y no opcional, protegiendo la calidad del
servicio de forma continua.

## Restricciones Tecnológicas y de Arquitectura

- **Plataforma**: Java 21, Spring Boot, construido con Gradle. Persistencia con Spring
  Data JPA; base de datos H2 para desarrollo y pruebas.
- **Organización del código** DEBE reflejar las capas de la Arquitectura Limpia (Principio
  I), por ejemplo paquetes `domain`, `application` (use cases + puertos), `infrastructure`
  (adaptadores JPA/web) y `config`.
- **Contratos OpenAPI** DEBEN residir bajo control de versiones y ser el insumo de
  openapi-generator (Principio IV).
- **Herramientas de prueba**: JUnit 5 y AssertJ como base; se admite Cucumber u otro
  framework BDD para escenarios funcionales. JaCoCo es la herramienta obligatoria de
  cobertura (Principio V).
- Lombok se permite para reducir código repetitivo, sin ocultar lógica de negocio ni violar
  las fronteras de capa.

## Flujo de Trabajo y Puertas de Calidad

Todo cambio DEBE superar, en orden, las siguientes puertas antes de integrarse:

1. **Contrato**: la especificación OpenAPI está actualizada y el código de API se ha
   regenerado con openapi-generator (Principio IV).
2. **Pruebas BDD**: existen pruebas unitarias, de integración y funcionales pertinentes en
   estilo Given-When-Then y todas pasan (Principio II).
3. **Cobertura**: `jacocoTestCoverageVerification` pasa con clase > 80% y global >= 80%
   (Principio V).
4. **Revisión**: la revisión de código verifica el cumplimiento de Arquitectura Limpia
   (Principio I) y de SOLID/YAGNI/DRY (Principio III); las desviaciones se justifican.

Un build que falle cualquiera de estas puertas NO se integra a la rama principal.

## Governance

- Esta Constitución **prevalece** sobre cualquier otra práctica o convención del proyecto.
  En caso de conflicto, gana la Constitución.
- **Enmiendas**: toda modificación DEBE proponerse por escrito, documentar su motivación e
  impacto, ser aprobada por el responsable del proyecto y acompañarse de un plan de
  migración cuando aplique. Al aprobarse, DEBE actualizarse este documento y propagarse a
  las plantillas dependientes (`plan-template.md`, `spec-template.md`, `tasks-template.md`).
- **Versionado (SemVer)**: MAJOR para cambios incompatibles o eliminación/redefinición de
  principios; MINOR para nuevos principios o guía materialmente ampliada; PATCH para
  aclaraciones y correcciones no semánticas.
- **Cumplimiento**: todo PR y toda revisión DEBEN verificar la conformidad con estos
  principios. La complejidad no justificada se rechaza. Las verificaciones automatizadas
  (pruebas BDD, JaCoCo, generación OpenAPI) son la primera línea de cumplimiento.

**Version**: 1.0.0 | **Ratified**: 2026-07-05 | **Last Amended**: 2026-07-05
