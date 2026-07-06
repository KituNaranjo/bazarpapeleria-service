-- Datos precargados (seed) — tarifas por defecto (feature 001-cotizacion-impresion, D9).
-- MERGE hace la carga idempotente: spring.sql.init.mode=always ejecuta este script en
-- cada arranque sin fallar si las filas ya existen.

MERGE INTO tarifa (tipo, valor_por_hoja) KEY(tipo) VALUES ('BLANCO_NEGRO', 0.10);
MERGE INTO tarifa (tipo, valor_por_hoja) KEY(tipo) VALUES ('COLOR', 0.25);
