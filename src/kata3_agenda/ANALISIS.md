# ANALISIS.md — Kata 3, `AgendaDeSala`

> **Entregable A** de la kata. Se califica el razonamiento igual que el código.

---

## El invariante

Todo lo que sigue depende de esta frase, así que va primero:

```
0 <= total <= MAX_RESERVAS
las posiciones 0 .. total-1  contienen reservas válidas, sin huecos
las posiciones total .. 19   están en null
ningún par de reservas guardadas se traslapa
ningún par de reservas guardadas comparte id
```

Las cinco líneas tienen que ser ciertas antes y después de cada llamada pública. `reservar` defiende las últimas dos, `cancelar` defiende las primeras tres, y la tabla de abajo cuenta lo que cuesta defenderlas.

---

## Tabla de complejidad

Con `n` reservas guardadas. Se cuentan **elementos del arreglo tocados** (una comparación o un movimiento cuentan igual).

| Operación | Recorridos en el peor caso | Explicación |
|---|---|---|
| `reservar` | **n** | Recorre las `n` guardadas preguntando dos cosas por cada una: si se traslapa y si repite el id. Son 2 comparaciones por elemento, pero **n elementos**, en un solo `for`. El peor caso es cuando acepta (tuvo que descartar las `n`) o cuando el choque está en la última. Insertar después cuesta 1 y no depende de `n`: se escribe en `reservas[total]`, que siempre está libre por el invariante |
| `cancelar` | **n**, y es exactamente n **siempre** | Ver el desarrollo abajo. Es el resultado bonito de esta tabla |
| `getReservas` | **n** | Copia los `n` elementos del tramo usado. No hay forma de hacerlo con menos: el resultado *son* los n elementos |
| Insertar n reservas, una por una | **n(n−1)/2** | La primera no compara con nadie, la segunda con 1, la tercera con 2… la n-ésima con n−1. Es la suma 0+1+2+…+(n−1). Cuadrático |

### Por qué `cancelar` es exactamente `n` en todos los casos

Es lo que más me sorprendió al contar, porque la intuición dice que cancelar la primera debería ser barato.

`cancelar` hace dos recorridos seguidos: busca el id, y luego recorre a la izquierda todo lo que estaba después. Si la reserva está en la posición `p` (contando desde 0):

```
comparaciones para encontrarla ......  p + 1
corrimientos hacia la izquierda .....  n − 1 − p
                                     ─────────────
total .................................... n
```

La `p` se cancela sola. **Encontrarla temprano no ahorra nada**: lo que se ahorra buscando se paga corriendo elementos, y al revés. Cancelar la primera cuesta 1 comparación y 19 corrimientos; cancelar la última cuesta 20 comparaciones y 0 corrimientos. Las dos cuestan 20.

Y si el id no existe, son `n` comparaciones y 0 corrimientos: `n` otra vez.

Con `n = 20`, `cancelar` toca 20 elementos, siempre, pase lo que pase.

### Los números concretos de esta kata

| | n = 20 | n = 100 000 |
|---|---|---|
| `reservar` (una) | 20 | 100 000 |
| `cancelar` (una) | 20 | 100 000 |
| `getReservas` | 20 | 100 000 |
| **llenar la agenda desde cero** | **190** | **4 999 950 000** |

---

## Pregunta 1 — El predicado de traslape

```java
public boolean seTraslapaCon(Reserva otra) {
    return this.inicio < otra.fin && otra.inicio < this.fin;
}
```

**Cómo se llega ahí.** Enumerar las formas de traslaparse es la ruta larga: son cuatro (contenida, contiene, cruza por la izquierda, cruza por la derecha) y es fácil olvidar una. La ruta corta es enumerar las formas de **no** traslaparse, que son dos y son obvias:

```
A) esta termina antes de que empiece la otra:   this.fin <= otra.inicio

      this  [========)
      otra            [========)

B) esta empieza después de que la otra terminó: otra.fin <= this.inicio

      this            [========)
      otra  [========)
```

Y luego se niega:

```
No se traslapan  =  A || B
Se traslapan     = !(A || B)
                 = !A && !B                                    (De Morgan)
                 = !(this.fin <= otra.inicio) && !(otra.fin <= this.inicio)
                 =  this.fin >  otra.inicio   &&   otra.fin >  this.inicio
```

que reacomodado es la línea de arriba, y se lee bien en voz alta: **cada una empieza antes de que la otra termine.** Cuatro casos cubiertos con dos comparaciones, y sin haber tenido que enumerarlos.

### Por qué `<` y no `<=`, que es el error que más gente comete

Porque los intervalos son `[inicio, fin)`: **el minuto del `fin` no pertenece a la reserva.** Una reserva de 600 a 660 ocupa hasta el minuto 659 inclusive. El 660 ya es de quien lo quiera.

