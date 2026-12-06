package cl.duoc.uc.lavanderia_espuma_sur.modelo;

import cl.duoc.uc.lavanderia_espuma_sur.util.Validador;

import java.time.LocalDate;

public class RopaDeCama extends Pedido implements IDesinfectable{

    //constantes del calculo de precio

    private static final int PRECIO_POR_CAJA  = 6000;
    private static final int RECARGO_COBERTOR = 2000;

    private int plazas;
    private boolean incluyeCobertor;

    public RopaDeCama(String codigo , String descripcion , LocalDate fechaIngreso, int piezas,
                      EstadoPedido estado , Cliente cliente , int plazas , boolean incluyeCobertor)
    {
        //super valida y guarda los datos comunes
        super(codigo, descripcion , fechaIngreso, piezas , estado , cliente);

        //aqui se validan los datos propios plazas de 1 a 3
        Validador.validarPlazas(plazas);
        this.plazas = plazas;
        this.incluyeCobertor = incluyeCobertor; //si o no : no necesita validacion
    }

    @Override
    public int calcularPrecio(){
        int precio = plazas * PRECIO_POR_CAJA; // $6000 por plaza
        if (incluyeCobertor ) {
        precio += RECARGO_COBERTOR; // mas de $2000 si incluye cobertor
        }
        return precio;
    }

    @Override
    public String getTipo(){
        return "Ropa de cama";
    }

    //metodo del contrato Idesinfectable : cada clase lo escribe a su manera
    @Override
    public String desinfectar(){
        return "Ropa de cama " + getCodigo () + " desinfectada con vapor";
    }

    public int getPlazas(){
        return plazas;
    }

    public void setPlazas (int plazas){
        Validador.validarPlazas(plazas);
        this.plazas = plazas;
    }

    public boolean isIncluyeCobertor(){
        return incluyeCobertor;
    }

    public void setIncluyeCobertor(boolean incluyeCobertor) {
        this.incluyeCobertor = incluyeCobertor;
    }
}

