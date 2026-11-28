# Funcionamiento de SplitBite

**SplitBite** es una aplicación Android para dividir de forma justa y transparente la cuenta de una comida o cena en grupo, calculando exactamente lo que debe pagar cada persona según los platos que ha consumido (de manera individual o compartida), evitando el clásico *"yo es que comí un poco de esto y de lo otro, pero no sé cuánto pagar"*.

La aplicación parte de **3 pantallas principales** conectadas de forma secuencial y circular (permitiendo volver al grupo tras pagar para consultar el estado o que pague otro comensal).

---

## Flujo general de la aplicación

```text
[Pantalla 1: Repartir la cuenta]
        │  (Revisar mi parte)
        ▼
[Pantalla 2: Tu parte / Mi pago]
        │  (Pagar parte retenida)
        ▼
[Pantalla 3: Pago realizado]
        │  (Volver al grupo)
        └──────────────────────▶ [Pantalla 1: con estado de pago actualizado]
```

---

## Pantalla 1: Repartir la cuenta (`pantalla1.png`)

Es la pantalla principal de la mesa/cuenta. Permite ver el resumen económico, gestionar a los comensales y asignar cada plato o bebida a quien lo haya consumido.

### Elementos y comportamiento
1. **Cabecera de la mesa**:
   - Botón atrás, nombre del restaurante/mesa (p. ej. *La Mesa Verde*), contexto de fecha/ocasión (*Cena · viernes, 2 oct*) y menú de opciones (`...`) para acciones rápidas como añadir un nuevo plato o cambiar la persona activa ("Tú").
2. **Tarjeta resumen oscura (Total de la cuenta)**:
   - Muestra el **total con propina** (p. ej. `110,00 €`), número de personas y estado de asignación (*`4 personas · todo asignado`* o aviso si quedan platos sin asignar).
   - Muestra el **subtotal** (`100,00 €`) y un selector editable de **propina** (`Propina 10% · 10,00 €`) para ajustar el porcentaje o importe.
   - Nota informativa: *`IVA incluido en los precios del restaurante`*.
3. **Bloque `¿Quién comparte?` (Comensales de la mesa)**:
   - Muestra la lista de personas añadidas (avatar circular con inicial y color distintivo, nombre y total acumulado individual hasta el momento).
   - El comensal activo se identifica como **`Tú`** (p. ej. Lucía). Al pulsar sobre otro comensal se puede cambiar el usuario activo para revisar/pagar su parte o inspeccionar sus consumos.
   - Botón **`+ Añadir`** para incorporar nuevos comensales a la mesa (evitando nombres duplicados o vacíos).
4. **Bloque `Platos y bebidas`**:
   - Contador de progreso en cabecera (p. ej. `7 de 7 asignados`).
   - Cada fila representa un plato o bebida con:
     - Icono de categoría, nombre y etiqueta de estado: **`COMPARTIDO`** (si lo comparten 2 o más personas), **`TUYO`** (si solo lo consumió el usuario activo) o estado pendiente/sin asignar.
     - Subtítulo con el detalle del reparto: número de partes o nombres de comensales y coste por persona (p. ej. *`4 partes · 1,50 € cada uno`*, *`Lucía + Diego · 7,00 € c/u`*, o *`4 partes · reparto ajustado`* cuando hay ajuste de céntimos).
     - Precio total del plato a la derecha.
   - Al pulsar cualquier plato se abre un selector/modal para marcar o desmarcar qué personas participaron en ese plato (o marcarlo como individual), recalculando automáticamente la cuenta de todos.
5. **Botón principal inferior (`→ Revisar mi parte · XX,XX €`)**:
   - Navega a la **Pantalla 2** con el desglose del comensal activo. Si hay platos sin asignar o el importe del usuario activo es `0,00 €`, se informa al usuario antes de continuar.

---

## Pantalla 2: Mi pago / Tu parte (`pantalla2.png`)

Página personal de revisión y pago para el comensal activo. Permite comprobar al detalle cada céntimo antes de autorizar la retención del pago.

### Elementos y comportamiento
1. **Cabecera**:
   - Botón atrás hacia la Pantalla 1, título `Tu parte` y subtítulo del restaurante y ocasión.
2. **Tarjeta resumen del comensal**:
   - Avatar, nombre (`Lucía · tú`), cantidad de artículos asignados (`6 artículos asignados`), etiqueta `PARTE REVISADA` y el importe total a pagar destacado a la derecha (`43,68 €`).