Sigamos el caso 4 del enunciado, 600–660 contra 660–720, por el camino de arriba:

- Caso A: `this.fin <= otra.inicio` → `660 <= 660` → **cierto**. Se cumple **con igualdad**.
- Como A es cierto, "no se traslapan" es cierto. La reserva se acepta. ✔

Ahí se ve exactamente dónde está el `<=` que sí va: en la definición de "no se traslapan", el `<=` es el que deja pasar la igualdad. Al negarlo con De Morgan se convierte en el `<` del predicado final. Si alguien escribe `<=` en el predicado final, está negando mal: sería lo mismo que haber puesto `<` en el caso A, o sea afirmar que dos reservas que se tocan en un extremo **sí** se traslapan.

**Prueba que lo caza:** `4a` y `4c` de `MainAgenda`. Con `<=` en el predicado final, las dos fallan.

---

## Pregunta 2 — Con 20 reservas, ¿importa recorrer toda la lista? ¿Y con 100 000?

### Con 20: no importa, y el número lo dice

Llenar la agenda entera desde cero cuesta **190 comparaciones**. No 190 por reserva: 190 en total, para las 20.

Ciento noventa comparaciones de enteros. Una computadora de hoy hace cientos de millones de operaciones simples por segundo; 190 son del orden de un microsegundo. Cualquier otra cosa en el programa — imprimir una línea, leer una tecla, abrir un archivo — cuesta miles de veces más. Optimizar esto sería trabajar en el 0.001 % del tiempo del programa.

Y hay un costo del otro lado que sí es real: una estructura más lista es más código, y más código es más lugares donde equivocarse. Para 20 elementos, el arreglo con `for` es **la respuesta correcta**, no la respuesta perezosa.

> Nota del enunciado que vale la pena tomarse en serio: proponer estructuras sofisticadas para 20 reservas es sobreingeniería, y se penaliza igual que el código lento. Las dos cosas son el mismo error: no haber medido.

### Con 100 000: sí importa, y cambia de categoría

Llenar la agenda una por una cuesta **n(n−1)/2 = 4 999 950 000** comparaciones. Casi cinco mil millones.

Lo importante no es que sea lento. Es que **crece mucho más rápido que el problema**. Al multiplicar `n` por 10, el trabajo se multiplica por 100:

| n | comparaciones para llenar |
|---|---|
| 20 | 190 |
| 200 | 19 900 |
| 2 000 | 1 999 000 |
| 20 000 | 199 990 000 |
| 100 000 | 4 999 950 000 |

Esa es la firma de un algoritmo cuadrático, y es la razón por la que se estudia esto: el programa que anda bien en las pruebas con 200 reservas se cae solo cuando alguien lo usa con 20 000, sin que nadie haya cambiado una línea.

Con 100 000 la solución **no** sería sacarle brillo a este arreglo. Sería cambiar de estructura: un índice ordenado por hora de inicio permite encontrar los candidatos a traslape en `log n` (≈ 17 comparaciones en vez de 100 000) porque descarta la mitad de la agenda en cada paso, en vez de mirarla toda.

---

## Pregunta 3 — Si el arreglo estuviera ordenado por hora de inicio

**¿Se podría detener la búsqueda antes del final?** Sí. Si el arreglo está ordenado por `inicio` y llego a una reserva guardada cuyo `inicio >= nueva.fin`, ya puedo parar: todas las siguientes empiezan todavía más tarde, así que ninguna puede traslaparse con la nueva.

**¿Cuánto se ahorraría en el peor caso? Nada.** Y esta es la parte que hay que decir con cuidado, porque es fácil contestar que sí.

El peor caso es cuando la reserva nueva va al final del día: hay que recorrer las `n` para llegar a ella. Sigue siendo `n`. Lo que mejora es el caso **promedio**, más o menos a la mitad (`n/2`), y eso no es una mejora de categoría: `n/2` y `n` crecen igual de rápido.

**Con búsqueda binaria sí cambia la categoría de la búsqueda… pero no la de la operación.** Buscando el punto de inserción por bisección serían `log₂(20) ≈ 5` comparaciones en vez de 20. Solo que **insertar en un arreglo ordenado obliga a correr a la derecha todo lo que va después**, y eso son hasta `n` movimientos. La cuenta completa:

| | hoy (sin ordenar) | ordenado + binaria |
|---|---|---|
| encontrar dónde va | 20 comparaciones | ~5 comparaciones |
| hacerle lugar | **0** (se escribe en `reservas[total]`) | hasta 19 corrimientos |
| **total** | **20** | **~24** |

