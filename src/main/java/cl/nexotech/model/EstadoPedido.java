package cl.nexotech.model;

public enum EstadoPedido {
    RESERVADO("Reservado"),
    PREPARANDO("En preparacion"),
    LISTO_ENTREGA("Listo para entrega"),
    ENTREGADO("Entregado");

    private final String etiqueta;

    EstadoPedido(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public EstadoPedido siguiente() {
        EstadoPedido[] valores = values();
        int indice = ordinal();
        if (indice + 1 < valores.length) {
            return valores[indice + 1];
        }
        return this;
    }

    public boolean esUltimo() {
        return this == ENTREGADO;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
