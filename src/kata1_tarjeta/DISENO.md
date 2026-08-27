# DISENO.md — Kata 1, `TarjetaPrepago`

> Entregable de la **fase 0**. Se escribe en papel, sin computadora y sin IA, *antes* de programar.
> Esta versión de referencia está más redactada de lo que se espera de un alumno en 10 minutos:
> lo que sí se espera es que estén las tres secciones y las tres respuestas.

---

## 1. El contrato en una frase

Una `TarjetaPrepago` guarda un saldo en centavos que **nunca** sale del rango `[0, 500000]`, anota cada movimiento que sí ocurrió, y puede bloquearse para siempre.

## 2. El invariante

Es la frase que tiene que ser cierta antes y después de **cada** llamada pública, sin excepción:

```
esValida() == false  =>  saldo == 0 y totalMovimientos == 0
0 <= saldo <= TOPE_CENTAVOS
0 <= totalMovimientos <= MAX_MOVIMIENTOS
las posiciones 0..totalMovimientos-1 del historial están llenas
las posiciones totalMovimientos..49 están en null
```

Todo el diseño de abajo existe para que ninguna secuencia de llamadas rompa esas cinco líneas.

## 3. Las reglas, ordenadas de la más fuerte a la más débil

| # | Regla | Quién la hace cumplir |
|---|---|---|
| 1 | Nace en 0 | el constructor no recibe saldo |
| 2 | Saldo entre 0 y el tope | la comprobación de tope en `recargar` y la de fondos en `cobrar` |
| 3 | Id/titular vacíos ⇒ inválida ⇒ todo `false` | el campo `valido`, primera línea de cada método |
| 4 | Bloqueada rechaza todo | el campo `bloqueada`, segunda línea de cada método |
| 5 | Montos estrictamente positivos | `centavos <= 0` |
| 6 | `false` ⇒ nada cambió | **el orden**: validar todo antes de asignar nada |
| 7 | Nada de recargas parciales | un solo `if` que rechaza completo, no un `min(...)` |
| 8 | Historial lleno ⇒ rechaza y el saldo no se mueve | `historialLleno()` se pregunta *antes* de tocar el saldo |

---

## Pregunta 1 — ¿En qué orden validas dentro de `cobrar`?

La lista completa, **antes** de tocar el saldo:

1. `!valida` — la tarjeta nunca debió existir.
2. `bloqueada` — la tarjeta existe pero está fuera de servicio.
3. `centavos <= 0` — el argumento no tiene sentido.
4. `concepto` vacío o `null` — el argumento no tiene sentido (decisión propia, ver abajo).
5. `historialLleno()` — no hay dónde anotar el movimiento.
6. `centavos > saldo` — no alcanza el dinero.

Y hasta después:

```
saldo = saldo - centavos;
anotar(...);
return true;
```

**El criterio del orden:** de lo más general a lo más específico. Primero lo que descalifica al objeto entero, luego lo que descalifica al argumento, y hasta el final lo que depende de la relación entre los dos. Así, la pregunta más cara (la que compara contra el estado) solo se hace cuando todo lo demás ya pasó.

**Lo que realmente hace cumplir la regla 6 no es el orden de la lista, sino que exista una línea a partir de la cual ya no hay ningún `return false`.** Esa línea está marcada con un comentario en el código. Mientras no aparezca una sola asignación arriba de ella, la regla 6 se cumple sola. Es una propiedad que se puede verificar leyendo, sin ejecutar nada.

Comparación con el error que la kata quiere cazar:

```java
// MAL: modifica y luego pregunta
saldo = saldo - centavos;
if (saldo < 0) { return false; }   // ya devolvió false con el saldo roto

// BIEN: pregunta y luego modifica
if (centavos > saldo) { return false; }
saldo = saldo - centavos;
```

Las dos versiones devuelven `false` en el mismo caso. Solo una deja la tarjeta usable después.

## Pregunta 2 — Si `getHistorial()` devolviera el arreglo interno

Tres líneas y la tarjeta queda mintiendo:

```java
String[] interno = tarjeta.getHistorial();   // 1. me dan la referencia real
interno[0] = "RECARGA 999999999";            // 2. invento una recarga que nunca ocurrió
interno[1] = null;                           // 3. borro un cobro que sí ocurrió
```

Después de esas tres líneas, `getSaldo()` sigue diciendo la verdad pero el historial dice otra cosa, y **la tarjeta no tiene forma de saber que la contradicción existe**. Es peor que un saldo incorrecto: un saldo malo se nota, un historial adulterado es exactamente lo que alguien falsificaría para justificar un saldo.

