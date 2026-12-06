package cl.duoc.uc.lavanderia_espuma_sur.modelo;

import cl.duoc.uc.lavanderia_espuma_sur.util.Validador;

import java.time.LocalDate;

public class Alfombra extends Pedido implements IDesinfectable {
    //lista cerrada de materiales validos
    public static final String[] MATERIALES = {"Lana", "Sintetica", "Algodon"};

    //Constantes del calculo de precio
    private static final int PRECIO_POR_M2=4000;
    private static final int RECARGO_LANA = 5000;

    private int metros2;
    private String material;

    public Alfombra(String codigo, String descripcion , LocalDate fechaIngreso, int piezas,
                    EstadoPedido estado , Cliente cliente , int metros2 , String material){
        //super valida y guarda los datos comunes
        super(codigo,descripcion, fechaIngreso, piezas, estado, cliente );

        //aqui se validan los datos propios (metros de a 1 a 40 , material de la lista)

        Validador.validarMetrosCuadrados(metros2);
        Validador.validarOpcion(material, "El material", MATERIALES);
        this.metros2 = metros2;
        this.material = material;
    }

    @Override
    public int calcularPrecio(){
        int precio = metros2 * PRECIO_POR_M2;     //4000 POR M2
        if (material.equals("Lana")){
            precio += RECARGO_LANA; //mas $5000 si es de lana
        }
        return precio;
    }

    @Override
    public String getTipo(){
        return "Alfombra";

    }


    //Metodo del contrato Idesinfectable : cada clase lo escribe a su manera

    @Override
    public String desinfectar(){
        return "Alfombra" + getCodigo() + "desinfectada con aspirado y vapor";

    }
    public int getMetros2(){
        return metros2;

    }

    public void setMetros2(int metros2){
        Validador.validarMetrosCuadrados(metros2);
        this.metros2 = metros2;
    }

    public String getMaterial(){
        return material;

    }

    public void setMateriaL(String materiaL){
        Validador.validarOpcion(materiaL, "El material", MATERIALES);
        this.material = material ;

    }
}
