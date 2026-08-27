# REVISION.md — Kata 1

> **Nota del instructor.** Esta revisión de referencia **no** se hizo sobre la solución de esta
> carpeta, sino sobre el **código sembrado del anexo de `04-rubrica.md`**. La razón es práctica:
> el código de esta carpeta ya está corregido, y un `REVISION.md` sin hallazgos no le enseña nada
> a nadie. El anexo tiene cinco fallas reales, así que sirve para mostrar cómo se ve una tabla
> bien llena, con las tres categorías.
>
> Los `REVISION.md` de las katas 2 y 3 **sí** son revisiones de su propio código de referencia, y
> ahí se ve el otro caso: una revisión sobre código que ya está bastante bien.
>
> Todos los números de este documento están **medidos**, no estimados. Cada uno salió de correr
> el código sembrado.

**Prompt que se le pasó a Claude Code:** el textual de `00-reglas-del-curso.md`, fase 3.

---

## La tabla

| # | Qué dijo Claude | Cat. | Mi decisión y por qué |
|---|---|---|---|
| 1 | `private double saldo` — el dinero en `double` pierde centavos | **A** | Tiene razón, y lo comprobé antes de creerle. Corrijo a `long` de centavos |
| 2 | `recargar` suma al saldo y anota en el historial **antes** de revisar el tope, y devuelve `false` con el objeto ya modificado | **A** | Tiene razón. Es la violación de la regla 6. Corrijo moviendo todas las validaciones arriba de la primera asignación |
| 3 | `getHistorial()` devuelve el arreglo interno | **A** | Tiene razón. Corrijo devolviendo una copia del tramo usado |
| 4 | `setSaldo` público vuelve decorativa toda la encapsulación | **A** | Tiene razón. Lo borro. No lo reemplazo por nada: no hay ningún caso de uso legítimo para asignar un saldo directamente |
| 5 | Ni `recargar` ni `cobrar` revisan si el historial se llenó, ni si la tarjeta está bloqueada | **A** | Tiene razón. Corrijo agregando las dos comprobaciones, arriba de la línea que asigna |
| 6 | "Usa `throw new IllegalArgumentException` en vez de devolver `boolean`" | **B** | Correcto, pero fuera del alcance actual del curso |
| 7 | "Usa `ArrayList<String>` para el historial y te olvidas del límite de 50" | **B** | Correcto, pero fuera del alcance actual del curso |
| 8 | "Haz `Movimiento` un `record` en vez de guardar `String` con formato" | **B** | Correcto, pero fuera del alcance actual del curso |
| 9 | "Usa `BigDecimal` para el dinero" | **C** | Lo rechazo para este ejercicio. El diagnóstico es correcto pero la herramienta no es la que necesito |
| 10 | "Extrae una clase `ValidadorDeTarjeta` para separar responsabilidades" | **C** | Lo rechazo. Es sobreingeniería para 6 comprobaciones y además debilita la garantía principal de la clase |

---

## Categoría A — los defectos reales

### A1 · `double` para dinero

**La línea de prueba, escrita primero:**

```java
TarjetaPrepago t = new TarjetaPrepago("A", "Ana", 0.0);
for (int i = 0; i < 30; i++) { t.recargar(0.10); }
Prueba.igual("30 recargas de 0.10 dan 3.00", 3.0, t.getSaldo());
```

**Resultado medido:**

```
FALLA 30 recargas de 0.10 dan 3.00   esperado=3.0   obtenido=3.0000000000000013
```

**Por qué está mal.** `0.10` no existe en binario, igual que `1/3` no existe en decimal. Lo más cerca que llega un `double` es un número ligeramente distinto, y ese error se acumula con cada suma. A los 30 movimientos ya se ve a simple vista.

Lo que lo vuelve grave no es el error de `0.0000000000000013` en sí, es lo que ese error le hace a las **comparaciones**. Con `saldo` en `3.0000000000000013`, la pregunta `if (saldo == 3.0)` es `false`. Un cobro que debería dejar la tarjeta exactamente en cero la deja en `0.0000000000000004`, y una comprobación de "¿se acabó el saldo?" escrita con `==` no se cumple nunca.

Con `long` de centavos no hay nada que interpretar: 30 recargas de 10 centavos son 300 centavos, exactamente, siempre, en cualquier máquina.

**Lo que corrijo:** `double saldo` → `long saldo`, y todos los montos pasan a ser centavos enteros.

### A2 · Modifica primero y valida después

**La línea de prueba, escrita primero:**

