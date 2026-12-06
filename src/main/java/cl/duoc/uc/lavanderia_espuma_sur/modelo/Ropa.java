package cl.duoc.uc.lavanderia_espuma_sur.modelo;


import cl.duoc.uc.lavanderia_espuma_sur.util.Validador;

import javax.print.DocFlavor;
import java.time.LocalDate;

public class Ropa extends  Pedido {
    //es la lista cerrada de opciones validas para el tipo de lavado
    public static final String [] TIPOS_LAVADO = {"Normal", "Delicado", "En seco"};

    //constantes del calculo de precio . si cambia la tarifa , se cambia aqui

    private static final int PRECIO_POR_KILO = 2500;
    private static final int RECARGO_EN_SECO =3000;


    private int pesoKilos;
    private String tipoLavado;


    public Ropa(String codigo , String descripcion , LocalDate fechaIngreso, int piezas,
                EstadoPedido estado, Cliente cliente, int pesoKilos, String tipoLavado) {
        //super llama al constructor de pedido que valida los datos comunes
        super(codigo, descripcion, fechaIngreso, piezas, estado, cliente);

        //aqui validamos los datos propios de la ropa

        Validador.validarRango(pesoKilos, "El peso", 1, 30);
        Validador.validarOpcion(tipoLavado ,"El tipo de lavado", TIPOS_LAVADO);
        this.pesoKilos = pesoKilos;
        this.tipoLavado = tipoLavado;
    }



}
