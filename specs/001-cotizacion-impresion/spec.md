# Feature Specification: Cotización y Confirmación de Impresión Antes de Imprimir

**Feature Branch**: `001-cotizacion-impresion`

**Created**: 2026-07-05

**Status**: Draft

**Input**: User description: "Como Propietaria de un bazar/papelería, necesito calcular y confirmar el precio de un trabajo de impresión ANTES de ejecutarlo, para evitar imprimir trabajos que el cliente luego no paga o cancela, perdiendo papel y tinta sin registro."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Cotizar y confirmar (o cancelar) antes de imprimir (Priority: P1)

La Propietaria recibe un trabajo de impresión, indica el número de páginas y el tipo de impresión (blanco/negro o color), y el sistema calcula y muestra el precio total **antes** de ejecutar la impresión. En un solo paso puede confirmar (y entonces se imprime) o cancelar (y no se imprime ni se gasta insumo). El cliente conoce el precio estimado antes de que se ejecute el trabajo y decide aceptar o desistir.

**Why this priority**: Es el núcleo del valor de negocio. Resuelve directamente la pérdida de papel y tinta por trabajos que el cliente no paga o cancela, e informa al cliente del costo antes de comprometer insumos. Por sí sola, aún con conteo manual de páginas y una tarifa preexistente, esta historia entrega un producto mínimo viable útil.

**Independent Test**: Se puede probar completamente ingresando manualmente un número de páginas y un tipo de impresión, verificando que el sistema muestra el total correcto, y comprobando que al cancelar no se ejecuta impresión ni se descuenta insumo, mientras que al confirmar sí se ejecuta.

**Acceptance Scenarios**:

1. **Given** un trabajo de 10 páginas en blanco/negro y una tarifa vigente de blanco/negro, **When** la Propietaria solicita la cotización, **Then** el sistema muestra el precio total (10 × tarifa b/n) antes de imprimir y ofrece confirmar o cancelar.
2. **Given** una cotización mostrada al cliente, **When** el cliente/Propietaria elige cancelar, **Then** no se ejecuta la impresión y no se consume papel ni tinta.
3. **Given** una cotización mostrada al cliente, **When** el cliente/Propietaria confirma, **Then** se ejecuta la impresión del trabajo cotizado.
4. **Given** un trabajo pequeño pero costoso (1 hoja con imagen a color), **When** se solicita la cotización, **Then** el precio mostrado refleja el costo real de esa hoja a color (1 × tarifa color) antes de ejecutar.
5. **Given** un documento del que aún no se ha confirmado la impresión, **When** se consulta el estado de insumos, **Then** no se ha consumido papel ni tinta atribuible a ese trabajo.

---

### User Story 2 - Configurar tarifas por tipo de impresión (Priority: P2)

La Propietaria configura la tarifa por hoja para cada tipo de impresión (blanco/negro y color). Las cotizaciones posteriores usan esas tarifas reales en lugar de un valor fijo, y al cambiar una tarifa las cotizaciones siguientes reflejan el nuevo valor de inmediato.

**Why this priority**: Da precisión y autonomía al cálculo. Sin ella la cotización usaría valores fijos o de siembra; con ella la Propietaria mantiene los precios alineados con sus costos reales. Depende conceptualmente de P1 para tener efecto, pero es lo que hace confiable el precio a largo plazo.

**Independent Test**: Se puede probar configurando una tarifa, generando una cotización y verificando que usa el valor configurado; luego cambiando la tarifa y verificando que una nueva cotización usa el nuevo valor sin afectar retroactivamente cotizaciones ya confirmadas.

**Acceptance Scenarios**:

1. **Given** que la Propietaria establece la tarifa de blanco/negro en un valor X, **When** genera una cotización b/n de N páginas, **Then** el total es N × X.
2. **Given** una tarifa de color vigente, **When** la Propietaria la actualiza a un nuevo valor, **Then** la siguiente cotización de color usa el nuevo valor de inmediato.
3. **Given** una cotización ya confirmada con una tarifa anterior, **When** la tarifa cambia después, **Then** la cotización confirmada conserva el precio con el que fue confirmada (el cambio no es retroactivo).

---

### User Story 3 - Conteo automático de páginas sin imprimir (Priority: P3)

