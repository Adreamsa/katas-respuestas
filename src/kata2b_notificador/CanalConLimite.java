package kata2b_notificador;

/**
 * EL CANAL SORPRESA.
 *
 * Esta clase se escribio DESPUES de que la kata ya estaba terminada y
 * pasando, y no obligo a tocar Notificador.java ni una sola linea. Ese es
 * el punto entero de la kata: si para agregar un canal nuevo hubiera que
 * abrir el Notificador, el diseno estaria mal.
 *
 * Ademas es el unico canal con MEMORIA entre llamadas: acepta los primeros
 * mensajes y luego empieza a rechazar. El Notificador no se entera de que
 * un mismo canal responde distinto la tercera vez que la primera, y no
 * tiene por que enterarse.
 *
 * Con maximo = 0 se convierte en un canal que rechaza todo, y por eso
 * sirve tambien como el "canal caido" de las pruebas del caso 3.
 */
public class CanalConLimite implements Canal {

    private String nombre;
    private int maximo;
    private int recibidos = 0;

    public CanalConLimite(String nombre, int maximo) {
        if (nombre == null) {
            this.nombre = "";
        } else {
            this.nombre = nombre.trim();
        }
        // Un maximo negativo se normaliza a 0 (regla 2, segunda salida):
        // "no aceptes nada" es una lectura razonable de "aceptas menos que
        // cero". Compara con CanalConLongitudMaxima, donde el limite malo
        // marca el objeto como invalido. Las dos salidas son correctas; lo
        // que no se vale es no haber elegido.
        if (maximo < 0) {
            this.maximo = 0;
        } else {
            this.maximo = maximo;
        }
    }

    public String getNombre() {
        return nombre;
    }

    public int getRecibidos() {
        return recibidos;
    }

    public int getMaximo() {
        return maximo;
    }

    public boolean enviar(String mensaje) {
        if (recibidos >= maximo) {
            return false;
        }
        recibidos = recibidos + 1;
        return true;
    }
}
