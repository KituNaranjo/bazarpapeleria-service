# Data Model: Cotización y Confirmación de Impresión

**Feature**: `001-cotizacion-impresion` | **Fecha**: 2026-07-05

Modelo del **dominio** (independiente de framework). Las entidades JPA de la capa de
infraestructura son un reflejo de estas y se traducen con mappers en la frontera
(Principio I). Deriva de las entidades clave y requisitos de `spec.md`.

## Enumeraciones

### TipoImpresion
Clasifica el trabajo y determina qué tarifa aplica.
- `BLANCO_NEGRO`
- `COLOR`

### EstadoCotizacion
Estado del ciclo de vida de una cotización.
- `COTIZADA` — precio calculado y mostrado; **sin** impresión ni consumo.
- `CONFIRMADA` — cliente aceptó; impresión ejecutada; precio congelado.
- `CANCELADA` — cliente desistió; sin impresión ni consumo.

### OrigenConteo
De dónde proviene el número de páginas.
- `AUTOMATICO` — contado por el sistema desde un archivo digital (PDF/imagen).
- `MANUAL` — ingresado por la Propietaria (documento físico o formato no soportado).

## Entidades

### Tarifa
Precio por hoja vigente para un tipo de impresión. Configurable por la Propietaria.

| Campo         | Tipo         | Reglas                                             |
|---------------|--------------|----------------------------------------------------|
| `tipo`        | TipoImpresion| Identidad (una tarifa vigente por tipo). Requerido.|
| `valorPorHoja`| BigDecimal   | **> 0** (estrictamente mayor que cero). Requerido. |

- **Reglas de negocio**:
  - `valorPorHoja` debe ser mayor que cero (rechaza 0 y negativos).
  - Existe a lo sumo **una** tarifa vigente por `tipo` (FR-003).
- **Origen**: FR-003, FR-004, FR-010; Key Entity "Tarifa de impresión".

### Cotizacion
Cálculo del precio de un trabajo previo a la impresión.

| Campo                 | Tipo            | Reglas                                                        |
|-----------------------|-----------------|--------------------------------------------------------------|
| `id`                  | Long            | Identidad. Generado al crear.                                |
| `numeroPaginas`       | int             | **Entero > 0** (FR-014).                                      |
| `tipoImpresion`       | TipoImpresion   | Requerido.                                                    |
| `valorPorHojaAplicado`| BigDecimal      | Instantánea de la tarifa vigente al crear (FR-011). > 0.      |
| `total`               | BigDecimal      | `numeroPaginas × valorPorHojaAplicado` (FR-004, FR-012).      |
| `estado`              | EstadoCotizacion| Inicia en `COTIZADA`.                                         |
| `origenConteo`        | OrigenConteo    | `AUTOMATICO` o `MANUAL`.                                      |
| `creadaEn`            | Instant         | Marca temporal de creación.                                  |

- **Reglas de negocio**:
  - Al crear: `estado = COTIZADA`; NO se invoca impresión ni se consume insumo (FR-006).
  - `total` se calcula en el dominio; nunca lo provee el cliente.
  - `total > 0` siempre que `numeroPaginas ≥ 1` y `valorPorHojaAplicado > 0` (FR-012):
    un trabajo pequeño costoso (1 hoja a color) refleja su costo real.
  - Crear una cotización para un `tipo` sin tarifa vigente **falla** (FR-013).
- **Origen**: FR-004, FR-005, FR-006, FR-011, FR-012, FR-014; Key Entity "Cotización".

### Documento (objeto de valor, en la frontera de aplicación)
Material a cotizar. No requiere persistencia propia en v1; su conteo alimenta la cotización.

| Campo          | Tipo         | Reglas                                          |
|----------------|--------------|-------------------------------------------------|
| `formato`      | texto        | PDF, imagen, ofimática o físico.                |
| `numeroPaginas`| int          | Resultado del conteo (auto) o entrada (manual). |
| `origenConteo` | OrigenConteo | AUTOMATICO / MANUAL.                            |

- **Origen**: FR-001, FR-002; Key Entity "Documento a imprimir".

## Transiciones de estado (Cotizacion)

```text
             crear(numeroPaginas, tipo)
                       │
                       ▼
                   ┌────────┐   confirmar()   ┌────────────┐
   (sin insumo) →  │COTIZADA│ ──────────────▶ │ CONFIRMADA │  → imprime (una vez)
                   └────────┘                 └────────────┘
                       │
                       │ cancelar()
                       ▼
                  ┌──────────┐
                  │ CANCELADA│  → nunca imprime, nunca consume
                  └──────────┘
```

- Desde `COTIZADA`: se permite `confirmar()` o `cancelar()`.
- `CONFIRMADA` y `CANCELADA` son **terminales**: no admiten nuevas transiciones
  (reconfirmar/recancelar es un error de estado).
- `confirmar()` invoca `ImpresoraPort` **exactamente una vez** (FR-009); `cancelar()`
  no lo invoca nunca (FR-008).

## Persistencia y datos precargados (seed)

El esquema y los datos iniciales se definen de forma declarativa bajo
`src/main/resources/db/` (ver research.md D9), no en código de aplicación:

- **`db/schema.sql`** — DDL de las tablas que reflejan las entidades:
  - `tarifa(tipo PK, valor_por_hoja)` — una fila por tipo (identidad = `tipo`).
  - `cotizacion(id PK, numero_paginas, tipo_impresion, valor_por_hoja_aplicado, total,
    estado, origen_conteo, creada_en)`.
- **`db/data.sql`** — datos precargados. Tarifas vigentes por defecto (habilitan que US1
  se pruebe sin la API de US2):

  | tipo          | valor_por_hoja |
  |---------------|----------------|
  | BLANCO_NEGRO  | 100            |
  | COLOR         | 500            |

  > Los valores son un punto de partida configurable; la Propietaria los ajusta con US2
  > (`PUT /tarifas/{tipo}`). No se precargan cotizaciones.

Las entidades JPA de infraestructura mapean estas tablas; el dominio permanece sin
anotaciones de framework (Principio I), traduciéndose con mappers en la frontera.

## Relación con requisitos

| Requisito | Elemento del modelo |
|-----------|---------------------|
| FR-001/002| Documento.numeroPaginas + OrigenConteo |
| FR-003/010| Tarifa (una vigente por tipo, editable) |
| FR-004/012| Cotizacion.total = numeroPaginas × valorPorHojaAplicado |
| FR-006/008| Estado COTIZADA/CANCELADA nunca invoca impresión |
| FR-009    | confirmar() invoca ImpresoraPort una vez |
| FR-011    | valorPorHojaAplicado congelado en la cotización |
| FR-013    | Crear cotización sin tarifa vigente falla |
| FR-014    | numeroPaginas entero > 0 |
