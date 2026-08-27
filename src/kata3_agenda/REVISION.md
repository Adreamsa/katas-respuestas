# REVISION.md — Kata 3

> Revisión sobre el código de esta carpeta. Como en la Kata 2: un solo defecto real, pero de los
> que no se ven hasta que alguien los busca a propósito.
>
> Todos los números y las salidas están medidos.

**Prompt que se le pasó a Claude Code:** el textual de `00-reglas-del-curso.md`, fase 3.

---

## La tabla

| # | Qué dijo Claude | Cat. | Mi decisión y por qué |
|---|---|---|---|
| 1 | `reservar` no verifica que el `id` sea único, y `cancelar` busca por `id` | **A** | Tiene razón. Un id que no identifica no es un id. Corrijo dentro del `for` que ya existía, sin recorridos extra |
| 2 | `reservar(null)` devuelve `false` igual que un traslape: quien llama no puede distinguir un error de programación de un rechazo normal | **B** | Correcto. La herramienta que separa las dos cosas está fuera del alcance actual del curso |
| 3 | `cancelar` es `O(n)`; con un `HashMap<String, Reserva>` sería `O(1)` | **B** | Correcto como técnica, y ya analizado en `ANALISIS.md` pregunta 4. Fuera de alcance, y además no lo haría con n = 20 |
| 4 | `Reserva` debería ser un `record` | **B** | Correcto, pero fuera del alcance actual del curso |
| 5 | Mantén el arreglo ordenado por `inicio` y usa búsqueda binaria | **C** | Lo rechazo con números. Sale **peor** para n = 20 |
| 6 | `getReservas` debería devolver copias de cada `Reserva`, no solo del arreglo | **C** | Lo rechazo. `Reserva` es inmutable; la copia profunda no compra nada y sí cuesta |
| 7 | El predicado de traslape debería estar en `AgendaDeSala`, no en `Reserva` | **C** | Lo rechazo. Es al revés, y está argumentado en `ANALISIS.md` pregunta 6 |
| 8 | Falta validar que `salaId` no sea vacío | **C** | Lo rechazo. `salaId` es una etiqueta, no participa en ninguna regla |

---

## Categoría A — el defecto real

### A1 · `reservar` acepta ids repetidos, y entonces `cancelar` es ambiguo

**Lo que dijo Claude:**

> `AgendaDeSala.reservar` solo rechaza por traslape y por capacidad. Nada impide guardar dos
> reservas con el mismo `id` en horarios distintos. Como `cancelar` busca por `id` y se detiene
> en la primera coincidencia, el comportamiento en ese caso queda indefinido.

**La línea de prueba, escrita primero:**

```java
AgendaDeSala a = new AgendaDeSala("Sala G");
a.reservar(new Reserva("D1", "Ana",  600, 660));
Prueba.igual("otra con el MISMO id se rechaza", false,
        a.reservar(new Reserva("D1", "Beto", 660, 720)));
Prueba.igual("el total NO cambio", 1, a.getTotal());
```

**Resultado medido, con el código como estaba:**

```
reservar D1 600-660 -> true
reservar D1 660-720 -> true        <-- debió ser false
total = 2
  [0] id=D1 solicitante=Ana  600-660
  [1] id=D1 solicitante=Beto 660-720

cancelar("D1") -> true
total = 1
  quedo: id=D1 solicitante=Beto 660-720     <-- se canceló la de Ana

cancelar("D1") otra vez -> true
total = 0
```

**Por qué está mal.** Lo primero que hice fue defenderme: el enunciado dice literalmente que `reservar` devuelve `false` *"si se traslapa o no cabe"*, y aquí no se traslapa (600–660 y 660–720 se tocan en un extremo, que es el caso 4, el aceptado) y sí cabe. O sea que el código hace exactamente lo que el enunciado pide. Estuve a punto de mandar esto a categoría C.

Lo que me hizo cambiar de opinión fue mirar la tercera línea de la salida. **`cancelar("D1")` canceló la de Ana.** No hay nada en el contrato de `cancelar` que le permita a quien llama saber que iba a pasar eso. Desde afuera, `cancelar("D1")` es una orden ambigua: hay dos reservas que responden a ese nombre, y la que se borra depende del orden en que se insertaron — un detalle interno que quien llama no tiene por qué conocer.