**El arreglo ordenado sale peor para n = 20.** No porque la búsqueda binaria no sirva, sino porque el cuello de botella se mueve: dejo de pagar en comparaciones y empiezo a pagar en corrimientos, y los corrimientos siguen siendo `n`.

**¿Vale la pena el trabajo extra? No, y por tres razones acumuladas:**

1. **No mejora el peor caso**, que es lo único que sirve para prometer algo.
2. **Cuesta más en total** para n = 20, según la tabla de arriba.
3. **Agrega un invariante nuevo que mantener.** Hoy hay que cuidar "sin huecos"; con orden habría que cuidar además "ordenado por inicio", en `reservar` y en `cancelar`. Cada invariante extra es una forma más de que el código se rompa por una esquina que nadie probó.

Lo diría así: ordenar es una inversión que se paga con volumen. Con 20 reservas no hay volumen que la pague. Con 100 000 se paga en el primer día.

---

## Pregunta 4 — `cancelar` busca por id y `reservar` busca por horario

Hoy las dos cuestan `n` porque hay **una sola estructura** y está organizada por una sola cosa: el orden de llegada. Ese orden no ayuda a ninguna de las dos preguntas.

**Qué haría falta para que las dos fueran rápidas: dos índices sobre los mismos datos.**

| Pregunta | Estructura que la responde rápido | Costo |
|---|---|---|
| "¿existe la reserva con id X?" | una tabla de dispersión `id → reserva` | ~1 |
| "¿algo choca con [600, 660)?" | un índice ordenado por hora de inicio | ~log n |

Ninguna de las dos sirve para la pregunta de la otra: una tabla por id no sabe nada de horarios, y un índice por horario no sabe encontrar un id sin recorrerlo todo. Por eso hacen falta las dos.

### Qué podría salir mal

**1. Que se desincronicen. Es el riesgo grande.** Cada `reservar` y cada `cancelar` tienen que actualizar **las dos** estructuras. Si una operación actualiza una y falla antes de la otra, quedan contradiciéndose. Y el modo de falla es feo: una reserva que se borró del índice por id pero sigue en el índice por horario se vuelve un **fantasma** que bloquea un horario para siempre, y nadie puede cancelarla, porque para cancelarla hay que buscarla por id y por id ya no está.

Es una falla peor que ser lento, porque es **silenciosa**: el sistema no truena, solo empieza a rechazar reservas de un horario que se ve libre en la pantalla.

**2. Que deje de haber una sola verdad.** Con dos estructuras hay que decidir cuál manda cuando no coinciden, y `getReservas()` tiene que leer de alguna. Hoy esa pregunta no existe porque hay un solo arreglo.

**3. Que el costo de escribir suba para bajar el de leer.** Cada inserción ahora paga dos actualizaciones. Es un intercambio, no un regalo: si la agenda se escribe mucho más de lo que se consulta, se pierde.

**Cómo se maneja el riesgo 1** (adelanto de temario, no algo que se pueda hacer hoy): encerrando las dos actualizaciones en un solo método que sea la **única** puerta para modificar la agenda, de modo que sea imposible actualizar una estructura sin la otra. Es la misma idea de la Kata 1 — no hay setters, todo pasa por `recargar` y `cobrar` — aplicada a un problema más grande. La otra mitad de la solución, que las dos actualizaciones sean atómicas (o las dos o ninguna), necesita excepciones o transacciones, y eso está fuera del alcance actual del curso.

**Y para 20 reservas la respuesta correcta a esta pregunta es: no hacer nada de esto.** Se ganarían 19 comparaciones y se pagaría con un invariante nuevo que puede producir reservas fantasma. Vale la pena saber cómo se hace; vale más saber cuándo no hacerlo.

---

## Pregunta del enunciado — ¿Qué pasa si no pones en `null` la última posición?

```java
for (int i = posicion; i < total - 1; i++) {
    reservas[i] = reservas[i + 1];
}
reservas[total - 1] = null;   // <-- esta línea
total = total - 1;
```

**Hoy, en este programa: no pasa nada.** Ninguna prueba falla. `getReservas()` solo copia hasta `total`, y `reservar()` solo escribe en `reservas[total]`, así que esa posición se sobrescribiría en la siguiente inserción de todas formas. Se puede borrar la línea y las 85 pruebas siguen pasando — está comprobado, no supuesto: se borró, se recompiló y se corrió.

**Y por eso es peligrosa.** Es un defecto que ninguna prueba puede encontrar, porque no cambia ningún resultado observable. Lo que cambia es lo que hay dentro:

**1. Queda un duplicado.** Justo después de correr los elementos, la última reserva aparece **dos veces** en el arreglo: en su lugar nuevo y en el viejo, que nadie limpió. Son dos casillas apuntando al mismo objeto.