```java
TarjetaPrepago t = new TarjetaPrepago("B", "Beto", 4900.0);
Prueba.igual("recarga que se pasa del tope se rechaza", false, t.recargar(200.0));
Prueba.igual("y el saldo NO cambio", 4900.0, t.getSaldo());   // <-- esta es la importante
```

**Resultado medido:**

```
OK    recarga que se pasa del tope se rechaza   esperado=false   obtenido=false
FALLA y el saldo NO cambio   esperado=4900.0   obtenido=5100.0
```

**Por qué está mal.** Fíjate en que la primera línea **pasa**. Si el `Main` solo tuviera esa línea, este bug quedaría escondido y la tarjeta se entregaría "probada". Esta es exactamente la razón de la regla dura de la rúbrica: cada operación rechazada necesita dos líneas.

El método devuelve `false`, que en el lenguaje de este curso significa "se rechazó y **nada cambió**", y está mintiendo en las dos mitades: el saldo subió a 5100 (por encima del tope que supuestamente estaba defendiendo) y además se anotó un movimiento `"RECARGA 200.0"` en el historial de una recarga que nunca ocurrió.

Y el daño no se queda ahí. Como el saldo real quedó en 5100, **la siguiente recarga también va a devolver `false`**, y la siguiente, para siempre: la tarjeta quedó bloqueada de hecho, sin que nadie la haya bloqueado. Un usuario reportaría esto como "mi tarjeta ya no acepta dinero", y nadie buscaría la causa en un `if` mal colocado tres meses antes.

**Lo que corrijo:** todas las comprobaciones suben arriba de la primera asignación, y se marca con un comentario la línea a partir de la cual ya no puede haber ningún `return false`.

### A3 · `getHistorial()` entrega el arreglo interno

**La línea de prueba, escrita primero:**

```java
TarjetaPrepago t = new TarjetaPrepago("C", "Carla", 0.0);
t.recargar(1000.0);
String[] robado = t.getHistorial();
robado[0] = "HACKEADO";
Prueba.igual("historial protegido", "RECARGA 1000.0", t.getHistorial()[0]);
Prueba.igual("no entrega las 50 posiciones", 1, robado.length);
```

**Resultado medido:**

```
FALLA historial protegido        esperado=RECARGA 1000.0   obtenido=HACKEADO
FALLA no entrega las 50 posiciones   esperado=1   obtenido=50
```

**Por qué está mal.** `return historial` no devuelve el contenido del historial: devuelve **la dirección del arreglo mismo**. Quien la recibe no tiene una foto, tiene la llave. Escribir en él es escribir dentro del objeto, saltándose todos los métodos y todas las validaciones que la clase tiene.

Es el mismo agujero que `setSaldo` (A4), pero disfrazado de getter, que es lo que lo vuelve más peligroso: un `setHistorial` público habría llamado la atención en una revisión, y este pasó desapercibido porque empieza con `get`.

El segundo `FALLA` es un defecto aparte y más chico: devuelve las 50 posiciones, 49 de ellas en `null`. Obliga a todo el que llame a saber que los `null` del final no cuentan, y el primero que lo olvide se lleva un `NullPointerException` en un `for` sobre el resultado.

**Lo que corrijo:** `getHistorial()` construye un arreglo nuevo de largo `totalMovimientos` y copia elemento por elemento.

### A4 · `setSaldo` público

**La línea de prueba, escrita primero:**

```java
TarjetaPrepago t = new TarjetaPrepago("D", "Dora", 0.0);
t.setSaldo(-999999.0);
Prueba.igual("el saldo nunca es negativo", true, t.getSaldo() >= 0);
```

**Resultado medido:**

```
FALLA el saldo nunca es negativo   esperado=true   obtenido=false
```

Con `getSaldo()` devolviendo `-999999.0`.

**Por qué está mal.** Esta es la fila que más vale la pena discutir en clase, porque el código *parece* encapsulado: los campos son `private`, hay getters, hay métodos con validaciones. Y sin embargo una sola línea desde fuera pone el saldo en cualquier número, sin tope, sin piso, sin anotar nada en el historial.

`recargar` y `cobrar` invierten trabajo en defender el rango `[0, 5000]`; `setSaldo` deja abierta una puerta al lado que lo ignora por completo. **Un invariante que se puede violar desde fuera no es un invariante, es una sugerencia.**

De ahí la idea central de la kata: encapsular no es "poner `private` y generar getters y setters". Poner `private` y luego generar un setter para cada campo devuelve la clase exactamente al punto de partida, con más líneas.