Y el desenlace es peor que la ambigüedad. Ana pidió cancelar, Ana recibió `true`, y **Ana sigue teniendo una sala apartada a nombre de otro**. La llamada tuvo éxito, nadie recibió un error, y el estado quedó mal. Es el mismo patrón de la Kata 1: un método que devuelve la respuesta correcta sobre un estado equivocado.

El enunciado no lo pedía porque el enunciado no puede prever todo; el invariante sí lo pedía. Un `id` que no identifica a lo sumo una reserva no es un id, es una etiqueta. Y `cancelar(String)` solo tiene sentido si el id identifica.

**Por qué esto no lo encontró ninguna de mis 13 pruebas.** Porque los 13 casos límite del enunciado están escritos en el lenguaje de los **horarios** — traslapes, orillas, contención — y este defecto vive en el lenguaje de la **identidad**. Yo escribí los 13 casos y di por hecho que cubrían la clase. Cubrían el enunciado, que no es lo mismo.

**Lo que corrijo:**

```java
for (int i = 0; i < total; i++) {
    if (reservas[i].seTraslapaCon(reserva)) {
        return false;
    }
    if (reservas[i].getId().equals(reserva.getId())) {   // <-- nueva
        return false;
    }
}
```

Va **dentro del `for` que ya existía**, así que no cuesta un solo recorrido extra: siguen siendo `n` elementos tocados en el peor caso, ahora con 2 comparaciones por elemento en vez de 1. La tabla de complejidad de `ANALISIS.md` no cambia.

Y sigue siendo cierto que un id se puede **reusar** después de cancelar, que es lo razonable: el id identifica una reserva vigente, no una para siempre. Prueba `15g`.

**Pruebas que lo demuestran, ya pasando:** `15a` a `15g` de `MainAgenda`.

**Lo que aprendí:** casi lo clasifico como C con el argumento "el enunciado no lo pide". El enunciado es la lista de lo que tiene que funcionar, no la lista de lo que puede fallar. El invariante de la clase alcanza más lejos que el enunciado, y cuando los dos no coinciden, manda el invariante.

---

## Categoría B — correcto, pero fuera del alcance actual del curso

### B1 · `reservar(null)` y una reserva inválida devuelven lo mismo que un traslape

> Los tres casos devuelven `false`. Quien llama no puede distinguir "tu reserva choca con otra"
> (un resultado normal del negocio) de "me pasaste `null`" (un error de programación).

**Qué problema resuelve la herramienta que falta.** Hoy `false` es **un solo bit para cuatro causas distintas**: se traslapa, la agenda está llena, la reserva es inválida, el id está repetido. Una interfaz de usuario que quisiera decirle algo útil a la persona no puede: lo único que sabe es que no se pudo.

Pero el problema más fino es que ahí adentro hay **dos clases de "no" que no deberían viajar juntas**:

| Causa | Qué es | Qué debería pasar |
|---|---|---|
| se traslapa, está llena | un resultado **esperado** del negocio | mostrar un mensaje y ofrecer otro horario |
| `null`, reserva inválida | un **error de programación** de quien llama | que alguien lo arregle en el código |

Devolver `false` para las cuatro obliga a tratarlas igual, y la consecuencia práctica es que un `null` que llegó por un bug se ve exactamente como una sala ocupada: el programa sigue andando y el defecto nunca aparece en ningún lado.

Con excepciones, las dos clases se separan de forma natural: el traslape sigue siendo `false` (es un resultado, no un accidente) y el `null` lanza una excepción que revienta donde se cometió el error. La regla que se aprende con esto es más general que Java: **lo esperado se devuelve, lo inesperado se lanza.**

### B2 · `HashMap<String, Reserva>` para que `cancelar` sea `O(1)`

**Qué problema resuelve:** que buscar por id en un arreglo obliga a mirar los elementos uno por uno, porque el arreglo está organizado por orden de llegada y ese orden no dice nada sobre los ids.

Un `HashMap` organiza los datos **por la pregunta que le vas a hacer**: convierte el id en una posición con una cuenta, y va directo. No mira 20 elementos ni 100 000: hace la cuenta y llega.

