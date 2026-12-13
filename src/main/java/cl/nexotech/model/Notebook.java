package cl.nexotech.model;

public class Notebook extends Equipo {

    private int ramGb;
    private String tipoAlmacenamiento;

    public Notebook(String codigo, String marca, String modelo, double precioBase,
                    EstadoPedido estado, Cliente cliente, int ramGb, String tipoAlmacenamiento) {
        super(codigo, marca, modelo, precioBase, estado, cliente);
        this.ramGb = ramGb;
        this.tipoAlmacenamiento = tipoAlmacenamiento;
    }

    public int getRamGb() {
        return ramGb;
    }

    public void setRamGb(int ramGb) {
        this.ramGb = ramGb;
    }

    public String getTipoAlmacenamiento() {
        return tipoAlmacenamiento;
    }

    public void setTipoAlmacenamiento(String tipoAlmacenamiento) {
        this.tipoAlmacenamiento = tipoAlmacenamiento;
    }

    @Override
    public String getTipo() {
        return "Notebook";
    }

    @Override
    public String getTipoBD() {
        return "NOTEBOOK";
    }

    @Override
    public double calcularPrecioFinal() {
        double recargoAlmacenamiento = 0;
        if ("NVMe".equalsIgnoreCase(tipoAlmacenamiento)) {
            recargoAlmacenamiento = 35000;
        } else if ("SSD".equalsIgnoreCase(tipoAlmacenamiento)) {
            recargoAlmacenamiento = 15000;
        }
        double recargoRam = ramGb >= 16 ? 20000 : 0;
        return getPrecioBase() + recargoAlmacenamiento + recargoRam;
    }

    @Override
    public int obtenerMesesGarantia() {
        return ramGb >= 16 ? 24 : 12;
    }

    @Override
    public String obtenerDetalleTecnico() {
        return ramGb + " GB RAM | Disco " + tipoAlmacenamiento;
    }
}
