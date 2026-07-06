# Bazar Papelería Service

Servicio backend (Spring Boot / Java 21) para un bazar-papelería. Diseñado con
**Arquitectura Limpia**, **API-First** (contrato OpenAPI → openapi-generator), **BDD**
en tres niveles y cobertura verificada con **JaCoCo** (ver `.specify/memory/constitution.md`).

## Feature: Cotización y confirmación de impresión antes de imprimir

Permite calcular y mostrar el precio de un trabajo de impresión **antes** de ejecutarlo y
confirmar o cancelar en un solo paso, evitando gastar papel y tinta en trabajos que el
cliente no paga. Especificación completa en
[`specs/001-cotizacion-impresion/`](specs/001-cotizacion-impresion/spec.md).

### Endpoints (base `/api/v1`)

| Método | Ruta | Descripción |
|--------|------|-------------|
| `GET`  | `/tarifas` | Listar tarifas vigentes por tipo |
| `PUT`  | `/tarifas/{tipo}` | Configurar la tarifa por hoja (`BLANCO_NEGRO` \| `COLOR`) |
| `POST` | `/documentos/conteo` | Contar páginas de un PDF/imagen sin imprimir (multipart) |
| `POST` | `/cotizaciones` | Crear cotización mostrando el precio (estado `COTIZADA`, sin imprimir) |
| `GET`  | `/cotizaciones/{id}` | Consultar una cotización |
| `POST` | `/cotizaciones/{id}/confirmacion` | Confirmar → ejecuta la impresión una vez |
| `POST` | `/cotizaciones/{id}/cancelacion` | Cancelar → no imprime ni consume insumo |

### Datos precargados

Al arrancar, `src/main/resources/db/schema.sql` crea el esquema y `db/data.sql` precarga
las tarifas por defecto: **`BLANCO_NEGRO = 0.10`** y **`COLOR = 0.25`** (USD por hoja). Se
pueden cambiar con `PUT /tarifas/{tipo}`; los cambios no afectan cotizaciones ya creadas.

### Arquitectura (capas)

```
domain/          Entidades y reglas de negocio (sin frameworks)
application/     Casos de uso (port/in) y puertos de salida (port/out) — sin Spring
infrastructure/  Adaptadores: web (controllers), persistence (JPA), counting, printing
config/          Cableado de casos de uso como beans
```

El código de la capa de API (`api/`, `model/`) se **genera** desde
`src/main/resources/openapi/bazar-papeleria.yaml`; los controladores implementan las
interfaces generadas.

## Build y ejecución

```bash
# Compila, genera la API, corre las pruebas (BDD) y verifica cobertura JaCoCo
./gradlew clean check

# Arranca el servicio (http://localhost:8080/api/v1)
./gradlew bootRun
```

`check` falla si la cobertura por clase no supera 80% o la global no alcanza 80%.

### Ejemplo rápido

```bash
# Cotizar 1 hoja a color: muestra el precio ANTES de imprimir
curl -X POST http://localhost:8080/api/v1/cotizaciones \
  -H 'Content-Type: application/json' \
  -d '{"numeroPaginas":1,"tipoImpresion":"COLOR","origenConteo":"MANUAL"}'
# -> 201 { "id":1, "total":0.25, "estado":"COTIZADA", ... }

# Confirmar (imprime) o cancelar (no imprime):
curl -X POST http://localhost:8080/api/v1/cotizaciones/1/confirmacion
curl -X POST http://localhost:8080/api/v1/cotizaciones/1/cancelacion
```

Guía de validación completa: [`quickstart.md`](specs/001-cotizacion-impresion/quickstart.md).