Para documentos digitales PDF o de imagen (recibidos por USB, celular o archivo), el sistema indica cuántas páginas tiene el documento **sin necesidad de imprimirlo primero**. Para archivos de ofimática, documentos físicos (copias) o cualquier formato no soportado por el conteo automático, la Propietaria siempre puede ingresar el conteo manualmente como alternativa disponible.

**Why this priority**: Es una mejora de conveniencia y exactitud sobre el conteo manual. Acelera el flujo y reduce errores, pero el valor central (cotizar y confirmar) ya se logra con conteo manual en P1, por lo que tiene menor prioridad.

**Independent Test**: Se puede probar entregando un documento digital de páginas conocidas y verificando que el conteo reportado coincide sin ejecutar impresión; y verificando que para un documento físico o formato no soportado, la entrada manual permanece disponible y alimenta la cotización.

**Acceptance Scenarios**:

1. **Given** un PDF de 12 páginas, **When** la Propietaria lo carga para cotizar, **Then** el sistema reporta 12 páginas sin haber impreso el documento.
2. **Given** una imagen para imprimir, **When** se carga para cotizar, **Then** el sistema reporta el conteo de páginas correspondiente sin imprimir.
3. **Given** un documento físico para sacar copias, **When** la Propietaria elige entrada manual, **Then** puede ingresar el número de páginas y la cotización lo usa.
4. **Given** un archivo de ofimática u otro formato no soportado por el conteo automático, **When** se intenta cargar, **Then** el sistema ofrece la entrada manual como alternativa sin bloquear el flujo.

---

### Edge Cases

- **Tarifa no configurada**: ¿Qué ocurre si se solicita una cotización para un tipo cuya tarifa aún no ha sido configurada? El sistema debe impedir cotizar con un valor no definido y solicitar configurar la tarifa (o usar una tarifa de siembra explícita).
- **Conteo cero o ilegible**: ¿Qué ocurre si el documento reporta 0 páginas o no puede leerse? El sistema debe advertir y ofrecer la entrada manual en lugar de asumir un conteo.
- **Conteo o total inválido**: ¿Qué ocurre ante un conteo manual no positivo (0 o negativo) o no numérico? El sistema debe rechazar la entrada y pedir un valor válido.
- **Cambio de tarifa durante una cotización abierta**: si la tarifa cambia mientras una cotización está mostrada pero aún no confirmada, el precio confirmado debe corresponder al valor mostrado y aceptado por el cliente (sin cambios silenciosos bajo la confirmación).
- **Cancelación tras mostrar el precio**: al cancelar no debe ejecutarse impresión ni consumirse insumo, y el flujo debe volver a un estado que permita cotizar de nuevo.
- **Trabajo pequeño costoso**: una sola hoja a color debe cotizarse por su costo real, no redondearse a cero ni ignorarse por ser "pequeño".

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El sistema DEBE determinar automáticamente el número de páginas de un documento digital **PDF o de imagen** sin ejecutar ninguna impresión. Para archivos de ofimática y otros formatos no soportados por el conteo automático, el sistema DEBE ofrecer la entrada manual (FR-002) como vía de conteo.
- **FR-002**: El sistema DEBE permitir, en todo momento y como alternativa siempre disponible, ingresar manualmente el número de páginas (por ejemplo, para documentos físicos o formatos no soportados por el conteo automático).
- **FR-003**: El sistema DEBE permitir a la Propietaria configurar la tarifa por hoja para cada tipo de impresión: blanco/negro y color.
- **FR-004**: El sistema DEBE calcular el precio total de un trabajo como (número de páginas) × (tarifa por hoja del tipo seleccionado), usando las tarifas configuradas vigentes y no un valor fijo codificado.
- **FR-005**: El sistema DEBE calcular y mostrar el precio total del trabajo ANTES de ejecutar la impresión (visualización del monto por el sistema).
- **FR-006**: El sistema NO DEBE consumir papel ni tinta mientras el trabajo no haya sido confirmado e impreso; una cotización por sí sola no ejecuta impresión.
- **FR-007**: El sistema DEBE ofrecer, en un solo paso y sin añadir pasos adicionales al flujo de venta actual, la opción de confirmar o cancelar el trabajo tras mostrar el precio.
- **FR-008**: Al cancelar, el sistema NO DEBE ejecutar la impresión ni consumir insumo alguno.
- **FR-009**: Al confirmar, el sistema DEBE ejecutar la impresión del trabajo exactamente como fue cotizado (mismas páginas, mismo tipo, mismo total).
- **FR-010**: Cuando se actualiza una tarifa, las cotizaciones generadas a partir de ese momento DEBEN usar el nuevo valor de inmediato.
- **FR-011**: Una cotización ya confirmada DEBE conservar el precio con el que fue confirmada; los cambios de tarifa posteriores NO DEBEN alterarla retroactivamente.
- **FR-012**: El sistema DEBE reflejar el costo real de trabajos pequeños pero costosos (p. ej., una sola hoja a color), sin ignorarlos ni redondearlos a cero.
- **FR-013**: El sistema DEBE impedir la generación de una cotización cuando la tarifa del tipo seleccionado no está configurada, indicando que debe configurarse primero.
- **FR-014**: El sistema DEBE validar que el número de páginas usado para cotizar sea un entero positivo, rechazando valores no válidos.
- **FR-015**: A partir del precio mostrado (FR-005), el sistema DEBE ofrecer al cliente un punto de decisión previo a la impresión para **aceptar** (que desemboca en la confirmación de FR-007) o **desistir** (que desemboca en la cancelación de FR-008), de modo que ningún insumo se consuma sin su aceptación.

