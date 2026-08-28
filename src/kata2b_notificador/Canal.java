package kata2b_notificador;

/**
 * Kata 2B - Solucion de referencia.
 *
 * Un destino al que se le puede mandar un mensaje: una pantalla, un correo,
 * un registro en memoria, lo que sea.
 *
 * CONTRATO:
 *
 *   enviar() devuelve true si el canal ACEPTO el mensaje.
 *   Devuelve false si lo rechazo, y en ese caso el canal NO guardo nada:
 *   queda exactamente como estaba antes de la llamada.
 *
 * Es la regla 1 del curso (00-reglas-del-curso.md) aplicada a un canal:
 * false significa "no paso nada", no "paso a medias".
 *
 * Fijate en lo que este contrato NO dice, porque es a proposito:
 *
 *   - COMO entrega el mensaje. Puede imprimirlo, guardarlo o tirarlo.
 *   - POR QUE lo rechaza. Cada canal tiene sus propias razones y el
 *     Notificador no necesita conocer ninguna.
 *
 * Ese hueco deliberado es lo que permite escribir canales nuevos manana
 * sin volver a abrir Notificador.java. Un interface no es "una clase sin
 * cuerpo": es la lista de lo minimo que hay que saber para poder usar algo.
 */
public interface Canal {
    boolean enviar(String mensaje);
}
