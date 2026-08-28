package kata2b_notificador;

/**
 * Acepta el mensaje solo si no pasa de cierto numero de caracteres.
 * Es el canal "tipo SMS": el medio tiene un limite fisico.
 *
 * No guarda los mensajes; solo lleva la cuenta de cuantos acepto y cuantos
 * rechazo, que es lo que hace falta para probarlo.
 */
public class CanalConLongitudMaxima implements Canal {

    private String nombre;
    private int maxCaracteres;
    private boolean valido;
    private int aceptados = 0;
    private int rechazados = 0;

    public CanalConLongitudMaxima(String nombre, int maxCaracteres) {
        if (nombre == null) {
            this.nombre = "";
        } else {
            this.nombre = nombre.trim();
        }
        // Un limite de 0 o negativo no tiene interpretacion razonable, asi
        // que el objeto se marca invalido (regla 2 del curso, primera
        // salida), igual que la tarjeta de la Kata 1.
        this.valido = maxCaracteres > 0;
        this.maxCaracteres = maxCaracteres;
    }

    public boolean esValido() {
        return valido;
    }

    public String getNombre() {
        return nombre;
    }

    public int getAceptados() {
        return aceptados;
    }

    public int getRechazados() {
        return rechazados;
    }

    public boolean enviar(String mensaje) {
        // Hacia que lado falla un canal mal construido:
        //
        // Un canal invalido RECHAZA todo. Elegir el otro lado (aceptar
        // todo) escondria el dedazo: el sistema se veria sano y los
        // mensajes se irian a un canal que nadie configuro bien. Un canal
        // que no acepta nada se nota en la primera prueba. Se falla del
        // lado que hace ruido, igual que el DescuentoPorcentual de la
        // Kata 2 original.
        if (!valido || mensaje == null || mensaje.length() > maxCaracteres) {
            rechazados = rechazados + 1;
            return false;
        }
        aceptados = aceptados + 1;
        return true;
    }
}
