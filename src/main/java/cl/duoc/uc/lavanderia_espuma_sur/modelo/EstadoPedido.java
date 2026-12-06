package cl.duoc.uc.lavanderia_espuma_sur.modelo;

public enum EstadoPedido {
    RECIBIDO("Recibido"),
    EN_LAVADO("En lavado"),
    LISTO("Listo"),
    ENTREGADO("Entregado");

    private final String etiqueta;

    EstadoPedido(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public EstadoPedido siguiente() {
        if (this == ENTREGADO) {
            throw new IllegalStateException("El pedido ya fue entregado");
        }
        return values()[ordinal() + 1];
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