3. **Tarjeta `Tu consumo` (Desglose completo)**:
   - Lista únicamente los platos consumidos por el usuario activo, mostrando en cada uno la fracción exacta correspondiente respecto al precio total del plato:
     - *`¼ de 6,00 €` -> `1,50 €`*
     - *`½ de 14,00 €` -> `7,00 €`*
     - *`1 unidad` -> `18,50 €`*
     - *`⅓ de 7,00 €` -> `2,33 €`*
   - Resumen al pie de la tarjeta:
     - **Consumo asignado**: suma exacta de sus partes de platos (`39,71 €`).
     - **Propina · X%**: parte proporcional de propina correspondiente a su consumo (`3,97 €`).
     - **IVA incluido**: línea informativa que muestra el IVA ya contenido dentro de los precios (`3,61 €`), sin sumarlo dos veces al total.
4. **Selector `MÉTODO DE PAGO`**:
   - Muestra la tarjeta o método seleccionado (p. ej. `Visa •••• 4242`) y botón **`Cambiar`** para seleccionar otro método disponible o añadir una tarjeta simulada.
5. **Aviso de retención segura**:
   - Banner informativo (*"Pago seguro. No se cargará nada al resto del grupo."*): el importe pagado queda **retenido de forma segura** para que, una vez todos los miembros del grupo hayan pagado su parte, la deuda completa quede saldada automáticamente.
6. **Pie de confirmación**:
   - Muestra `Total a pagar` y botón principal **`Pagar XX,XX €`** con icono de candado. Al pulsarlo se registra/retiene el pago del comensal y se navega a la **Pantalla 3**.

---

## Pantalla 3: Pago realizado (`pantalla3.png`)

Pantalla de verificación de pago y seguimiento en tiempo real de quién ha pagado ya dentro del grupo.

### Elementos y comportamiento
1. **Cabecera**:
   - Identificador de marca/aplicación y botón de cierre (`X`) para regresar a la pantalla de grupo.
2. **Tarjeta oscura de confirmación**:
   - Icono de verificación en verde, título **`¡Pago realizado!`**, subtítulo contextual (*`Tu parte de La Mesa Verde está saldada.`*), importe pagado/retenido en grande (`43,68 €`) y distintivo **`PAGO CONFIRMADO`**.
3. **Tarjeta `Detalles del pago`**:
   - Enlace **`Ver recibo`** para consultar el desglose del comprobante en un modal.
   - Datos clave:
     - **Método**: tarjeta usada (`Visa •••• 4242`).
     - **Fecha y hora**: marca temporal del pago (`2 oct · 22:18`).
     - **Referencia**: código único de operación (p. ej. `MV-0210-LC84`).
     - **Restaurante**: nombre del establecimiento (`La Mesa Verde`).
4. **Tarjeta `Reparto del grupo` (Progreso colectivo)**:
   - Muestra el importe acumulado frente al total (`43,68 € / 110,00 €`), el conteo de personas (`1 de 4 personas ha pagado`) y una barra de progreso visual.
   - Lista a todos los comensales del grupo con su importe y etiqueta de estado: **`PAGADO`** (verde) o **`PENDIENTE`** (neutro).
   - Cuando todas las personas pasan a estado `PAGADO`, se refleja que la cuenta total del grupo está **completamente saldada** y la retención pasa a liquidada.
5. **Acciones inferiores**:
   - **`Volver al grupo`**: regresa a la Pantalla 1 conservando el estado de pago actualizado (permitiendo ver el progreso o cambiar de comensal para simular el pago del resto).
   - **`Compartir comprobante`**: lanza el selector de compartir de Android (`Intent.ACTION_SEND`) o genera un resumen de texto listo para enviar al grupo.

---

## Reglas de cálculo financiero (Precisión exacta)

- **Aritmética en céntimos enteros**: todos los importes deben calcularse internamente en céntimos (`Long` o `Int`) y nunca en `Double`/`Float` para evitar errores de redondeo.
- **Reparto ajustado sin pérdida de céntimos**: cuando un plato no es divisible exactamente entre el número de comensales (p. ej., `9,50 €` entre 4 o `7,00 €` entre 3), los céntimos sobrantes se reparten de forma determinista (`reparto ajustado`) garantizando que la suma de las partes individuales sea **siempre exactamente igual** al precio del plato.
- **Propina proporcional**: la propina total y la individual se calculan manteniendo la consistencia exacta para que la suma de los totales individuales coincida al céntimo con el total general de la cuenta.
- **IVA incluido**: los precios de carta ya llevan el IVA incluido; el dato mostrado en Pantalla 2 es meramente informativo.
