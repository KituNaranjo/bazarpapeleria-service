# Research: Cotización y Confirmación de Impresión Antes de Imprimir

**Feature**: `001-cotizacion-impresion` | **Fecha**: 2026-07-05

Este documento consolida las decisiones técnicas. La pila (Java 21, Spring Boot,
Gradle, JPA/H2, openapi-generator, JaCoCo) está fijada por la Constitución y el
`build.gradle` existente, por lo que la mayoría de "unknowns" se resuelven por
alineación con el proyecto, no por elección abierta.

## D1 — Estructura por capas (Arquitectura Limpia)

- **Decisión**: Organizar el código en `domain` (entidades + reglas), `application`
  (casos de uso + puertos in/out), `infrastructure` (adaptadores web, persistencia,
  conteo, impresión) y `config`.
- **Rationale**: Principio I de la Constitución (Regla de Dependencia hacia adentro).
  El dominio debe probarse sin Spring ni base de datos.
- **Alternativas**: Estructura por features "package-by-feature" con capas planas —
  rechazada por diluir la Regla de Dependencia en un servicio pequeño donde la
  separación por capas ya es suficiente y explícita.

## D2 — Contrato API-First y endpoints

- **Decisión**: Definir el contrato OpenAPI **antes** de implementar. Recursos:
  - `PUT /tarifas/{tipo}` y `GET /tarifas` — configurar/consultar tarifas.
  - `POST /documentos/conteo` (multipart) — contar páginas de un archivo sin imprimir.
  - `POST /cotizaciones` — crear cotización (estado COTIZADA) mostrando el total,
    aceptando conteo automático (referencia) o **manual** (`numeroPaginas` directo).
  - `POST /cotizaciones/{id}/confirmacion` — confirmar → ejecuta impresión.
  - `POST /cotizaciones/{id}/cancelacion` — cancelar → no imprime, no consume.
- **Rationale**: Principio IV. El "solo paso" para confirmar/cancelar (FR-007) se
  modela como una acción explícita sobre una cotización ya calculada; crear la
  cotización no imprime ni consume (FR-006), separando cálculo de ejecución.
- **Alternativas**:
  - *Un único endpoint que cotiza e imprime con una bandera* — rechazado: mezcla
    cálculo y ejecución, dificulta garantizar "no consumo antes de confirmar" (FR-006)
    y complica las pruebas del estado COTIZADA.
  - *Confirmar por `PATCH` del estado* — válido, pero endpoints de acción
    (`/confirmacion`, `/cancelacion`) expresan la intención de negocio con más claridad.

## D3 — Conteo de páginas sin imprimir

- **Decisión**: Conteo **automático** para **PDF** (Apache PDFBox) e **imágenes**
  (1 página por archivo de imagen). Para archivos de **ofimática** y formatos no
  soportados, el sistema ofrece la **entrada manual** (FR-002), que es la alternativa
  siempre disponible. La entrada manual también cubre documentos físicos (copias).
- **Rationale**: Contar páginas de ofimática (`.docx/.xlsx/.pptx`) de forma exacta sin
  imprimir requiere renderizar el documento (p. ej., LibreOffice headless), lo que
  añade una dependencia pesada y frágil. Por YAGNI (Principio III) y dado que la spec
  ya garantiza el fallback manual para formatos no soportados (Edge Cases), v1 cubre
  PDF e imagen automáticamente y deja ofimática al conteo manual. El puerto de conteo
  queda abierto para añadir un adaptador de ofimática en el futuro sin tocar el dominio.
- **Dependencia nueva**: `org.apache.pdfbox:pdfbox` (conteo de páginas de PDF).
- **Alternativas**:
  - *LibreOffice headless / JODConverter* — rechazado en v1 por peso operativo y
    dependencia externa del sistema.
  - *Asumir 1 página para todo lo no-PDF* — rechazado: produciría cotizaciones
    incorrectas; el fallback manual es más honesto y seguro.

## D4 — Modelo de precio y dinero

- **Decisión**: `total = numeroPaginas × valorPorHoja`, con `valorPorHoja` y `total`
  representados con `BigDecimal` (moneda USD, con precisión de centavos: p. ej.
  0.10 y 0.25 por hoja). El precio depende **solo** de páginas y tipo (Assumptions de la spec).
- **Rationale**: `BigDecimal` evita errores de coma flotante en dinero. El modelo
  simple respeta el alcance (sin tamaño de papel, dúplex ni descuentos).
- **Alternativas**: `double` — rechazado por imprecisión monetaria.

## D5 — Instantánea de tarifa en la cotización (no retroactividad)

