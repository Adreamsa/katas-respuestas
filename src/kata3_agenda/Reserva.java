package kata3_agenda;

/**
 * Kata 3 - Solucion de referencia.
 *
 * Una Reserva es inmutable: se construye una vez y no cambia nunca.
 * No hay setters. Eso no es un adorno, es lo que permite que getReservas()
 * pueda devolver las MISMAS Reservas dentro de un arreglo copiado sin abrir
 * un agujero: quien reciba el arreglo no puede moverle el horario a una
 * reserva que ya esta guardada en la agenda. Ver ANALISIS.md, pregunta 5.
 */
public class Reserva {

    public static final int MINUTOS_DEL_DIA = 1440;   // 24:00

    private String id;
    private String solicitante;
    private int inicio;
    private int fin;
    private boolean valida;

    public Reserva(String id, String solicitante, int inicio, int fin) {
        // Regla 2 del curso: el constructor no puede avisar de un error, asi
        // que marca el objeto. NO se normaliza: un fin < inicio no tiene
        // ninguna interpretacion razonable. Adivinar que el usuario "queria
        // decir" 600-700 cuando escribio 700-600 es inventar datos.
        this.valida = !esTextoVacio(id)
                && !esTextoVacio(solicitante)
                && inicio >= 0
                && inicio < fin                  // < y no <=: una reserva de
                                                 // 0 minutos no es una reserva
                && fin <= MINUTOS_DEL_DIA;

        if (esTextoVacio(id)) {
            this.id = "";
        } else {
            this.id = id.trim();
        }
        if (esTextoVacio(solicitante)) {
            this.solicitante = "";
        } else {
            this.solicitante = solicitante.trim();
        }
        this.inicio = inicio;
        this.fin = fin;
    }

    public String getId() {
        return id;
    }

    public String getSolicitante() {
        return solicitante;
    }

    public int getInicio() {
        return inicio;
    }

    public int getFin() {
        return fin;
    }

    public boolean esValida() {
        return valida;
    }

    /**
     * EL PREDICADO DE TRASLAPE.  (respuesta a la pregunta 1 de ANALISIS.md)
     *
     * Este metodo no aparece en el contrato del enunciado: es una adicion
     * deliberada. Se explica por que en ANALISIS.md, pregunta 6.
     *
     * Como se llega a el. En vez de enumerar las formas de traslaparse, que
     * son cuatro y se prestan a olvidar una, se enumeran las dos formas de
     * NO traslaparse, que son obvias:
     *
     *   A) esta termina antes de que empiece la otra:   this.fin <= otra.inicio
     *      this  [====)
     *      otra        [====)
     *
     *   B) esta empieza despues de que la otra termino: otra.fin <= this.inicio
     *      this        [====)
     *      otra  [====)
     *
     *   No se traslapan  =  A || B
     *   Se traslapan     = !(A || B)
     *                    = !A && !B                     (De Morgan)
     *                    = this.fin > otra.inicio && otra.fin > this.inicio
     *
     * que es lo mismo que la linea de abajo, reacomodada para que se lea
     * como "cada una empieza antes de que la otra termine".
     *
     * Por que < y no <=, que es el error que mas gente comete:
     * los intervalos son [inicio, fin), o sea que el minuto del fin NO
     * pertenece a la reserva. Una reserva de 600 a 660 ocupa hasta el minuto
     * 659. Con 660-720, el caso A se cumple con IGUALDAD (600+60 <= 660), y
     * por eso NO se traslapan. Si el <= del caso A fuera <, la igualdad
     * dejaria de contar como "no traslape" y el caso limite 4 fallaria.
     */
    public boolean seTraslapaCon(Reserva otra) {
        if (otra == null) {
            return false;
        }
        return this.inicio < otra.fin && otra.inicio < this.fin;
    }

    private boolean esTextoVacio(String texto) {
        return texto == null || texto.trim().length() == 0;
    }
}
