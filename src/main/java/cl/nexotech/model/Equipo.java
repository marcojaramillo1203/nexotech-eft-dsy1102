package cl.nexotech.model;

import cl.nexotech.exception.ValidacionException;

public abstract class Equipo implements Garantizable {

    private final String codigo;
    private String marca;
    private String modelo;
    private double precioBase;
    private EstadoPedido estado;
    private Cliente cliente;

    protected Equipo(String codigo, String marca, String modelo, double precioBase, EstadoPedido estado, Cliente cliente) {
        this.codigo = codigo;
        this.marca = marca;
        this.modelo = modelo;
        this.precioBase = precioBase;
        this.estado = estado;
        this.cliente = cliente;
    }

    public abstract String getTipo();

    public abstract String getTipoBD();

    public abstract double calcularPrecioFinal();

    public double calcularPrecioFinal(double porcentajeDescuento) throws ValidacionException {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 50) {
            throw new ValidacionException("El porcentaje de descuento debe estar entre 0 y 50.");
        }
        double precio = calcularPrecioFinal();
        return precio - (precio * (porcentajeDescuento / 100.0));
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        this.precioBase = precioBase;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public String getMarcaModelo() {
        return marca + " " + modelo;
    }

    public String getNombreCliente() {
        return cliente != null ? cliente.getNombreCompleto() : "";
    }

    public String getRutCliente() {
        return cliente != null ? cliente.getRut() : "";
    }

    public String getEstadoEtiqueta() {
        return estado != null ? estado.getEtiqueta() : "";
    }

    public double getPrecioFinalCalculado() {
        return calcularPrecioFinal();
    }
}
