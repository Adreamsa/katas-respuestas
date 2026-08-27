package kata2_cobrador;

/**
 * Una transformacion sobre un monto ya calculado: un descuento, un tope,
 * un recargo.
 *
 * CONTRATO (respuesta a la pregunta 3 de DISENO.md):
 *
 *   aplicar() NUNCA devuelve un numero negativo.
 *
 * La responsabilidad es de cada Ajuste, no del Cobrador. Dos razones:
 *
 *   1. Si el Cobrador recortara los negativos al final, un Ajuste roto
 *      quedaria escondido: la suma final se veria bien y nadie encontraria
 *      al culpable. Cada objeto responde por lo que devuelve.
 *   2. Si el Cobrador recortara despues de CADA ajuste, estaria imponiendo
 *      una regla de negocio a objetos que no conoce, y volveria a saber
 *      demasiado. La unica cosa que el Cobrador debe saber hacer es
 *      encadenar; en el momento en que empieza a corregir, deja de ser
 *      generico.
 *
 * El precio de esta decision es real y hay que decirlo: la regla vive en un
 * comentario, y un comentario no obliga a nadie. Un Ajuste escrito por otra
 * persona puede incumplirla y el compilador no dira nada. La herramienta que
 * convertiria esto en una regla que el sistema hace cumplir son las
 * excepciones (fuera del alcance actual del curso).
 */
public interface Ajuste {
    long aplicar(long montoCentavos, Estancia estancia);
}