### Key Entities *(include if feature involves data)*

- **Tarifa de impresión**: Precio por hoja asociado a un tipo de impresión. Atributos clave: tipo (blanco/negro o color), valor por hoja, condición de vigencia (valor actualmente aplicable). Es configurable por la Propietaria.
- **Tipo de impresión**: Clasificación del trabajo que determina qué tarifa aplica. Valores: blanco/negro y color.
- **Documento a imprimir**: El material a cotizar. Atributos clave: origen (digital por USB/celular/archivo, o físico para copias), formato (PDF, imagen, ofimática, físico), número de páginas y el origen del conteo (automático o manual).
- **Cotización**: Cálculo del precio de un trabajo previo a la impresión. Atributos clave: documento asociado, número de páginas, tipo de impresión, tarifa aplicada, precio total y estado (cotizada / confirmada / cancelada).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: En el 100% de los trabajos, el precio total se muestra antes de ejecutar la impresión.
- **SC-002**: En el 100% de las cancelaciones, no se ejecuta impresión ni se consume papel o tinta atribuible al trabajo cancelado.
- **SC-003**: La Propietaria puede obtener el precio de un trabajo (conteo + tipo + total mostrado) en menos de 30 segundos para un documento típico usando conteo automático o manual.
- **SC-004**: Tras cambiar una tarifa, la primera cotización posterior refleja el nuevo valor el 100% de las veces, sin afectar cotizaciones ya confirmadas.
- **SC-005**: El conteo automático de páginas coincide con el conteo real del documento en al menos el 99% de los documentos digitales soportados, sin imprimir el documento.
- **SC-006**: Confirmar o cancelar se realiza en un único paso, sin agregar pasos adicionales al flujo de venta existente.
- **SC-007**: Trabajos pequeños pero costosos (p. ej., 1 hoja a color) muestran un precio mayor que cero equivalente al costo real en el 100% de los casos.

## Assumptions

- **Moneda**: Los precios se expresan en la moneda oficial de Ecuador (dólares estadounidenses, USD), con precisión de centavos. El formato de moneda concreto es un detalle de presentación fuera del alcance del cálculo.
- **Modelo de precio**: El precio depende únicamente del número de páginas y del tipo de impresión (blanco/negro o color). Otros factores como tamaño de papel (carta/oficio), impresión a doble cara (dúplex), acabados o descuentos por volumen NO forman parte de esta feature.
- **Tipos de impresión**: Existen exactamente dos tipos en el alcance: blanco/negro y color.
- **Conteo de imágenes**: Un archivo de imagen se cuenta como el número de páginas que representa al imprimirse (por defecto, una imagen equivale a una página) salvo que la entrada manual indique lo contrario.
- **Una hoja = una página cobrada**: A efectos de esta feature, "página" y "hoja" se tratan como la unidad cobrable; la impresión a doble cara no se modela en este alcance.
- **Ejecución de impresión**: El "ejecutar impresión" tras confirmar se asume disponible mediante el mecanismo de impresión existente del negocio; esta feature se centra en cotizar, confirmar/cancelar y evitar el consumo previo, no en el driver de impresión.
- **Alcance excluido (backlog posterior)**: NO forman parte de esta especificación el registro de trabajos cancelados, la separación contable de ventas de impresión vs. papelería, los reportes de pérdidas y el registro de costo de insumos.
