package cl.duoc.uc.lavanderia_espuma_sur.modelo;
import cl.duoc.uc.lavanderia_espuma_sur.util.Validador;
import java.time.LocalDate;



//guardara todo lo que tienen en comun ropa , ropa de cama , y alfombra
public abstract class  Pedido {
    private final String codigo ;
    private String descripcion;
    private final LocalDate fechaIngreso;
    private int piezas;
    private EstadoPedido estado;
    private final Cliente cliente;                  //cada pedido pertenece a un cliente

    //protected : solo podremos llamar las subclases con super
    protected Pedido(String codigo, String descripcion, LocalDate fechaIngreso,
                     int piezas, EstadoPedido estado, Cliente cliente) {

        //validamos antes de guardar: porque no puede existir un pedido invalido
        Validador.validarCodigo(codigo);
        Validador.validarTexto(descripcion, "La descripcion", 3, 40);
        Validador.validarFechaNoFutura(fechaIngreso);
        Validador.validarRango(piezas, "La cantidad de piezas", 1, 50);
        if (estado == null) {
            throw new IllegalArgumentException("El estado es obligatorio");
        }
        if (cliente == null) {
            throw new IllegalArgumentException("El pedido debe tener un cliente");
        }
        this.codigo = codigo;
        this.descripcion = descripcion.trim();
        this.fechaIngreso = fechaIngreso;
        this.piezas = piezas;
        this.estado = estado;
        this.cliente = cliente;

    }

    //Metodos abstractos

    //cada subclase esta obligada a escribir su version (polomorfismo).
    public abstract int calcularPrecio();

    //nombre del tipo, para mostrar en la tabla y en el filtro
    public abstract String getTipo();


    //comportamiento
    //pasa el pedido al estado siguiente: recibido -> en lavado -> listo y entregado

    public void avanzarEstado() {
        this.estado = this.estado.siguiente();
    }

    //la tabla leera la columna "precio" llamando a getPrecio()
    public int getPrecio() {
        return calcularPrecio();
    }

    // geter y setters

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        Validar.validarTexto(descripcion, "La descripcion", 3 , 40);
        this.descripcion = descripcion.trim();
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public int getPiezas() {
        return piezas;
    }

    public void setPiezas(int piezas) {
        Validador.validarRango(piezas, "La cantidad de piezas", 1,50);
        this.piezas = piezas;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public String getRutCliente(){
        return cliente.getRut();
    }

    @Override
    public String toString(){
        return codigo + " - " + getTipo() + " - " + descripcion;

    }
}