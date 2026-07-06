# Quickstart: Cotización y Confirmación de Impresión Antes de Imprimir

**Feature**: `001-cotizacion-impresion` | **Fecha**: 2026-07-05

Guía de validación de extremo a extremo. Demuestra que el precio se muestra **antes**
de imprimir, que confirmar imprime y cancelar no, y que las tarifas configuradas se
reflejan de inmediato. Los detalles de campos están en
[data-model.md](./data-model.md) y [contracts/cotizacion-impresion.yaml](./contracts/cotizacion-impresion.yaml).

## Prerrequisitos

- JDK 21 (Gradle lo resuelve por toolchain si no está instalado).
- Puerto por defecto de Spring Boot (`8080`). Base de la API: `/api/v1`.
- **Datos precargados**: al arrancar, `src/main/resources/db/schema.sql` crea el esquema y
  `db/data.sql` precarga las tarifas por defecto (`BLANCO_NEGRO=100`, `COLOR=500`). Por
  eso puedes cotizar (escenarios 2–5) **sin configurar tarifas antes**; el paso 1 solo es
  necesario para cambiarlas.

## Build y arranque

```bash
# Regenera la capa de API desde el contrato OpenAPI, compila y corre pruebas + cobertura
./gradlew clean check

# Arranca el servicio
./gradlew bootRun
```

`check` ejecuta pruebas BDD (unitarias, integración, funcionales) y
`jacocoTestCoverageVerification` (clase > 80%, global >= 80%). El build falla si no se
cumplen los umbrales.

## Escenarios de validación

### 1. Configurar tarifas (US2 / FR-003, FR-010)

```bash
curl -X PUT http://localhost:8080/api/v1/tarifas/BLANCO_NEGRO \
  -H 'Content-Type: application/json' -d '{"valorPorHoja": 100}'

curl -X PUT http://localhost:8080/api/v1/tarifas/COLOR \
  -H 'Content-Type: application/json' -d '{"valorPorHoja": 500}'
```

**Esperado**: `200 OK` con la tarifa vigente. Un valor `0` o negativo devuelve `400`.

### 2. Cotizar con conteo manual y ver el precio antes de imprimir (US1 / FR-004, FR-005, FR-014)

```bash
curl -X POST http://localhost:8080/api/v1/cotizaciones \
  -H 'Content-Type: application/json' \
  -d '{"numeroPaginas": 10, "tipoImpresion": "BLANCO_NEGRO", "origenConteo": "MANUAL"}'
```

**Esperado**: `201 Created`, `estado: "COTIZADA"`, `total: 1.00` (10 × 0.10). No se ha
impreso ni consumido insumo. `numeroPaginas: 0` devuelve `400`.

### 3. Trabajo pequeño costoso: 1 hoja a color (US1 / FR-012, SC-007)

```bash
curl -X POST http://localhost:8080/api/v1/cotizaciones \
  -H 'Content-Type: application/json' \
  -d '{"numeroPaginas": 1, "tipoImpresion": "COLOR", "origenConteo": "MANUAL"}'
```

**Esperado**: `total: 0.25` (> 0). El costo real se refleja; no se redondea a cero.

### 4. Confirmar → imprime (US1 / FR-007, FR-009)

```bash
curl -X POST http://localhost:8080/api/v1/cotizaciones/1/confirmacion
```

**Esperado**: `200 OK`, `estado: "CONFIRMADA"`. La impresión se ejecuta una vez con el
precio congelado. Confirmar de nuevo devuelve `409` (estado terminal).

### 5. Cancelar → NO imprime, NO consume (US1 / FR-006, FR-008, SC-002)

```bash
# Crear otra cotización y cancelarla
curl -X POST http://localhost:8080/api/v1/cotizaciones \
  -H 'Content-Type: application/json' \
  -d '{"numeroPaginas": 5, "tipoImpresion": "COLOR", "origenConteo": "MANUAL"}'

curl -X POST http://localhost:8080/api/v1/cotizaciones/2/cancelacion
```

**Esperado**: `200 OK`, `estado: "CANCELADA"`. No se ejecuta impresión ni se consume
insumo. Confirmar una cotización cancelada devuelve `409`.

### 6. Conteo automático sin imprimir (US3 / FR-001)

```bash
curl -X POST http://localhost:8080/api/v1/documentos/conteo \
  -F 'archivo=@documento.pdf'
```

**Esperado**: `200 OK`, `{ "numeroPaginas": <N>, "origenConteo": "AUTOMATICO" }`, sin
imprimir. Un formato de ofimática/no soportado devuelve `422`, señal de usar entrada
manual (FR-002).

### 7. No retroactividad de tarifas (US2 / FR-011)

1. Crea una cotización COLOR (guarda su `total`).
2. Cambia la tarifa COLOR con `PUT /tarifas/COLOR`.
3. Consulta la cotización previa con `GET /cotizaciones/{id}`: su `total` y
   `valorPorHojaAplicado` **no cambian**.
4. Una **nueva** cotización COLOR usa la nueva tarifa de inmediato.

### 8. Cotizar sin tarifa configurada (Edge Case / FR-013)

Con la carga por defecto (`db/data.sql`) ambos tipos tienen tarifa vigente, por lo que
este caso se valida a nivel de prueba con la tabla `tarifa` vacía para el tipo: `POST
/cotizaciones` devuelve `409`, indicando configurar la tarifa primero. (Cubierto por las
pruebas unitarias/integración de `CrearCotizacion`.)

## Criterios de aceptación cubiertos

| Escenario | Requisitos / Criterios |
|-----------|------------------------|
| 1 | FR-003, FR-010 |
| 2 | FR-004, FR-005, FR-014, SC-001 |
| 3 | FR-012, SC-007 |
| 4 | FR-007, FR-009, SC-006 |
| 5 | FR-006, FR-008, SC-002 |
| 6 | FR-001, FR-002, SC-005 |
| 7 | FR-011, SC-004 |
| 8 | FR-013 |