**Lo que corrijo:** se borra el método. No se reemplaza por una versión "validada": no hay ningún caso de uso legítimo para asignar un saldo directamente, porque todo cambio de saldo tiene que quedar anotado en el historial, y eso es justo lo que `recargar` y `cobrar` ya hacen.

### A5 · Nunca revisa si el historial se llenó ni si está bloqueada

**La línea de prueba, escrita primero:**

```java
TarjetaPrepago t = new TarjetaPrepago("E", "Eva", 0.0);
for (int i = 0; i < 51; i++) { t.cobrar(0.0); }   // 51 movimientos en un arreglo de 50
```

**Resultado medido:**

```
TRUENA en el movimiento numero 51
java.lang.ArrayIndexOutOfBoundsException: Index 50 out of bounds for length 50
```

**Por qué está mal.** El programa no devuelve `false`: se cae. Y se cae en el peor lugar posible, porque `cobrar` ya había restado el saldo antes de intentar escribir en el historial, así que el proceso muere con la operación a medias.

Nota de paso, porque es un buen tema para clase: el bucle usa `cobrar(0.0)` y **los 51 pasan**, porque la condición del método es `saldo >= monto` y `0.0 >= 0.0` es cierto. O sea que este código acepta cobros de cero, cada uno gastando una posición del historial. Alguien puede llenar los 50 espacios sin mover un centavo. En la solución corregida, `centavos <= 0` se rechaza.

Falta también la comprobación de `bloqueada`. El campo existe, se declara, y **no se lee en ninguna parte del archivo**. Es peor que no tenerlo: cualquiera que lea la clase va a suponer que bloquear una tarjeta hace algo.

**Lo que corrijo:** `if (historialLleno()) return false;` y `if (bloqueada) return false;` en los dos métodos, arriba de la primera asignación.

---

## Categoría B — correcto, pero fuera del alcance actual del curso

Estas tres son las más valiosas de la revisión. Claude tiene razón en las tres, y ninguna es un error mío: son herramientas que resuelven un problema que **hoy estoy resolviendo a mano y a propósito**.

### B1 · Excepciones en vez de `boolean`

> "En vez de `return false`, lanza `throw new IllegalArgumentException("monto invalido")`."

**Qué problema resuelve:** que devolver `boolean` **se puede ignorar y el compilador no dice nada**.

```java
tarjeta.recargar(-50);   // compila, corre, no hace nada, y nadie se entera
```

Esa línea es legal. El `false` se tira a la basura en silencio. Con una excepción, ignorar el error requiere escribir un `try/catch` vacío a propósito — o sea, el silencio deja de ser el comportamiento por omisión y pasa a ser una decisión que alguien tuvo que teclear.

Hay un segundo problema que resuelve, y es el que se ve peor en esta clase: `false` es **un solo bit para seis causas distintas**. Ahora mismo, si `recargar` devuelve `false`, quien llamó no puede distinguir "la tarjeta está bloqueada" de "el monto es negativo" de "el historial está lleno". Una excepción lleva un mensaje.

**Por qué no lo aplico hoy:** porque no hemos visto excepciones, y porque la convención del curso (`boolean` + verificar el estado) es justamente la que me obliga a probar que el objeto no cambió, que es lo que se está calificando.

### B2 · `ArrayList` para el historial

> "Usa `ArrayList<String>` y desaparece todo el manejo de `totalMovimientos` y el límite de 50."

**Qué problema resuelve:** que un arreglo de tamaño fijo **te obliga a llevar tú el contador, y a no equivocarte nunca**.

Toda la lógica de `totalMovimientos`, `historialLleno()`, copiar solo el tramo usado y no devolver los `null` del final es contabilidad manual. Un `ArrayList` la trae adentro: `.add()`, `.size()`, y crece solo.

El precio, y por eso vale la pena hacerlo a mano primero: `ArrayList` **no tiene tope**. El límite de 50 movimientos dejaría de ser gratis y habría que escribirlo aparte. Y la falla A5, que aquí truena de forma escandalosa en el movimiento 51, con `ArrayList` no truena: el historial simplemente crece sin fin y el problema se vuelve invisible hasta que la memoria se acaba. **Un límite que se hace cumplir mal es más ruidoso, y por lo tanto más fácil de arreglar, que un límite que no existe.**

### B3 · `record` para los movimientos

> "`record Movimiento(String tipo, long centavos, String concepto)` en vez de guardar `String`."

**Qué problema resuelve:** que guardar `"COBRO 850 metro"` como texto es **tirar la estructura del dato para tener que reconstruirla después**.

