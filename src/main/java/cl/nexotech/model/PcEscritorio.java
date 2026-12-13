package cl.nexotech.model;

public class PcEscritorio extends Equipo {

    private int potenciaFuenteW;
    private String formatoGabinete;

    public PcEscritorio(String codigo, String marca, String modelo, double precioBase,
                        EstadoPedido estado, Cliente cliente, int potenciaFuenteW, String formatoGabinete) {
        super(codigo, marca, modelo, precioBase, estado, cliente);
        this.potenciaFuenteW = potenciaFuenteW;
        this.formatoGabinete = formatoGabinete;
    }

    public int getPotenciaFuenteW() {
        return potenciaFuenteW;
    }

    public void setPotenciaFuenteW(int potenciaFuenteW) {
        this.potenciaFuenteW = potenciaFuenteW;
    }

    public String getFormatoGabinete() {
        return formatoGabinete;
    }

    public void setFormatoGabinete(String formatoGabinete) {
        this.formatoGabinete = formatoGabinete;
    }

    @Override
    public String getTipo() {
        return "PC Escritorio";
    }

    @Override
    public String getTipoBD() {
        return "PC_ESCRITORIO";
    }

    @Override
    public double calcularPrecioFinal() {
        double recargoFuente = potenciaFuenteW >= 750 ? 50000 : 15000;
        double recargoGabinete = "ATX".equalsIgnoreCase(formatoGabinete) ? 25000 : 0;
        return getPrecioBase() + recargoFuente + recargoGabinete;
    }

    @Override
    public int obtenerMesesGarantia() {
        return 24;
    }

    @Override
    public String obtenerDetalleTecnico() {
        return "Fuente " + potenciaFuenteW + "W | Gabinete " + formatoGabinete;
    }
}
