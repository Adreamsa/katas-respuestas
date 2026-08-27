package kata2_cobrador;

/**
 * Kata 2 - Pruebas de referencia.
 *
 * Aqui no hay operaciones que se rechacen (cobrar devuelve un long, no un
 * boolean), asi que la regla de las dos lineas de la Kata 1 no aplica.
 * Lo que se prueba en esta kata es distinto: que cada decision de diseno que
 * se documento produzca el numero exacto que se prometio.
 */
public class MainCobrador {

    public static void main(String[] args) {

        PoliticaTarifa porHora = new TarifaPorHoraIniciada(2500);   // $25.00 la hora
        Ajuste[] sinAjustes = new Ajuste[0];

        // ------------------------------------------------------------------
        // Caso 1: 0 minutos. La respuesta depende de la POLITICA, no del
        // Cobrador. Las dos de abajo son correctas y distintas.
        // ------------------------------------------------------------------
        Cobrador cobradorHora = new Cobrador(porHora, sinAjustes);
        Prueba.igual("1a 0 minutos por hora iniciada: no se inicio ninguna hora", 0L,
                cobradorHora.cobrar(new Estancia(0, "auto")));

        Cobrador cobradorPlano = new Cobrador(new TarifaPlana(3000), sinAjustes);
        Prueba.igual("1b 0 minutos con tarifa plana: se cobra la plana", 3000L,
                cobradorPlano.cobrar(new Estancia(0, "auto")));

        // ------------------------------------------------------------------
        // Caso 2: exactamente 60 minutos -> 1 hora, no 2
        // ------------------------------------------------------------------
        Prueba.igual("2a 1 minuto = 1 hora iniciada", 2500L,
                cobradorHora.cobrar(new Estancia(1, "auto")));
        Prueba.igual("2b 59 minutos = 1 hora iniciada", 2500L,
                cobradorHora.cobrar(new Estancia(59, "auto")));
        Prueba.igual("2c 60 minutos = 1 hora, NO 2", 2500L,
                cobradorHora.cobrar(new Estancia(60, "auto")));

        // ------------------------------------------------------------------
        // Caso 3: 61 minutos -> 2 horas. Este caza el bug de minutos / 60.
        // ------------------------------------------------------------------
        Prueba.igual("3a 61 minutos = 2 horas", 5000L,
                cobradorHora.cobrar(new Estancia(61, "auto")));
        Prueba.igual("3b 120 minutos = 2 horas, NO 3", 5000L,
                cobradorHora.cobrar(new Estancia(120, "auto")));
        Prueba.igual("3c 121 minutos = 3 horas", 7500L,
                cobradorHora.cobrar(new Estancia(121, "auto")));

        // ------------------------------------------------------------------
        // Caso 4: arreglo de ajustes vacio -> la tarifa base, intacta
        // ------------------------------------------------------------------
        Prueba.igual("4a sin ajustes devuelve la tarifa base", 5000L,
                new Cobrador(porHora, new Ajuste[0]).cobrar(new Estancia(90, "auto")));
        Prueba.igual("4b ajustes null se trata como arreglo vacio", 5000L,
                new Cobrador(porHora, null).cobrar(new Estancia(90, "auto")));

        // ------------------------------------------------------------------
        // Caso 5: descuento de 0 % y de 100 %
        // ------------------------------------------------------------------
        Ajuste[] descuentoCero = { new DescuentoPorcentual(0) };
        Prueba.igual("5a descuento de 0% deja el monto igual", 5000L,
                new Cobrador(porHora, descuentoCero).cobrar(new Estancia(90, "auto")));

        Ajuste[] descuentoTotal = { new DescuentoPorcentual(100) };
        Prueba.igual("5b descuento de 100% deja el monto en cero", 0L,
                new Cobrador(porHora, descuentoTotal).cobrar(new Estancia(90, "auto")));

        // Estas cuatro salieron de la revision (REVISION.md, fila A1).
        // Un porcentaje fuera de 0..100 marca el ajuste como invalido y el
        // ajuste NO se aplica: se cobra completo. Se falla hacia el lado que
        // hace ruido, no hacia el que regala dinero.
        DescuentoPorcentual dedazo = new DescuentoPorcentual(150);
        Prueba.igual("5c un 150% marca el ajuste como invalido", false, dedazo.esValido());
        Ajuste[] descuentoAbsurdo = { dedazo };
        Prueba.igual("5d y NO se aplica: se cobra completo, no gratis", 5000L,
                new Cobrador(porHora, descuentoAbsurdo).cobrar(new Estancia(90, "auto")));

        DescuentoPorcentual negativo = new DescuentoPorcentual(-20);
        Prueba.igual("5e un -20% tambien es invalido", false, negativo.esValido());
        Ajuste[] descuentoNegativo = { negativo };
        Prueba.igual("5f y tampoco aumenta el monto", 5000L,
                new Cobrador(porHora, descuentoNegativo).cobrar(new Estancia(90, "auto")));

        // Lo mismo del lado del tope: un tope negativo NO significa gratis.
        TopeMaximo topeAbsurdo = new TopeMaximo(-500);
        Prueba.igual("5g un tope negativo es invalido", false, topeAbsurdo.esValido());
        Ajuste[] conTopeAbsurdo = { topeAbsurdo };
        Prueba.igual("5h y NO recorta nada: no vuelve todo gratis", 5000L,
                new Cobrador(porHora, conTopeAbsurdo).cobrar(new Estancia(90, "auto")));

        Prueba.igual("5i los ajustes bien construidos si son validos", true,
                new DescuentoPorcentual(20).esValido() && new TopeMaximo(9000).esValido());
        Prueba.igual("5j las orillas 0 y 100 son validas", true,
                new DescuentoPorcentual(0).esValido() && new DescuentoPorcentual(100).esValido());

        // ------------------------------------------------------------------
        // Caso 6: minutos negativos se normalizan a 0
        // ------------------------------------------------------------------
        Prueba.igual("6a new Estancia(-30) devuelve 0 minutos", 0,
                new Estancia(-30, "auto").getMinutos());
        Prueba.igual("6b y por lo tanto se cobra 0 por hora iniciada", 0L,
                cobradorHora.cobrar(new Estancia(-30, "auto")));
        Prueba.igual("6c tipo de vehiculo null no truena", "",
                new Estancia(30, null).getTipoVehiculo());

        // ------------------------------------------------------------------
        // Caso 7: tope mas alto que el monto -> el monto no cambia
        // ------------------------------------------------------------------
        Ajuste[] topeAlto = { new TopeMaximo(999999) };
        Prueba.igual("7a un tope inalcanzable no toca el monto", 5000L,
                new Cobrador(porHora, topeAlto).cobrar(new Estancia(90, "auto")));

        Ajuste[] topeExacto = { new TopeMaximo(5000) };
        Prueba.igual("7b un tope igual al monto tampoco lo toca", 5000L,
                new Cobrador(porHora, topeExacto).cobrar(new Estancia(90, "auto")));

        Ajuste[] topeBajo = { new TopeMaximo(4999) };
        Prueba.igual("7c un tope un centavo abajo si recorta", 4999L,
                new Cobrador(porHora, topeBajo).cobrar(new Estancia(90, "auto")));

        // ------------------------------------------------------------------
        // Caso 8: EL ORDEN QUE ELEGI. Monto 10000, descuento 20%, tope 9000.
        //
        //   descuento y luego tope : 10000 -> 8000 -> 8000   <- el elegido
        //   tope y luego descuento : 10000 -> 9000 -> 7200
        //
        // Elegi descuento primero porque el tope es una promesa al cliente:
        // "pase lo que pase no pagas mas de $90". Si el tope se aplica antes
        // del descuento, deja de ser el techo del precio FINAL y se vuelve
        // un numero intermedio sin significado para nadie. Ver DISENO.md.
        // ------------------------------------------------------------------
        PoliticaTarifa plana10000 = new TarifaPlana(10000);
        Estancia cualquiera = new Estancia(90, "auto");

        Ajuste[] ordenElegido = { new DescuentoPorcentual(20), new TopeMaximo(9000) };
        Prueba.igual("8a descuento y luego tope (el orden elegido)", 8000L,
                new Cobrador(plana10000, ordenElegido).cobrar(cualquiera));

        Ajuste[] ordenInverso = { new TopeMaximo(9000), new DescuentoPorcentual(20) };
        Prueba.igual("8b tope y luego descuento da OTRO numero", 7200L,
                new Cobrador(plana10000, ordenInverso).cobrar(cualquiera));

        Prueba.igual("8c con el orden elegido el tope si es el techo final", true,
                new Cobrador(plana10000, ordenElegido).cobrar(cualquiera) <= 9000);

        // ------------------------------------------------------------------
        // Extra: el redondeo. 10% de 333 centavos es 33.3
        // ------------------------------------------------------------------
        Ajuste[] diezPorCiento = { new DescuentoPorcentual(10) };
        Prueba.igual("9a el centavo perdido se queda en la casa", 300L,
                new Cobrador(new TarifaPlana(333), diezPorCiento).cobrar(cualquiera));
        // Si se hubiera usado (long)(333 * 0.9) el resultado seria 299:
        // 333 * 0.9 en double da 299.70000000000005 y el (long) trunca a 299.
        // Con enteros: 333 - (333*10)/100 = 333 - 33 = 300. Sin sorpresas.

        // ------------------------------------------------------------------
        // Extra: LA PRUEBA DE FUEGO. El ajuste sorpresa.
        // Estas lineas se escribieron DESPUES de terminar la kata y no
        // obligaron a tocar Cobrador.java ni una sola vez.
        // ------------------------------------------------------------------
        Ajuste[] conRecargo = { new RecargoFijo(1500) };
        Prueba.igual("10a un ajuste nuevo funciona sin abrir Cobrador", 6500L,
                new Cobrador(porHora, conRecargo).cobrar(new Estancia(90, "auto")));

        Ajuste[] cadenaLarga = {
                new RecargoFijo(1500),
                new DescuentoPorcentual(20),
                new TopeMaximo(5000)
        };
        // 5000 -> +1500 = 6500 -> -20% = 5200 -> tope 5000 = 5000
        Prueba.igual("10b tres ajustes encadenados en orden", 5000L,
                new Cobrador(porHora, cadenaLarga).cobrar(new Estancia(90, "auto")));

        // ------------------------------------------------------------------
        // Extra: el Cobrador copio el arreglo que recibio.
        // Sin la copia en el constructor, esta prueba fallaria: el de afuera
        // le habria cambiado los ajustes al Cobrador ya construido.
        // ------------------------------------------------------------------
        Ajuste[] misAjustes = { new DescuentoPorcentual(20) };
        Cobrador c = new Cobrador(plana10000, misAjustes);
        Prueba.igual("11a antes de la travesura", 8000L, c.cobrar(cualquiera));
        misAjustes[0] = new DescuentoPorcentual(90);
        Prueba.igual("11b el Cobrador no se entero del cambio", 8000L, c.cobrar(cualquiera));

        Prueba.resumen();
    }
}