Ahora mismo, la pregunta "¿cuánto se cobró en total?" obliga a partir cada `String` por los espacios y volver a convertir el `"850"` a número, con todo lo que eso puede salir mal (¿y si el concepto trae un espacio?). El dato ya era un `long` y lo convertimos a texto por comodidad al imprimir.

Un `record` guarda los tres campos por separado, ya tipados, y genera solo el constructor y los accesores.

**Por qué no lo aplico hoy:** además de estar fuera de alcance, el enunciado fija el formato `"RECARGA 1000"` a propósito. El día que veamos `record`, este historial es el ejemplo que quiero volver a mirar.

---

## Categoría C — lo rechazo

### C1 · `BigDecimal` para el dinero

> "Para dinero lo correcto es `BigDecimal`, no `long`."

**Lo rechazo, con números.** El diagnóstico de fondo es correcto y ya lo acepté en A1: `double` está mal. La discusión es solo sobre con qué reemplazarlo.

`BigDecimal` resuelve un problema que esta clase no tiene: **decimales de precisión arbitraria**. Sirve cuando hay que representar 0.333333 o cuando la escala cambia entre operaciones. Aquí:

- La unidad es el centavo y es **indivisible**. No existe medio centavo en una tarjeta de transporte.
- El rango es `[0, 500000]`. Un `long` llega a 9,223,372,036,854,775,807, que son unos 92 billones de pesos. Sobra por unos 18 órdenes de magnitud.
- Nunca hay una división en esta clase. Solo sumas y restas, que en enteros son exactas por definición.

Con `long` de centavos el error posible es **cero**, no "pequeño". `BigDecimal` daría la misma respuesta exacta, más lenta, y con la sintaxis `a.add(b).compareTo(c) > 0` en vez de `a + b > c`, lo cual en un curso de POO I introduce ruido sin enseñar nada nuevo. Es la herramienta correcta para un sistema con tipos de cambio o intereses compuestos; no para un contador de centavos acotado.

*(Aparte: `BigDecimal` es una clase de biblioteca externa al alcance del curso, así que esta fila también podría argumentarse como B. La pongo en C porque incluso teniéndola disponible no la usaría, y esa es la diferencia entre las dos categorías: B es "no puedo todavía", C es "no quiero, y aquí está por qué".)*

### C2 · Extraer una clase `ValidadorDeTarjeta`

> "Las validaciones de `recargar` y `cobrar` se repiten. Extráelas a una clase `ValidadorDeTarjeta` para separar responsabilidades."

**Lo rechazo, y aquí la razón es de diseño, no de alcance.**

Primero, con números: son 6 comprobaciones en `cobrar` y 5 en `recargar`, de las cuales se repiten 4. Sacar 4 líneas a una clase nueva agrega un archivo, un constructor, una referencia y un método por comprobación. El código total **crece**, y para leer qué hace `cobrar` hay que abrir dos archivos en vez de uno.

Pero la objeción de fondo es más seria. Un `ValidadorDeTarjeta` necesita ver el saldo, el estado de bloqueo y el contador del historial para poder validar. O sea, hay que **abrirle los campos privados a otra clase**: getters nuevos, o peor, un método que le entregue el estado interno completo. La clase terminaría exponiendo hacia afuera exactamente lo que esta kata trata de encerrar.

La garantía que hace fuerte a `TarjetaPrepago` es que *no se puede llegar a un estado imposible*, y esa garantía es verificable **porque toda la lógica que toca el saldo cabe en un archivo que se lee de corrido**. Repartirla en dos clases no la separa: la debilita, porque ahora hay que revisar que las dos estén de acuerdo.

La duplicación real que sí vale la pena quitar ya está quitada: `esTextoVacio()` y `historialLleno()` son métodos privados de la propia clase. Eso es factorizar sin abrir la caja.

---

## Lo que aprendí de esta revisión

Lo que más me sirvió no fue ninguno de los cinco defectos, sino notar que en A2 **la primera línea de prueba pasaba**. Yo habría escrito solo esa línea. La regla de las dos líneas de la rúbrica me parecía burocracia hasta que vi el `esperado=4900.0 obtenido=5100.0` de la segunda.

La segunda cosa: los cinco defectos son el mismo error visto desde cinco ángulos. En todos, algún estado se modifica sin pasar por la puerta que lo defiende — por el orden (A2), por una llave prestada (A3), por una puerta lateral (A4), o por una puerta que nadie construyó (A5). Y A1 es la variante rara: nadie violó la puerta, el tipo de dato simplemente no puede guardar la verdad.
