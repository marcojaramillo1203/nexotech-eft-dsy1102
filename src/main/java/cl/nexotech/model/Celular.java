package cl.nexotech.model;

public class Celular extends Equipo {

    private int almacenamientoGb;
    private String redMovil;

    public Celular(String codigo, String marca, String modelo, double precioBase,
                   EstadoPedido estado, Cliente cliente, int almacenamientoGb, String redMovil) {
        super(codigo, marca, modelo, precioBase, estado, cliente);
        this.almacenamientoGb = almacenamientoGb;
        this.redMovil = redMovil;
    }

    public int getAlmacenamientoGb() {
        return almacenamientoGb;
    }

    public void setAlmacenamientoGb(int almacenamientoGb) {
        this.almacenamientoGb = almacenamientoGb;
    }

    public String getRedMovil() {
        return redMovil;
    }

    public void setRedMovil(String redMovil) {
        this.redMovil = redMovil;
    }

    @Override
    public String getTipo() {
        return "Celular";
    }

    @Override
    public String getTipoBD() {
        return "CELULAR";
    }

    @Override
    public double calcularPrecioFinal() {
        double recargoRed = "5G".equalsIgnoreCase(redMovil) ? 45000 : 0;
        double recargoCapacidad = almacenamientoGb >= 256 ? 30000 : 0;
        return getPrecioBase() + recargoRed + recargoCapacidad;
    }

    @Override
    public int obtenerMesesGarantia() {
        return "5G".equalsIgnoreCase(redMovil) ? 18 : 12;
    }

    @Override
    public String obtenerDetalleTecnico() {
        return almacenamientoGb + " GB | Red " + redMovil;
    }
}