- **Decisión**: Al crear la cotización se **copia** el `valorPorHojaAplicado` vigente.
  Cambiar la tarifa después NO altera cotizaciones ya creadas/confirmadas (FR-010, FR-011).
- **Rationale**: El cliente aceptó un precio concreto; debe preservarse. Las nuevas
  cotizaciones leen la tarifa vigente y reflejan el cambio de inmediato.
- **Alternativas**: Recalcular siempre desde la tarifa actual — rechazado: viola FR-011.

## D6 — Ejecución de impresión y "no consumo" antes de confirmar

- **Decisión**: Definir un puerto de salida `ImpresoraPort`. La impresión real se
  invoca **solo** en `ConfirmarCotizacion`. El estado COTIZADA/CANCELADA nunca llama
  al puerto. Un adaptador de impresión mínimo (registro/stub) satisface v1, ya que el
  driver físico está fuera del alcance (Assumptions).
- **Rationale**: Garantiza FR-006/FR-008 de forma verificable: se puede probar con un
  doble del puerto que confirmar invoca impresión exactamente una vez y cancelar nunca.
- **Alternativas**: Imprimir dentro del cálculo — rechazado, viola FR-006.

## D7 — Persistencia

- **Decisión**: `Tarifa` y `Cotizacion` se persisten vía Spring Data JPA sobre H2.
  Adaptadores JPA implementan los puertos de salida del dominio; las entidades JPA no
  cruzan al dominio (mappers en la frontera).
- **Rationale**: Principios I y del `build.gradle` (H2 + Data JPA). Persistir la
  cotización permite conservar el precio confirmado (FR-011) y consultar su estado.
- **Alternativas**: Mantener cotizaciones solo en memoria — rechazado: no conserva el
  precio confirmado ni permite el flujo de dos pasos con un identificador estable.

## D8 — Pruebas BDD y cobertura

- **Decisión**: Unitarias del dominio y casos de uso con dobles (JUnit 5 + AssertJ,
  Given-When-Then); integración de adaptadores JPA y web con slices de Spring y H2;
  funcionales de extremo a extremo sobre la API. JaCoCo con clase > 80% y global >= 80%.
- **Rationale**: Principios II y V (no negociables).
- **Alternativas**: Solo pruebas unitarias — rechazado por la Constitución.

## D9 — Base de datos con esquema y datos precargados en `resources`

- **Decisión**: Colocar los scripts SQL de inicialización en un paquete `db` dentro de
  `src/main/resources`:
  - `src/main/resources/db/schema.sql` — define el esquema (tablas `tarifa` y
    `cotizacion`) como fuente explícita del DDL.
  - `src/main/resources/db/data.sql` — **datos precargados (seed)**: las tarifas
    vigentes iniciales `BLANCO_NEGRO` y `COLOR` con un valor por hoja por defecto.
  - Se cablea en `application.yaml` con `spring.sql.init.mode=always`,
    `spring.sql.init.schema-locations=classpath:db/schema.sql` y
    `spring.sql.init.data-locations=classpath:db/data.sql`. Con JPA sobre H2 se usa
    `spring.jpa.hibernate.ddl-auto=none` (el esquema lo provee `schema.sql`) o, si se
    deja que Hibernate genere el DDL, `spring.jpa.defer-datasource-initialization=true`
    para que `data.sql` se ejecute después de crear las tablas.
- **Rationale**: El usuario pidió explícitamente tener en `resources` un `db` con
  esquemas y datos precargados. Además, precargar las tarifas por defecto hace que **US1
  (cotizar) sea independientemente testeable sin depender de la API de US2** (ya existe
  una "tarifa preexistente", como anticipa la spec en "Why this priority" de US1). El
  esquema explícito documenta el modelo relacional y estabiliza las pruebas de integración.
- **Alternativas**:
  - *Solo `ddl-auto=update` sin seed* — rechazado: no cumple el pedido de datos
    precargados y deja a US1 sin tarifa de arranque.
  - *Sembrar datos vía un `CommandLineRunner`/`@PostConstruct` en código* — rechazado:
    mezcla datos de arranque con lógica de aplicación y es menos declarativo que `data.sql`;
    viola la separación de responsabilidades para un dato puramente de infraestructura.
  - *Ubicar los scripts en la raíz de `resources`* (`schema.sql`/`data.sql`) — válido por
    convención de Spring Boot, pero se prefiere el subpaquete `db/` por el pedido explícito
    y para agrupar los artefactos de base de datos.
- **Nota de alcance**: Los datos precargados se limitan a las **tarifas** por defecto. NO
  se precargan cotizaciones (se crean en tiempo de ejecución) ni datos fuera del alcance.