**Y no lo haría aquí aunque pudiera**, y esa parte está desarrollada con números en `ANALISIS.md`, pregunta 4. Resumen: se ganarían 19 comparaciones y se pagaría con un segundo invariante — las dos estructuras tienen que decir lo mismo siempre — cuyo modo de falla son **reservas fantasma** que bloquean un horario y no se pueden cancelar, porque para cancelarlas hay que buscarlas por id y del índice de ids ya se fueron.

Que la fila esté en B y no en C es a propósito: la técnica es correcta y la voy a necesitar. Lo que rechazo es aplicarla a 20 elementos.

### B3 · `record Reserva(String id, String solicitante, int inicio, int fin)`

**Qué problema resuelve:** `Reserva` es cuatro datos, inmutable, sin comportamiento de estado. Es el caso de uso exacto de un `record`: desaparecen los cuatro campos, el constructor trivial y los cuatro getters.

**El detalle que hace interesante la fila:** un `record` **no** trae la validación. `esValida()` y todo el `boolean valido` habría que escribirlos igual, en un constructor compacto. Y `seTraslapaCon` también, porque un `record` puede tener métodos.

O sea que de las ~90 líneas de `Reserva.java`, el `record` ahorra unas 30 —los campos, el constructor y los getters— y **no toca las 60 que son el ejercicio**: decidir qué hace válida a una reserva y cómo se comparan dos intervalos. Es un buen recordatorio de que los atajos del lenguaje ahorran tecleo, no pensamiento.

---

## Categoría C — lo rechazo

### C1 · Mantener el arreglo ordenado y usar búsqueda binaria

> Si `reservas` estuviera ordenado por `inicio`, `reservar` podría encontrar el punto de conflicto
> en `O(log n)` en vez de `O(n)`.

**Lo rechazo, con números,** y el desarrollo largo está en `ANALISIS.md`, pregunta 3. Lo esencial:

| | hoy (sin ordenar) | ordenado + binaria |
|---|---|---|
| encontrar dónde va | 20 comparaciones | ~5 comparaciones |
| hacerle lugar | **0** (se escribe en `reservas[total]`) | hasta 19 corrimientos |
| **total** | **20** | **~24** |

**La sugerencia acelera la búsqueda y frena la inserción, y para n = 20 pierde por saldo.** Hoy insertar es gratis porque el arreglo no promete ningún orden: se escribe al final y ya. Ordenado, hay que abrir un hueco.

Y el `O(log n)` de la sugerencia es cierto pero incompleto: describe solo la mitad de la operación. La operación completa sigue siendo `O(n)` por los corrimientos, así que **la categoría de complejidad no cambia**; solo cambia la constante, y cambia hacia arriba.

El tercer costo no se mide en comparaciones: un invariante nuevo ("ordenado por inicio") que hay que mantener en `reservar` y en `cancelar`. Cada invariante extra es otra forma de romper la clase por una esquina que nadie probó.

Con 100 000 reservas la respuesta sería la contraria, y ahí sí valdría la pena. Con 20, no.

### C2 · `getReservas` debería copiar también cada `Reserva`

> La copia es superficial: el arreglo es nuevo pero las `Reserva` son las mismas de adentro.
> Para una copia defensiva completa habría que copiar también cada objeto.

**Lo rechazo, y el argumento es el que me parece más bonito de esta revisión.**

El diagnóstico es correcto: la copia **es** superficial, y lo digo yo mismo en `ANALISIS.md`, pregunta 5. Lo que falla es la conclusión.

Una copia defensiva existe para impedir que alguien de afuera **modifique** el objeto de adentro. Para eso hace falta que el objeto sea modificable. **`Reserva` no lo es**: no tiene setters, sus cinco campos se asignan en el constructor y nadie los vuelve a tocar. No existe ninguna línea de Java que alguien pueda escribir para cambiar una `Reserva` que ya está guardada.

Copiar un objeto inmutable produce un objeto nuevo idéntico que **nunca va a diferir del original**, porque ninguno de los dos puede cambiar. Se paga memoria y tiempo a cambio de nada. Es exactamente por eso que en la Kata 1 bastó con copiar el arreglo de `String`: `String` ya es inmutable en Java, y nadie propone clonar cadenas.

