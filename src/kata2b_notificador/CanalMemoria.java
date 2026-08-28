package kata2b_notificador;

/**
 * Un canal que, en vez de mandar el mensaje a algun lado, lo GUARDA, para
 * que las pruebas puedan revisarlo despues.
 *
 * POR QUE ESTE Y NO UN "CanalConsola" CON System.out.println:
 *
 *   Porque println no devuelve nada que Prueba.igual pueda comparar. Un
 *   canal que imprime se ve bonito en la demo y no se puede probar: para
 *   saber si funciono habria que leer la pantalla con los ojos. Este se
 *   acuerda de lo que recibio y lo entrega con getEnviados(), y entonces
 *   la prueba es una sola linea.
 *
 *   La idea general vale mas que esta clase: para probar que algo se envio,
 *   hace falta un destino que se acuerde. Este truco tiene nombre propio y
 *   lo veras cuando lleguemos a las herramientas de prueba de verdad.
 *
 * Este archivo se entrega ya escrito. Es el instrumento de medicion de la
 * kata, no el ejercicio. Vale la pena leerlo por getEnviados().
 */
public class CanalMemoria implements Canal {

    public static final int MAX_MENSAJES = 20;

    private String nombre;
    private String[] enviados = new String[MAX_MENSAJES];
    private int total = 0;

    public CanalMemoria(String nombre) {
        if (nombre == null) {
            this.nombre = "";
        } else {
            this.nombre = nombre.trim();
        }
    }

    public String getNombre() {
        return nombre;
    }

    public boolean enviar(String mensaje) {
        // Sin espacio, la operacion se rechaza COMPLETA: no sube el total
        // ni se pisa nada. Es la misma regla del historial lleno de la
        // Kata 1. Un false que ademas movio el estado es la peor mentira
        // que puede decir un objeto.
        if (total >= MAX_MENSAJES) {
            return false;
        }
        enviados[total] = mensaje;
        total = total + 1;
        return true;
    }

    public int getTotal() {
        return total;
    }

    /**
     * Devuelve una COPIA, y solo el tramo usado.
     *
     * Es exactamente la leccion de getHistorial() en la Kata 1. Si aqui
     * devolvieramos el arreglo interno, cualquiera podria escribir en el y
     * el canal mentiria sobre lo que recibio. Y este es, justamente, el
     * objeto del que dependen todas las pruebas de la kata: si se puede
     * corromper, las pruebas dejan de significar algo.
     */
    public String[] getEnviados() {
        String[] copia = new String[total];
        for (int i = 0; i < total; i++) {
            copia[i] = enviados[i];
        }
        return copia;
    }
}