```
antes de cancelar M2:   [ M1 ][ M2 ][ M3 ][ null ] ...   total = 3
después de correr:      [ M1 ][ M3 ][ M3 ][ null ] ...   total = 2
                                     ^^^^ el fantasma
con la línea del null:  [ M1 ][ M3 ][null][ null ] ...   total = 2
```

**2. El objeto no se puede liberar.** Mientras el arreglo lo apunte, el recolector de basura de Java no puede reclamar esa `Reserva`, aunque para el programa ya no exista. Aquí es un objeto chiquito y da igual; el mismo error en una lista de objetos grandes, o en una que da muchas vueltas, es una fuga de memoria de verdad.

**3. Es la razón de fondo: convierte un error futuro ruidoso en uno silencioso.** El día que alguien escriba un `for` con `i <= total` en vez de `i < total` — el error más común que existe — las dos versiones se comportan distinto:

- **Con `null`:** el programa truena con `NullPointerException`, en esa línea, y en 30 segundos se sabe qué pasó.
- **Sin `null`:** el programa encuentra una `Reserva` que se ve perfectamente normal, con su id y su horario, y **sigue trabajando con ella**. Devuelve una reserva cancelada como si estuviera vigente. Nadie truena, nadie se entera, y el reporte sale mal.

Escribir `null` no arregla el bug del `<=`. Lo que hace es **garantizar que ese bug se manifieste como un choque y no como un dato incorrecto**, y eso es lo que se está comprando con esa línea.

La regla general que me llevo: **cuando un dato deja de ser válido, hay que borrarlo, no solo dejar de mirarlo.** Un dato viejo que sigue ahí es peor que uno ausente, porque el ausente se nota.

---

## Preguntas extra que me hice yo

### 5 — `getReservas()` devuelve una copia del arreglo, pero ¿de las reservas?

**No, y hay que decirlo con precisión.** Se copia el arreglo; las `Reserva` de adentro son **las mismas**. Quien reciba el resultado tiene referencias a los objetos reales de la agenda.

Es seguro **solo porque `Reserva` es inmutable**: no tiene setters, así que quien la reciba no puede hacerle nada. Si `Reserva` tuviera un `setInicio()`, esta línea

```java
agenda.getReservas()[0].setInicio(0);
```

movería una reserva que ya está guardada, sin pasar por `reservar()`, sin revisar traslapes, y dejando la agenda con dos reservas encimadas. La copia del arreglo no protegería de nada.

O sea: **la protección de `getReservas()` no está en `getReservas()`, está en que `Reserva` no tenga setters.** Es la pareja de decisiones lo que funciona; cualquiera de las dos sola no alcanza. Vale la pena verlo porque es exactamente la diferencia con la Kata 1: allá el arreglo era de `String`, que ya es inmutable, y la copia sola bastaba.

### 6 — ¿Por qué `seTraslapaCon` está en `Reserva` y no en `AgendaDeSala`?

El contrato del enunciado no lo incluye. Es una adición deliberada y hay que justificarla.

Si el predicado viviera en la agenda, se vería así:

```java
if (reservas[i].getInicio() < reserva.getFin()
        && reserva.getInicio() < reservas[i].getFin()) { ... }
```

La agenda tendría que **sacar** los cuatro números de los dos objetos para poder compararlos. Eso obliga a `Reserva` a exponer sus campos con getters solo para que otro haga el trabajo que ella podía hacer, y esparce la regla `[inicio, fin)` fuera de la clase que la define. El día que la regla cambiara (por ejemplo, que hubiera que dejar 10 minutos de limpieza entre reservas), habría que buscarla en la agenda en vez de encontrarla donde vive el concepto.

Con el método en `Reserva`, la agenda pregunta en vez de averiguar:

```java
if (reservas[i].seTraslapaCon(reserva)) { ... }
```

La regla de los intervalos vive en un solo lugar, junto a los datos que define, y se puede probar sola sin construir una agenda. La agenda deja de conocer la aritmética de los horarios y solo sabe que existe una pregunta que puede hacer.

Es la misma idea que la Kata 2 lleva al extremo: **el que tiene los datos hace el trabajo.** Un contrato obligatorio fija lo que tiene que estar; no prohíbe que la clase sepa hacer su propio oficio.

### 7 — ¿Por qué `reservar` rechaza un id repetido, si el enunciado no lo pide?

Esto salió de la revisión con Claude Code (`REVISION.md`, fila A1) y está documentado allá. Resumen: el enunciado dice que `reservar` devuelve `false` "si se traslapa o no cabe", pero sin la verificación del id entran dos reservas con el mismo id en horarios distintos, y entonces `cancelar("R1")` borra **una de las dos** sin que quien llamó pueda saber cuál. Un id que no identifica no es un id.

Cuesta cero recorridos extra: la comparación va dentro del `for` que ya existía.