Ahora, la parte que sí me llevo: **la seguridad no viene de `getReservas()`, viene de que `Reserva` no tenga setters.** Son dos decisiones que solo funcionan juntas. Si mañana alguien le agrega un `setInicio()` a `Reserva` "para poder mover reservas", esta sugerencia deja de ser innecesaria y pasa a ser urgente — y quien agregue el setter no va a estar pensando en `getReservas()`.

Así que lo rechazo hoy, y dejo escrito en `Reserva.java` el comentario que explica que la inmutabilidad es lo que sostiene a `getReservas()`. Un rechazo bien argumentado incluye decir bajo qué condición dejaría de valer.

### C3 · El predicado de traslape debería vivir en `AgendaDeSala`

> `seTraslapaCon` no está en el contrato obligatorio del enunciado. La lógica de comparar reservas
> es responsabilidad de la agenda, que es la que administra el conjunto.

**Lo rechazo.** Está argumentado completo en `ANALISIS.md`, pregunta 6. Lo esencial:

Si el predicado vive en la agenda, la agenda tiene que **sacar** los cuatro números de los dos objetos para compararlos:

```java
if (reservas[i].getInicio() < reserva.getFin()
        && reserva.getInicio() < reservas[i].getFin()) { ... }
```

Eso obliga a `Reserva` a exponer sus campos solo para que otro haga el trabajo que ella podía hacer, y esparce la regla `[inicio, fin)` fuera de la clase que la define. El día que la regla cambie —por ejemplo, dejar 10 minutos de limpieza entre reservas— hay que ir a buscarla a la agenda.

Sobre la mitad formal de la objeción: el contrato obligatorio fija lo que **tiene que estar**, no prohíbe que la clase sepa hacer su propio oficio. Los nombres del enunciado están todos, con sus firmas exactas. Agregar un método no rompe ningún contrato; quitarlo sí.

### C4 · Falta validar `salaId`

> `AgendaDeSala` normaliza `salaId` a `""` si viene `null`, pero no marca la agenda como inválida
> ni rechaza operaciones. Es inconsistente con `Reserva`, que sí se marca inválida.

**Lo rechazo, y la inconsistencia es a propósito.** El criterio es si el dato **participa en alguna regla de la clase**:

| Dato | ¿Participa en alguna regla? | Tratamiento |
|---|---|---|
| `Reserva.inicio` / `fin` | sí: definen el traslape | marca inválida |
| `Reserva.id` | sí: `cancelar` lo usa para identificar | marca inválida |
| `AgendaDeSala.salaId` | **no**: no se lee en `reservar`, ni en `cancelar`, ni en `getReservas` | se normaliza |

`salaId` es una etiqueta para saber de qué sala estamos hablando cuando se imprime. Una agenda con `salaId` vacío funciona perfectamente bien: acepta, rechaza y cancela igual. Marcarla inválida haría que **todas** sus operaciones devolvieran `false` por un nombre feo, que es una reacción desproporcionada.

Es la misma decisión que la de los minutos negativos en la Kata 2: se normaliza lo que tiene una lectura razonable y no participa en ninguna regla; se marca inválido lo que rompería un invariante.

---

## Lo que aprendí de esta revisión

Lo importante fue A1, y no por el defecto en sí sino por lo cerca que estuve de descartarlo. Mi primer reflejo fue "el enunciado no lo pide", que es un argumento de categoría C perfectamente formado y perfectamente equivocado. Lo que me salvó no fue pensarlo mejor: fue **correr el caso y mirar la salida**. Leer `quedo: id=D1 solicitante=Beto` después de que Ana pidió cancelar no deja lugar a la discusión.

De ahí saco la regla que me quiero llevar de las tres katas: **cuando no estés de acuerdo con una observación, ejecútala antes de rechazarla.** Las filas C de este documento son rechazos con números medidos; la que casi fue una fila C equivocada se convirtió en A por los mismos números.

Y lo segundo: mis 13 casos límite no encontraron A1 porque los 13 hablan de horarios y el defecto era de identidad. Una lista de casos límite prueba lo que se te ocurrió, no lo que la clase promete.
