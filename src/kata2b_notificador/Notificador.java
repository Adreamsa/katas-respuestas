package kata2b_notificador;

/**
 * Le pasa el mismo mensaje a cada uno de sus canales y cuenta cuantos lo
 * aceptaron.
 *
 * Fijate en lo que NO aparece en este archivo:
 *
 *   - Ni un solo nombre de las clases concretas (CanalMemoria,
 *     CanalConLimite...). Solo aparece la palabra Canal, que es el interface.
 *   - Ni un instanceof, ni un switch por tipo de canal.
 *   - Ni una regla de negocio: cuantos caracteres son demasiados, cuantos
 *     mensajes caben. Todo eso vive en los objetos que recibe.
 *
 * Esa es la prueba de fuego del diseno: agregar un canal nuevo no obliga a
 * abrir este archivo. Si tuvieras que hacerlo, el diseno estaria mal.
 */
public class Notificador {

    private Canal[] canales;

    public Notificador(Canal[] canales) {
        // Misma leccion de la Kata 1, del otro lado de la puerta: alli no
        // entregabamos el arreglo interno, aqui no nos quedamos con el
        // arreglo de otro. Sin esta copia, quien construyo el Notificador
        // conserva una referencia al mismo arreglo y puede cambiarle los
        // canales despues, sin avisar. Lo prueba el caso 8.
        //
        // Ojo con el limite de la copia: copiamos el ARREGLO, no los objetos
        // Canal. Siguen siendo los mismos canales compartidos, y eso es
        // deliberado: la prueba necesita poder preguntarle a un CanalMemoria
        // que recibio. Nos protege de que alguien REEMPLACE un canal, no de
        // que un canal cambie por dentro.
        if (canales == null) {
            this.canales = new Canal[0];
        } else {
            this.canales = new Canal[canales.length];
            for (int i = 0; i < canales.length; i++) {
                this.canales[i] = canales[i];
            }
        }
    }

    public int getTotalCanales() {
        return canales.length;
    }

    /**
     * Devuelve cuantos canales aceptaron el mensaje.
     *
     * DECISION 1 - Si un canal rechaza, los demas SIGUEN recibiendo.
     *
     *   Un notificador es un reparto, no una transaccion. Si el correo esta
     *   caido, eso no es razon para dejar sin aviso a quien lo espera por
     *   otro lado. Cortar en el primer fallo haria que el resultado
     *   dependiera del ORDEN del arreglo, y ese orden no significa nada
     *   para nadie: poner el canal fragil en la posicion 0 apagaria todo el
     *   sistema. Lo prueba el caso 3.
     *
     *   La decision contraria (cortar al primer fallo) seria defendible si
     *   los canales fueran pasos de un proceso y no destinos paralelos. No
     *   es el caso aqui.
     *
     * DECISION 3 - Por que devuelve int y no boolean, si la regla 1 del
     * curso dice que los metodos que pueden fallar devuelven boolean.
     *
     *   Porque esta operacion no es de todo-o-nada, y un boolean tendria
     *   que mentir: con tres canales de los que dos aceptaron, ni true ni
     *   false describen lo que paso. La regla del boolean aplica a
     *   operaciones que o se hacen o no se hacen (recargar, reservar). Esta
     *   es una cuenta, y una cuenta se devuelve como numero. Con 0 canales
     *   devuelve 0, que es la respuesta honesta: no le llego a nadie.
     */
    public int notificar(String mensaje) {
        // DECISION 2 - El mensaje vacio lo filtra el Notificador, no cada
        // canal. Si cada canal tuviera que acordarse de revisar null, el
        // dia que alguien escriba el canal numero siete se le va a olvidar.
        // La regla se pone una vez, en el unico lugar por el que pasan
        // todos. Y se filtra ANTES de llamar a nadie: los canales ni se
        // enteran de que hubo un intento. Lo prueba el caso 4.
        if (esTextoVacio(mensaje)) {
            return 0;
        }

        int aceptados = 0;
        for (int i = 0; i < canales.length; i++) {
            // El hueco null en el arreglo se salta en vez de tronar.
            // Sin este if, un solo null en la lista de canales tumba la
            // notificacion completa para todos los demas. Lo prueba el
            // caso 9. (La herramienta que convertiria esto en un error
            // imposible de cometer son las excepciones o los tipos que no
            // admiten null: fuera del alcance actual del curso.)
            if (canales[i] != null && canales[i].enviar(mensaje)) {
                aceptados = aceptados + 1;
            }
        }
        return aceptados;
    }

    private boolean esTextoVacio(String texto) {
        return texto == null || texto.trim().length() == 0;
    }
}
