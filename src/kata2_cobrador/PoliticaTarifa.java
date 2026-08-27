package kata2_cobrador;

/**
 * Como se calcula el monto base de una estancia.
 *
 * Contrato: calcular() nunca devuelve un numero negativo. Cada
 * implementacion es responsable de cumplirlo; el Cobrador no lo revisa.
 *
 * Esta interfaz es la razon de ser de la kata. El Cobrador depende de este
 * nombre y de nada mas. Puede haber 5 tarifas o 50 y el Cobrador no cambia
 * ni una linea, porque no conoce a ninguna por su nombre.
 */
public interface PoliticaTarifa {
    long calcular(Estancia estancia);
}