Y hay una cuarta línea todavía peor, porque no necesita ni siquiera un índice válido:

```java
interno[49] = "basura";   // escribe en una posición que la tarjeta cree vacía
```

Con la copia, las cuatro líneas siguen compilando y siguen corriendo — solo que ahora le pasan a un arreglo desechable que nadie vuelve a mirar. Ese es el punto: no se le impide al de afuera hacer la tontería, se le quita el efecto.

Además la copia mide `totalMovimientos` y no `MAX_MOVIMIENTOS`. Devolver los 50 con 45 `null` al final obliga a todo el que llame a aprender que "los `null` del final no cuentan", y el primero que se le olvide se lleva un `NullPointerException`. Un método no debería exportar sus propios detalles internos como si fueran problema de quien lo usa.

## Pregunta 3 — ¿Por qué nace en 0 y no recibe un saldo inicial?

Porque **un constructor no puede rechazar nada.** No devuelve un valor, así que no tiene cómo decir "ese saldo inicial no me sirve".

Si el constructor recibiera `saldoInicial`, tendría exactamente tres salidas y las tres son malas:

| Salida | Qué pasa | Por qué no |
|---|---|---|
| Aceptarlo tal cual | `new TarjetaPrepago("A","Ana", -5000)` crea una tarjeta con saldo negativo | Rompe el invariante en el instante 0, antes de que nadie llame a un método |
| Normalizarlo a 0 | El que puso `-5000` cree que tiene saldo y no lo tiene | La regla del curso lo prohíbe: **el dinero no se normaliza en silencio** |
| Marcar la tarjeta inválida | Funciona, pero ahora hay dos razones distintas para que una tarjeta nazca inválida y `esValida()` no distingue cuál fue | Es la menos mala, y aun así es peor que la de abajo |

La cuarta salida, que es la que usa esta solución, es la que la regla 2 del curso sugiere: **si el constructor no puede rechazar un dato, que no lo reciba.** El saldo entra por `recargar()`, que sí es un método, sí devuelve `boolean` y sí puede decir que no. El problema no se resuelve: se elimina.

```java
TarjetaPrepago t = new TarjetaPrepago("A1", "Ana");
if (!t.recargar(saldoQueVieneDeAfuera)) {
    System.out.println("Saldo inicial rechazado");   // aquí SÍ hay dónde enterarse
}
```

Nota: sí quedan dos cosas que el constructor tiene que validar de todas formas (`id` y `titular`), y para esas no hay escapatoria porque una tarjeta sin identificador no existe. Ahí sí se usa la marca `valido`.

---

## 4. Los tres casos límite que escribí antes de programar

Estos son los que se piden en la fase 0. Los demás salieron después, al escribir `MainTarjeta`.

1. **Recargar hasta el tope exacto y luego un centavo más.** Es el caso 1 y 2 juntos, y es el que revienta la implementación que valida después de asignar. Lo importante no es que el segundo devuelva `false`, sino que después del `false` el saldo siga en 500000.
2. **Cobrar exactamente el saldo, y cobrar el saldo más uno.** La misma trampa del otro lado. Con `>=` en vez de `>` en la comparación, uno de los dos falla.
3. **Escribir en el arreglo que devolvió `getHistorial()`.** Es el único de los tres que no habla de números, y es el que separa "puse `private`" de "el objeto se protege solo".

## 5. Decisiones que tomé y no venían en el enunciado

| Decisión | Por qué |
|---|---|
| `cobrar` rechaza un `concepto` vacío o `null` | Sin esa línea el historial guarda `"COBRO 850 null"`. Es un dato corrupto **dentro** del objeto, y el objeto es el responsable de no guardarlo |
| `id` y `titular` se guardan ya recortados con `trim()` | Si `" A1 "` y `"A1"` fueran tarjetas distintas para el sistema pero iguales para un humano, el bug aparecería mucho después y muy lejos de aquí |
| La comprobación del tope se escribe `centavos > TOPE_CENTAVOS - saldo` | La forma natural, `saldo + centavos > TOPE`, se desborda con un `long` grande, da negativo, y **pasa la comprobación**. Restar no se desborda porque los dos operandos ya están acotados. Está probado en `MainTarjeta`, caso 11 |
| `bloquear()` no revisa si la tarjeta es válida | Devuelve `void`, así que no es una de las "operaciones que devuelven `boolean`" de la regla 1. Bloquear una tarjeta ya rota no hace daño y evita un caso especial |
